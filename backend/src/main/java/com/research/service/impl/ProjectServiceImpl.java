package com.research.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.research.common.BusinessException;
import com.research.common.PageResult;
import com.research.common.constants.ErrorCode;
import com.research.dto.request.BudgetItemRequest;
import com.research.dto.request.ProjectCreateRequest;
import com.research.dto.response.DashboardStatVO;
import com.research.dto.response.ProjectVO;
import com.research.entity.*;
import com.research.mapper.*;
import com.research.service.ProjectService;
import com.research.service.ApprovalService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectServiceImpl implements ProjectService {

    private final ProjectMapper projectMapper;
    private final ProjectMemberMapper projectMemberMapper;
    private final BudgetMapper budgetMapper;
    private final UserMapper userMapper;
    private final ApprovalMapper approvalMapper;
    private final ExpenseMapper expenseMapper;
    private final AchievementMapper achievementMapper;
    private final ApprovalService approvalService;

    @Override
    public PageResult<ProjectVO> getProjectList(Integer current, Integer size, String keyword, Integer status, String type) {
        Page<Project> page = new Page<>(current, size);
        
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                .like(Project::getProjectName, keyword)
                .or()
                .like(Project::getProjectCode, keyword)
            );
        }
        
        if (status != null) {
            wrapper.eq(Project::getStatus, status);
        }
        
        if (StringUtils.hasText(type)) {
            wrapper.eq(Project::getProjectType, type);
        }
        
        wrapper.orderByDesc(Project::getCreateTime);
        
        Page<Project> result = projectMapper.selectPage(page, wrapper);
        
        List<ProjectVO> voList = result.getRecords().stream()
            .map(this::convertToProjectVO)
            .collect(Collectors.toList());
        
        return new PageResult<>(voList, result.getTotal(), result.getSize(), result.getCurrent());
    }

    @Override
    public PageResult<ProjectVO> getMyProjects(Long userId, Integer current, Integer size, Integer status) {
        Page<Project> page = new Page<>(current, size);
        
        LambdaQueryWrapper<Project> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Project::getLeaderId, userId);
        
        if (status != null) {
            wrapper.eq(Project::getStatus, status);
        }
        
        wrapper.orderByDesc(Project::getCreateTime);
        
        Page<Project> result = projectMapper.selectPage(page, wrapper);
        
        List<ProjectVO> voList = result.getRecords().stream()
            .map(this::convertToProjectVO)
            .collect(Collectors.toList());
        
        return new PageResult<>(voList, result.getTotal(), result.getSize(), result.getCurrent());
    }

    @Override
    public ProjectVO getProjectDetail(Long id) {
        Project project = projectMapper.selectById(id);
        if (project == null) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_FOUND);
        }
        return convertToProjectVO(project);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createProject(Long userId, ProjectCreateRequest request) {
        Project project = new Project();
        project.setProjectCode(generateProjectCode());
        project.setProjectName(request.getProjectName());
        project.setProjectType(request.getProjectType());
        project.setLeaderId(userId);
        project.setDescription(request.getDescription());
        project.setStartDate(request.getStartDate());
        project.setEndDate(request.getEndDate());
        project.setBudget(request.getBudget());
        project.setUsedBudget(BigDecimal.ZERO);
        project.setStatus(1);
        project.setProgress(0);
        
        projectMapper.insert(project);

        if (request.getBudgetItems() != null && !request.getBudgetItems().isEmpty()) {
            for (BudgetItemRequest item : request.getBudgetItems()) {
                Budget budget = new Budget();
                budget.setProjectId(project.getId());
                budget.setBudgetItem(item.getBudgetItem());
                budget.setBudgetAmount(item.getBudgetAmount());
                budget.setUsedAmount(BigDecimal.ZERO);
                budget.setDescription(item.getDescription());
                budgetMapper.insert(budget);
            }
        }

        if (request.getMemberIds() != null && !request.getMemberIds().isEmpty()) {
            for (Long memberId : request.getMemberIds()) {
                ProjectMember member = new ProjectMember();
                member.setProjectId(project.getId());
                member.setUserId(memberId);
                member.setRole("MEMBER");
                projectMemberMapper.insert(member);
            }
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProject(Long id, ProjectCreateRequest request) {
        Project project = projectMapper.selectById(id);
        if (project == null) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_FOUND);
        }
        
        project.setProjectName(request.getProjectName());
        project.setProjectType(request.getProjectType());
        project.setDescription(request.getDescription());
        project.setStartDate(request.getStartDate());
        project.setEndDate(request.getEndDate());
        project.setBudget(request.getBudget());
        
        projectMapper.insert(project);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void submitProjectApproval(Long userId, ProjectCreateRequest request) {
        Project project = new Project();
        project.setProjectCode(generateProjectCode());
        project.setProjectName(request.getProjectName());
        project.setProjectType(request.getProjectType());
        project.setLeaderId(userId);
        project.setDescription(request.getDescription());
        project.setStartDate(request.getStartDate());
        project.setEndDate(request.getEndDate());
        project.setBudget(request.getBudget());
        project.setUsedBudget(BigDecimal.ZERO);
        project.setStatus(0);
        project.setProgress(0);
        
        projectMapper.insert(project);
        
        Approval approval = new Approval();
        approval.setApprovalNo(generateApprovalNo("PRJ"));
        approval.setApplicantId(userId);
        approval.setApprovalType("PROJECT");
        approval.setBusinessId(project.getId());
        approval.setTitle("项目立项申请 - " + request.getProjectName());
        approval.setContent("项目类型：" + request.getProjectType() + 
                          "，预算：" + request.getBudget() + 
                          "，描述：" + request.getDescription());
        approval.setStatus(0);
        
        approvalMapper.insert(approval);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProgress(Long id, Integer progress) {
        Project project = projectMapper.selectById(id);
        if (project == null) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_FOUND);
        }
        
        project.setProgress(progress);
        if (progress >= 100) {
            project.setStatus(3);
        }
        
        projectMapper.updateById(project);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void terminateProject(Long id) {
        Project project = projectMapper.selectById(id);
        if (project == null) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_FOUND);
        }
        
        project.setStatus(4);
        projectMapper.updateById(project);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteProject(Long id) {
        Project project = projectMapper.selectById(id);
        if (project == null) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_FOUND);
        }
        
        System.out.println("=== 开始删除项目 ID: " + id);
        
        // 1. 删除项目相关的审批记录
        LambdaQueryWrapper<Approval> approvalWrapper = new LambdaQueryWrapper<>();
        approvalWrapper.eq(Approval::getApprovalType, "PROJECT")
                      .eq(Approval::getBusinessId, id);
        int approvalCount = approvalMapper.delete(approvalWrapper);
        System.out.println("=== 删除审批记录数量：" + approvalCount);
        
        // 2. 删除项目成员
        LambdaQueryWrapper<ProjectMember> memberWrapper = new LambdaQueryWrapper<>();
        memberWrapper.eq(ProjectMember::getProjectId, id);
        int memberCount = projectMemberMapper.delete(memberWrapper);
        System.out.println("=== 删除项目成员数量：" + memberCount);
        
        // 3. 删除项目预算
        LambdaQueryWrapper<Budget> budgetWrapper = new LambdaQueryWrapper<>();
        budgetWrapper.eq(Budget::getProjectId, id);
        int budgetCount = budgetMapper.delete(budgetWrapper);
        System.out.println("=== 删除预算记录数量：" + budgetCount);
        
        // 4. 删除项目相关的经费申请
        LambdaQueryWrapper<Expense> expenseWrapper = new LambdaQueryWrapper<>();
        expenseWrapper.eq(Expense::getProjectId, id);
        int expenseCount = expenseMapper.delete(expenseWrapper);
        System.out.println("=== 删除经费申请数量：" + expenseCount);
        
        // 5. 删除项目相关的成果
        LambdaQueryWrapper<Achievement> achievementWrapper = new LambdaQueryWrapper<>();
        achievementWrapper.eq(Achievement::getProjectId, id);
        int achievementCount = achievementMapper.delete(achievementWrapper);
        System.out.println("=== 删除成果记录数量：" + achievementCount);
        
        // 6. 删除项目本身
        int result = projectMapper.deleteById(id);
        System.out.println("=== 删除项目结果：" + result);
        
        if (result <= 0) {
            throw new BusinessException("删除失败，项目不存在或已被删除");
        }
    }

    @Override
    public DashboardStatVO getAdminDashboardStat() {
        DashboardStatVO vo = new DashboardStatVO();
        
        vo.setPendingCount(approvalMapper.selectCount(
            new LambdaQueryWrapper<com.research.entity.Approval>()
                .eq(com.research.entity.Approval::getStatus, 0)
        ));
        
        // 统计已通过和已拒绝的审批数量
        vo.setApprovedCount(approvalMapper.selectCount(
            new LambdaQueryWrapper<com.research.entity.Approval>()
                .eq(com.research.entity.Approval::getStatus, 1)
        ));
        
        vo.setRejectedCount(approvalMapper.selectCount(
            new LambdaQueryWrapper<com.research.entity.Approval>()
                .eq(com.research.entity.Approval::getStatus, 2)
        ));
        
        vo.setProjectCount(projectMapper.selectCount(null));
        
        vo.setUserCount(userMapper.selectCount(
            new LambdaQueryWrapper<User>()
                .eq(User::getRole, "TEACHER")
        ));
        
        BigDecimal totalBudget = BigDecimal.ZERO;
        BigDecimal usedBudget = BigDecimal.ZERO;
        
        List<Project> projects = projectMapper.selectList(null);
        for (Project project : projects) {
            if (project.getBudget() != null) {
                totalBudget = totalBudget.add(project.getBudget());
            }
            if (project.getUsedBudget() != null) {
                usedBudget = usedBudget.add(project.getUsedBudget());
            }
        }
        
        vo.setTotalBudget(totalBudget);
        vo.setUsedBudget(usedBudget);
        vo.setProcessingCount(0L);
        
        // 统计成果数据
        vo.setAchievementPaperCount(achievementMapper.selectCount(
            new LambdaQueryWrapper<Achievement>()
                .eq(Achievement::getAchievementType, "PAPER")
        ));
        
        vo.setAchievementPatentCount(achievementMapper.selectCount(
            new LambdaQueryWrapper<Achievement>()
                .eq(Achievement::getAchievementType, "PATENT")
        ));
        
        vo.setAchievementSoftwareCount(achievementMapper.selectCount(
            new LambdaQueryWrapper<Achievement>()
                .eq(Achievement::getAchievementType, "SOFTWARE")
        ));
        
        return vo;
    }

    @Override
    public DashboardStatVO getTeacherDashboardStat(Long userId) {
        DashboardStatVO vo = new DashboardStatVO();
        
        vo.setProjectCount(projectMapper.selectCount(
            new LambdaQueryWrapper<Project>()
                .eq(Project::getLeaderId, userId)
        ));
        
        vo.setPendingCount(approvalMapper.selectCount(
            new LambdaQueryWrapper<com.research.entity.Approval>()
                .eq(com.research.entity.Approval::getApplicantId, userId)
                .eq(com.research.entity.Approval::getStatus, 0)
        ));
        
        BigDecimal totalBudget = BigDecimal.ZERO;
        BigDecimal usedBudget = BigDecimal.ZERO;
        
        List<Project> projects = projectMapper.selectList(
            new LambdaQueryWrapper<Project>()
                .eq(Project::getLeaderId, userId)
        );
        
        for (Project project : projects) {
            if (project.getBudget() != null) {
                totalBudget = totalBudget.add(project.getBudget());
            }
            if (project.getUsedBudget() != null) {
                usedBudget = usedBudget.add(project.getUsedBudget());
            }
        }
        
        vo.setTotalBudget(totalBudget);
        vo.setUsedBudget(usedBudget);
        vo.setProcessingCount(0L);
        vo.setUserCount(0L);
        
        return vo;
    }

    private ProjectVO convertToProjectVO(Project project) {
        ProjectVO vo = new ProjectVO();
        vo.setId(project.getId());
        vo.setProjectCode(project.getProjectCode());
        vo.setProjectName(project.getProjectName());
        vo.setProjectType(project.getProjectType());
        vo.setLeaderId(project.getLeaderId());
        vo.setDescription(project.getDescription());
        vo.setStartDate(project.getStartDate());
        vo.setEndDate(project.getEndDate());
        vo.setBudget(project.getBudget());
        vo.setUsedBudget(project.getUsedBudget());
        vo.setStatus(project.getStatus());
        vo.setProgress(project.getProgress());
        vo.setCreateTime(project.getCreateTime());
        
        if (project.getLeaderId() != null) {
            User leader = userMapper.selectById(project.getLeaderId());
            if (leader != null) {
                vo.setLeaderName(leader.getRealName());
            }
        }
        
        vo.setStatusText(getStatusText(project.getStatus()));
        
        return vo;
    }

    private String getStatusText(Integer status) {
        return switch (status) {
            case 0 -> "待立项";
            case 1 -> "立项中";
            case 2 -> "进行中";
            case 3 -> "已完成";
            case 4 -> "已终止";
            default -> "未知";
        };
    }

    private String generateProjectCode() {
        return "PRJ-" + LocalDateTime.now().getYear() + "-" + 
               UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private String generateApprovalNo(String prefix) {
        return prefix + "-" + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ofPattern("yyyyMMdd")) + "-" + 
               UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addProjectMember(Long projectId, Long userId, String role, Long operatorId) {
        // 验证项目是否存在
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_FOUND);
        }
        
        // 验证用户是否存在
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 检查是否已经是成员
        LambdaQueryWrapper<ProjectMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProjectMember::getProjectId, projectId)
               .eq(ProjectMember::getUserId, userId);
        Long count = projectMemberMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("该用户已经是项目成员");
        }
        
        // 添加成员
        ProjectMember member = new ProjectMember();
        member.setProjectId(projectId);
        member.setUserId(userId);
        member.setRole(role);
        projectMemberMapper.insert(member);
    }

    @Override
    public java.util.List<com.research.dto.response.ProjectMemberVO> getProjectMembers(Long projectId) {
        LambdaQueryWrapper<ProjectMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProjectMember::getProjectId, projectId);
        
        List<ProjectMember> members = projectMemberMapper.selectList(wrapper);
        
        return members.stream().map(member -> {
            com.research.dto.response.ProjectMemberVO vo = new com.research.dto.response.ProjectMemberVO();
            vo.setId(member.getId());
            vo.setProjectId(member.getProjectId());
            vo.setUserId(member.getUserId());
            vo.setRole(member.getRole());
            
            // 获取用户信息
            User user = userMapper.selectById(member.getUserId());
            if (user != null) {
                vo.setUsername(user.getUsername());
                vo.setRealName(user.getRealName());
                vo.setEmployeeNo(user.getEmployeeNo());
                vo.setEmail(user.getEmail());
                vo.setPhone(user.getPhone());
            }
            
            return vo;
        }).collect(java.util.stream.Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeProjectMember(Long projectId, Long userId, Long operatorId) {
        LambdaQueryWrapper<ProjectMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProjectMember::getProjectId, projectId)
               .eq(ProjectMember::getUserId, userId);
        
        int result = projectMemberMapper.delete(wrapper);
        
        if (result == 0) {
            throw new BusinessException("成员不存在");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addProjectMemberByRealName(Long projectId, String realName, Long operatorId) {
        // 验证项目是否存在
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_FOUND);
        }
        
        // 尝试根据真实姓名查找用户
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getRealName, realName);
        User user = userMapper.selectOne(wrapper);
        
        Long userId;
        if (user != null) {
            // 如果找到用户，使用其 ID
            userId = user.getId();
            
            // 检查是否已经是成员
            LambdaQueryWrapper<ProjectMember> memberWrapper = new LambdaQueryWrapper<>();
            memberWrapper.eq(ProjectMember::getProjectId, projectId)
                        .eq(ProjectMember::getUserId, userId);
            Long count = projectMemberMapper.selectCount(memberWrapper);
            if (count > 0) {
                throw new BusinessException("该用户已经是项目成员");
            }
        } else {
            // 如果没找到用户，创建新用户
            user = new User();
            user.setRealName(realName);
            user.setUsername("member_" + System.currentTimeMillis());
            user.setPassword("");
            user.setRole("MEMBER");
            userMapper.insert(user);
            userId = user.getId();
        }
        
        // 添加成员，默认为普通成员
        ProjectMember member = new ProjectMember();
        member.setProjectId(projectId);
        member.setUserId(userId);
        member.setRole("MEMBER");
        projectMemberMapper.insert(member);
    }
}
