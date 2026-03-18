package com.research.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.research.common.BusinessException;
import com.research.common.PageResult;
import com.research.common.constants.ErrorCode;
import com.research.dto.request.ApprovalRequest;
import com.research.dto.response.ApprovalVO;
import com.research.entity.Achievement;
import com.research.entity.Approval;
import com.research.entity.Expense;
import com.research.entity.Project;
import com.research.mapper.*;
import com.research.service.ApprovalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ApprovalServiceImpl implements ApprovalService {

    private final ApprovalMapper approvalMapper;
    private final UserMapper userMapper;
    private final ProjectMapper projectMapper;
    private final ExpenseMapper expenseMapper;
    private final AchievementMapper achievementMapper;

    @Override
    public PageResult<ApprovalVO> getPendingList(Integer current, Integer size, String approvalType) {
        Page<Approval> page = new Page<>(current, size);
        
        LambdaQueryWrapper<Approval> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Approval::getStatus, 0);
        
        if (StringUtils.hasText(approvalType)) {
            wrapper.eq(Approval::getApprovalType, approvalType);
        }
        
        wrapper.orderByDesc(Approval::getCreateTime);
        
        Page<Approval> result = approvalMapper.selectPage(page, wrapper);
        
        List<ApprovalVO> voList = result.getRecords().stream()
            .map(this::convertToApprovalVO)
            .collect(Collectors.toList());
        
        return new PageResult<>(voList, result.getTotal(), result.getSize(), result.getCurrent());
    }

    @Override
    public ApprovalVO getApprovalDetail(Long id) {
        Approval approval = approvalMapper.selectById(id);
        if (approval == null) {
            throw new BusinessException(ErrorCode.APPROVAL_NOT_FOUND);
        }
        return convertToApprovalVO(approval);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long id, Long approverId, ApprovalRequest request) {
        Approval approval = approvalMapper.selectById(id);
        if (approval == null) {
            throw new BusinessException(ErrorCode.APPROVAL_NOT_FOUND);
        }
        
        if (approval.getStatus() != 0) {
            throw new BusinessException(ErrorCode.APPROVAL_STATUS_ERROR);
        }
        
        approval.setStatus(1);
        approval.setApproverId(approverId);
        approval.setApproveOpinion(request.getOpinion());
        approval.setApproveTime(LocalDateTime.now());
        
        approvalMapper.updateById(approval);
        
        switch (approval.getApprovalType()) {
            case "PROJECT":
                Project project = projectMapper.selectById(approval.getBusinessId());
                if (project != null) {
                    project.setStatus(2);
                    projectMapper.updateById(project);
                }
                break;
            case "EXPENSE":
                Expense expense = expenseMapper.selectById(approval.getBusinessId());
                if (expense != null) {
                    expense.setStatus(1);
                    expense.setApproverId(approverId);
                    expense.setApproveOpinion(request.getOpinion());
                    expense.setApproveTime(LocalDateTime.now());
                    expenseMapper.updateById(expense);
                    
                    Project proj = projectMapper.selectById(expense.getProjectId());
                    if (proj != null) {
                        proj.setUsedBudget(proj.getUsedBudget().add(expense.getExpenseAmount()));
                        projectMapper.updateById(proj);
                    }
                }
                break;
            case "ACHIEVEMENT":
                Achievement achievement = achievementMapper.selectById(approval.getBusinessId());
                if (achievement != null) {
                    achievement.setStatus(1);
                    achievement.setReviewerId(approverId);
                    achievement.setReviewOpinion(request.getOpinion());
                    achievement.setReviewTime(LocalDateTime.now());
                    achievementMapper.updateById(achievement);
                }
                break;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Long id, Long approverId, ApprovalRequest request) {
        Approval approval = approvalMapper.selectById(id);
        if (approval == null) {
            throw new BusinessException(ErrorCode.APPROVAL_NOT_FOUND);
        }
        
        if (approval.getStatus() != 0) {
            throw new BusinessException(ErrorCode.APPROVAL_STATUS_ERROR);
        }
        
        approval.setStatus(2);
        approval.setApproverId(approverId);
        approval.setApproveOpinion(request.getOpinion());
        approval.setApproveTime(LocalDateTime.now());
        
        approvalMapper.updateById(approval);
        
        switch (approval.getApprovalType()) {
            case "PROJECT":
                Project project = projectMapper.selectById(approval.getBusinessId());
                if (project != null) {
                    project.setStatus(4);
                    projectMapper.updateById(project);
                }
                break;
            case "EXPENSE":
                Expense expense = expenseMapper.selectById(approval.getBusinessId());
                if (expense != null) {
                    expense.setStatus(2);
                    expense.setApproverId(approverId);
                    expense.setApproveOpinion(request.getOpinion());
                    expense.setApproveTime(LocalDateTime.now());
                    expenseMapper.updateById(expense);
                }
                break;
            case "ACHIEVEMENT":
                Achievement achievement = achievementMapper.selectById(approval.getBusinessId());
                if (achievement != null) {
                    achievement.setStatus(2);
                    achievement.setReviewerId(approverId);
                    achievement.setReviewOpinion(request.getOpinion());
                    achievement.setReviewTime(LocalDateTime.now());
                    achievementMapper.updateById(achievement);
                }
                break;
        }
    }

    @Override
    public PageResult<ApprovalVO> getMyApplications(Long applicantId, Integer current, Integer size, String type, Integer status) {
        Page<Approval> page = new Page<>(current, size);
        
        LambdaQueryWrapper<Approval> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Approval::getApplicantId, applicantId);
        
        if (StringUtils.hasText(type)) {
            wrapper.eq(Approval::getApprovalType, type);
        }
        
        if (status != null) {
            wrapper.eq(Approval::getStatus, status);
        }
        
        wrapper.orderByDesc(Approval::getCreateTime);
        
        Page<Approval> result = approvalMapper.selectPage(page, wrapper);
        
        List<ApprovalVO> voList = result.getRecords().stream()
            .map(this::convertToApprovalVO)
            .collect(Collectors.toList());
        
        return new PageResult<>(voList, result.getTotal(), result.getSize(), result.getCurrent());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void withdrawApplication(Long id, Long applicantId) {
        Approval approval = approvalMapper.selectById(id);
        if (approval == null) {
            throw new BusinessException(ErrorCode.APPROVAL_NOT_FOUND);
        }
        
        if (!approval.getApplicantId().equals(applicantId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        
        if (approval.getStatus() != 0) {
            throw new BusinessException(ErrorCode.APPROVAL_STATUS_ERROR);
        }
        
        approvalMapper.deleteById(id);
    }

    private ApprovalVO convertToApprovalVO(Approval approval) {
        ApprovalVO vo = new ApprovalVO();
        vo.setId(approval.getId());
        vo.setApprovalNo(approval.getApprovalNo());
        vo.setApplicantId(approval.getApplicantId());
        vo.setApprovalType(approval.getApprovalType());
        vo.setBusinessId(approval.getBusinessId());
        vo.setTitle(approval.getTitle());
        vo.setContent(approval.getContent());
        vo.setStatus(approval.getStatus());
        vo.setCreateTime(approval.getCreateTime());
        vo.setApproveTime(approval.getApproveTime());
        
        var applicant = userMapper.selectById(approval.getApplicantId());
        if (applicant != null) {
            vo.setApplicantName(applicant.getRealName());
        }
        
        vo.setApprovalTypeText(getApprovalTypeText(approval.getApprovalType()));
        vo.setStatusText(getStatusText(approval.getStatus()));
        
        if ("EXPENSE".equals(approval.getApprovalType())) {
            Expense expense = expenseMapper.selectById(approval.getBusinessId());
            if (expense != null) {
                vo.setAmount(expense.getExpenseAmount());
            }
        }
        
        return vo;
    }

    private String getApprovalTypeText(String type) {
        return switch (type) {
            case "PROJECT" -> "项目立项";
            case "EXPENSE" -> "经费支出";
            case "ACHIEVEMENT" -> "成果审核";
            default -> "未知";
        };
    }

    private String getStatusText(Integer status) {
        return switch (status) {
            case 0 -> "待审批";
            case 1 -> "已通过";
            case 2 -> "已拒绝";
            default -> "未知";
        };
    }
}
