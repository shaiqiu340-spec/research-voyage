package com.research.service;

import com.research.dto.response.ProjectMemberVO;

import java.util.List;

public interface ProjectMemberService {
    
    List<ProjectMemberVO> getProjectMembers(Long projectId);
    
    void addProjectMember(Long projectId, String realName, Long operatorId);
    
    void removeProjectMember(Long memberId, Long operatorId);
}
