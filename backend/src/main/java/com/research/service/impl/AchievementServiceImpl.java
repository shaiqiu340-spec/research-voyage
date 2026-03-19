package com.research.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.research.common.BusinessException;
import com.research.common.PageResult;
import com.research.common.constants.ErrorCode;
import com.research.dto.request.AchievementSubmitRequest;
import com.research.dto.response.AchievementVO;
import com.research.entity.Achievement;
import com.research.entity.Approval;
import com.research.mapper.AchievementMapper;
import com.research.mapper.ApprovalMapper;
import com.research.mapper.ProjectMapper;
import com.research.mapper.UserMapper;
import com.research.service.AchievementService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AchievementServiceImpl implements AchievementService {

    private final AchievementMapper achievementMapper;
    private final ProjectMapper projectMapper;
    private final UserMapper userMapper;
    private final ApprovalMapper approvalMapper;

    @Override
    public PageResult<AchievementVO> getAchievementList(Integer current, Integer size, Long projectId, String type, Integer status) {
        Page<Achievement> page = new Page<>(current, size);
        
        LambdaQueryWrapper<Achievement> wrapper = new LambdaQueryWrapper<>();
        
        if (projectId != null) {
            wrapper.eq(Achievement::getProjectId, projectId);
        }
        
        if (StringUtils.hasText(type)) {
            wrapper.eq(Achievement::getAchievementType, type);
        }
        
        if (status != null) {
            wrapper.eq(Achievement::getStatus, status);
        }
        
        wrapper.orderByDesc(Achievement::getCreateTime);
        
        Page<Achievement> result = achievementMapper.selectPage(page, wrapper);
        
        List<AchievementVO> voList = result.getRecords().stream()
            .map(this::convertToAchievementVO)
            .collect(Collectors.toList());
        
        return new PageResult<>(voList, result.getTotal(), result.getSize(), result.getCurrent());
    }

    @Override
    public PageResult<AchievementVO> getMyAchievements(Long applicantId, Integer current, Integer size, String type, Integer status) {
        Page<Achievement> page = new Page<>(current, size);
        
        LambdaQueryWrapper<Achievement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Achievement::getApplicantId, applicantId);
        
        if (StringUtils.hasText(type)) {
            wrapper.eq(Achievement::getAchievementType, type);
        }
        
        if (status != null) {
            wrapper.eq(Achievement::getStatus, status);
        }
        
        wrapper.orderByDesc(Achievement::getCreateTime);
        
        Page<Achievement> result = achievementMapper.selectPage(page, wrapper);
        
        List<AchievementVO> voList = result.getRecords().stream()
            .map(this::convertToAchievementVO)
            .collect(Collectors.toList());
        
        return new PageResult<>(voList, result.getTotal(), result.getSize(), result.getCurrent());
    }

    @Override
    public AchievementVO getAchievementDetail(Long id) {
        Achievement achievement = achievementMapper.selectById(id);
        if (achievement == null) {
            throw new BusinessException("成果不存在");
        }
        return convertToAchievementVO(achievement);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitAchievement(Long applicantId, AchievementSubmitRequest request) {
        Achievement achievement = new Achievement();
        achievement.setProjectId(request.getProjectId());
        achievement.setAchievementName(request.getAchievementName());
        achievement.setAchievementType(request.getAchievementType());
        achievement.setAuthor(request.getAuthor());
        achievement.setPublishDate(request.getPublishDate());
        achievement.setJournalOrPatent(request.getJournalOrPatent());
        achievement.setImpactFactor(request.getImpactFactor());
        achievement.setPartitionLevel(request.getPartitionLevel());
        achievement.setSummary(request.getSummary());
        achievement.setAttachment(request.getAttachment());
        achievement.setIsPublic(false); // 默认不公开
        achievement.setStatus(0);
        achievement.setApplicantId(applicantId);
        
        achievementMapper.insert(achievement);

        Approval approval = new Approval();
        approval.setApprovalNo(generateApprovalNo("ACH"));
        approval.setApplicantId(applicantId);
        approval.setApprovalType("ACHIEVEMENT");
        approval.setBusinessId(achievement.getId());
        approval.setTitle("成果审核 - " + request.getAchievementName());
        approval.setContent("成果类型：" + getAchievementTypeText(request.getAchievementType()) + 
                          "，期刊/专利：" + request.getJournalOrPatent());
        approval.setStatus(0);
        
        approvalMapper.insert(approval);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAchievement(Long id) {
        Achievement achievement = achievementMapper.selectById(id);
        if (achievement == null) {
            throw new BusinessException("成果不存在");
        }
        
        // 使用 MyBatis-Plus 的 deleteById 方法进行逻辑删除
        boolean removed = achievementMapper.deleteById(id) > 0;
        
        if (!removed) {
            throw new BusinessException("删除失败，记录不存在或已被删除");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void togglePublicStatus(Long id, Long userId) {
        Achievement achievement = achievementMapper.selectById(id);
        if (achievement == null) {
            throw new BusinessException("成果不存在");
        }
        
        if (!achievement.getApplicantId().equals(userId)) {
            throw new BusinessException("无权操作此成果");
        }
        
        // 切换公开状态
        achievement.setIsPublic(achievement.getIsPublic() == null || !achievement.getIsPublic());
        achievementMapper.updateById(achievement);
    }

    @Override
    public PageResult<AchievementVO> getPublicAchievements(Integer current, Integer size, String keyword, String type) {
        Page<Achievement> page = new Page<>(current, size);
        
        LambdaQueryWrapper<Achievement> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Achievement::getIsPublic, true);
        
        if (StringUtils.hasText(keyword)) {
            wrapper.like(Achievement::getAchievementName, keyword);
        }
        
        if (StringUtils.hasText(type)) {
            wrapper.eq(Achievement::getAchievementType, type);
        }
        
        wrapper.orderByDesc(Achievement::getCreateTime);
        
        Page<Achievement> result = achievementMapper.selectPage(page, wrapper);
        
        List<AchievementVO> voList = result.getRecords().stream()
            .map(this::convertToAchievementVO)
            .collect(Collectors.toList());
        
        return new PageResult<>(voList, result.getTotal(), result.getSize(), result.getCurrent());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminTogglePublicStatus(Long id) {
        Achievement achievement = achievementMapper.selectById(id);
        if (achievement == null) {
            throw new BusinessException("成果不存在");
        }
        
        achievement.setIsPublic(achievement.getIsPublic() == null || !achievement.getIsPublic());
        achievementMapper.updateById(achievement);
    }

    private AchievementVO convertToAchievementVO(Achievement achievement) {
        AchievementVO vo = new AchievementVO();
        vo.setId(achievement.getId());
        vo.setProjectId(achievement.getProjectId());
        vo.setAchievementName(achievement.getAchievementName());
        vo.setAchievementType(achievement.getAchievementType());
        vo.setAuthor(achievement.getAuthor());
        vo.setPublishDate(achievement.getPublishDate());
        vo.setJournalOrPatent(achievement.getJournalOrPatent());
        vo.setImpactFactor(achievement.getImpactFactor());
        vo.setPartitionLevel(achievement.getPartitionLevel());
        vo.setSummary(achievement.getSummary());
        vo.setAttachment(achievement.getAttachment());
        vo.setIsPublic(achievement.getIsPublic());
        vo.setStatus(achievement.getStatus());
        vo.setApplicantId(achievement.getApplicantId());
        vo.setReviewOpinion(achievement.getReviewOpinion());
        vo.setReviewTime(achievement.getReviewTime());
        vo.setCreateTime(achievement.getCreateTime());
        
        if (achievement.getProjectId() != null) {
            var project = projectMapper.selectById(achievement.getProjectId());
            if (project != null) {
                vo.setProjectName(project.getProjectName());
            }
        }
        
        var applicant = userMapper.selectById(achievement.getApplicantId());
        if (applicant != null) {
            vo.setApplicantName(applicant.getRealName());
        }
        
        vo.setAchievementTypeText(getAchievementTypeText(achievement.getAchievementType()));
        vo.setStatusText(getStatusText(achievement.getStatus()));
        
        return vo;
    }

    private String getAchievementTypeText(String type) {
        return switch (type) {
            case "PAPER" -> "论文";
            case "PATENT" -> "专利";
            case "SOFTWARE" -> "软件著作权";
            default -> "未知";
        };
    }

    private String getStatusText(Integer status) {
        return switch (status) {
            case 0 -> "待审核";
            case 1 -> "已通过";
            case 2 -> "已驳回";
            default -> "未知";
        };
    }

    private String generateApprovalNo(String prefix) {
        return prefix + "-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + 
               String.format("%04d", (int)(Math.random() * 10000));
    }
}
