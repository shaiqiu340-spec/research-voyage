package com.research.service;

import com.research.common.PageResult;
import com.research.dto.request.ApprovalRequest;
import com.research.dto.request.ExpenseApplyRequest;
import com.research.dto.request.ProjectCreateRequest;
import com.research.dto.response.ApprovalVO;
import com.research.dto.response.DashboardStatVO;
import com.research.dto.response.ExpenseVO;
import com.research.dto.response.ProjectVO;

import java.util.List;

public interface ProjectService {

    PageResult<ProjectVO> getProjectList(Integer current, Integer size, String keyword, Integer status, String type);

    PageResult<ProjectVO> getMyProjects(Long userId, Integer current, Integer size, Integer status);

    ProjectVO getProjectDetail(Long id);

    void createProject(Long userId, ProjectCreateRequest request);

    void submitProjectApproval(Long userId, ProjectCreateRequest request);

    void updateProject(Long id, ProjectCreateRequest request);

    void updateProgress(Long id, Integer progress);

    void terminateProject(Long id);

    void deleteProject(Long id);

    DashboardStatVO getAdminDashboardStat();

    DashboardStatVO getTeacherDashboardStat(Long userId);

    void addProjectMember(Long projectId, Long userId, String role, Long operatorId);

    java.util.List<com.research.dto.response.ProjectMemberVO> getProjectMembers(Long projectId);

    void removeProjectMember(Long projectId, Long userId, Long operatorId);

    void addProjectMemberByRealName(Long projectId, String realName, Long operatorId);
}
