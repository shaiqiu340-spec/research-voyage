package com.research.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.research.common.BusinessException;
import com.research.common.PageResult;
import com.research.common.constants.ErrorCode;
import com.research.dto.request.ExpenseApplyRequest;
import com.research.dto.response.ExpenseVO;
import com.research.entity.Approval;
import com.research.entity.Expense;
import com.research.entity.Project;
import com.research.mapper.ApprovalMapper;
import com.research.mapper.ExpenseMapper;
import com.research.mapper.ProjectMapper;
import com.research.mapper.UserMapper;
import com.research.service.ExpenseService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseMapper expenseMapper;
    private final ProjectMapper projectMapper;
    private final UserMapper userMapper;
    private final ApprovalMapper approvalMapper;

    @Override
    public PageResult<ExpenseVO> getExpenseList(Integer current, Integer size, Long projectId, Integer status) {
        Page<Expense> page = new Page<>(current, size);
        
        LambdaQueryWrapper<Expense> wrapper = new LambdaQueryWrapper<>();
        
        if (projectId != null) {
            wrapper.eq(Expense::getProjectId, projectId);
        }
        
        if (status != null) {
            wrapper.eq(Expense::getStatus, status);
        }
        
        wrapper.orderByDesc(Expense::getCreateTime);
        
        Page<Expense> result = expenseMapper.selectPage(page, wrapper);
        
        List<ExpenseVO> voList = result.getRecords().stream()
            .map(this::convertToExpenseVO)
            .collect(Collectors.toList());
        
        return new PageResult<>(voList, result.getTotal(), result.getSize(), result.getCurrent());
    }

    @Override
    public PageResult<ExpenseVO> getMyExpenses(Long applicantId, Integer current, Integer size, Integer status) {
        Page<Expense> page = new Page<>(current, size);
        
        LambdaQueryWrapper<Expense> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Expense::getApplicantId, applicantId);
        
        if (status != null) {
            wrapper.eq(Expense::getStatus, status);
        }
        
        wrapper.orderByDesc(Expense::getCreateTime);
        
        Page<Expense> result = expenseMapper.selectPage(page, wrapper);
        
        List<ExpenseVO> voList = result.getRecords().stream()
            .map(this::convertToExpenseVO)
            .collect(Collectors.toList());
        
        return new PageResult<>(voList, result.getTotal(), result.getSize(), result.getCurrent());
    }

    @Override
    public ExpenseVO getExpenseDetail(Long id) {
        Expense expense = expenseMapper.selectById(id);
        if (expense == null) {
            throw new BusinessException(ErrorCode.EXPENSE_NOT_FOUND);
        }
        return convertToExpenseVO(expense);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void applyExpense(Long applicantId, ExpenseApplyRequest request) {
        Project project = projectMapper.selectById(request.getProjectId());
        if (project == null) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_FOUND);
        }
        
        BigDecimal remainingBudget = project.getBudget().subtract(project.getUsedBudget());
        if (request.getExpenseAmount().compareTo(remainingBudget) > 0) {
            throw new BusinessException(ErrorCode.BUDGET_NOT_ENOUGH);
        }

        Expense expense = new Expense();
        expense.setProjectId(request.getProjectId());
        expense.setExpenseItem(request.getExpenseItem());
        expense.setExpenseAmount(request.getExpenseAmount());
        expense.setExpenseDate(request.getExpenseDate());
        expense.setDescription(request.getDescription());
        expense.setInvoiceUrl(request.getInvoiceUrl());
        expense.setStatus(0);
        expense.setApplicantId(applicantId);
        
        expenseMapper.insert(expense);

        Approval approval = new Approval();
        approval.setApprovalNo(generateApprovalNo("EXP"));
        approval.setApplicantId(applicantId);
        approval.setApprovalType("EXPENSE");
        approval.setBusinessId(expense.getId());
        approval.setTitle("经费支出申请 - " + request.getExpenseItem());
        approval.setContent("申请金额：" + request.getExpenseAmount() + "，说明：" + request.getDescription());
        approval.setStatus(0);
        
        approvalMapper.insert(approval);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteExpense(Long id) {
        Expense expense = expenseMapper.selectById(id);
        if (expense == null) {
            throw new BusinessException(ErrorCode.EXPENSE_NOT_FOUND);
        }
        
        // 使用 MyBatis-Plus 的 deleteById 方法进行逻辑删除
        boolean removed = expenseMapper.deleteById(id) > 0;
        
        if (!removed) {
            throw new BusinessException("删除失败，记录不存在或已被删除");
        }
    }

    private ExpenseVO convertToExpenseVO(Expense expense) {
        ExpenseVO vo = new ExpenseVO();
        vo.setId(expense.getId());
        vo.setProjectId(expense.getProjectId());
        vo.setExpenseItem(expense.getExpenseItem());
        vo.setExpenseAmount(expense.getExpenseAmount());
        vo.setExpenseDate(expense.getExpenseDate());
        vo.setDescription(expense.getDescription());
        vo.setInvoiceUrl(expense.getInvoiceUrl());
        vo.setStatus(expense.getStatus());
        vo.setApplicantId(expense.getApplicantId());
        vo.setApproveOpinion(expense.getApproveOpinion());
        vo.setApproveTime(expense.getApproveTime());
        vo.setCreateTime(expense.getCreateTime());
        
        Project project = projectMapper.selectById(expense.getProjectId());
        if (project != null) {
            vo.setProjectName(project.getProjectName());
        }
        
        var applicant = userMapper.selectById(expense.getApplicantId());
        if (applicant != null) {
            vo.setApplicantName(applicant.getRealName());
        }
        
        vo.setStatusText(getStatusText(expense.getStatus()));
        
        return vo;
    }

    private String getStatusText(Integer status) {
        return switch (status) {
            case 0 -> "待审批";
            case 1 -> "已通过";
            case 2 -> "已拒绝";
            default -> "未知";
        };
    }

    private String generateApprovalNo(String prefix) {
        return prefix + "-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + 
               String.format("%04d", (int)(Math.random() * 10000));
    }
}
