package com.research.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.research.common.BusinessException;
import com.research.common.constants.ErrorCode;
import com.research.dto.response.ProjectMemberVO;
import com.research.entity.Project;
import com.research.entity.ProjectMember;
import com.research.entity.Student;
import com.research.entity.User;
import com.research.mapper.ProjectMapper;
import com.research.mapper.ProjectMemberMapper;
import com.research.mapper.StudentMapper;
import com.research.mapper.UserMapper;
import com.research.service.ProjectMemberService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProjectMemberServiceImpl implements ProjectMemberService {

    private final ProjectMemberMapper projectMemberMapper;
    private final ProjectMapper projectMapper;
    private final UserMapper userMapper;
    private final StudentMapper studentMapper;

    @Override
    public List<ProjectMemberVO> getProjectMembers(Long projectId) {
        LambdaQueryWrapper<ProjectMember> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProjectMember::getProjectId, projectId);
        
        List<ProjectMember> members = projectMemberMapper.selectList(wrapper);
        
        return members.stream().map(member -> {
            ProjectMemberVO vo = new ProjectMemberVO();
            vo.setId(member.getId());
            vo.setProjectId(member.getProjectId());
            vo.setUserId(member.getUserId());
            vo.setStudentId(member.getStudentId());
            vo.setRole(member.getRole());
            
            // 如果是教师用户，获取用户信息
            if (member.getUserId() != null) {
                User user = userMapper.selectById(member.getUserId());
                if (user != null) {
                    vo.setUsername(user.getUsername());
                    vo.setRealName(user.getRealName());
                    vo.setEmployeeNo(user.getEmployeeNo());
                    vo.setEmail(user.getEmail());
                    vo.setPhone(user.getPhone());
                }
            }
            
            // 如果是学生，获取学生信息
            if (member.getStudentId() != null) {
                Student student = studentMapper.selectById(member.getStudentId());
                if (student != null) {
                    vo.setStudentNo(student.getStudentNo());
                    vo.setStudentName(student.getRealName());
                    vo.setRealName(student.getRealName());
                    vo.setEmail(student.getEmail());
                    vo.setPhone(student.getPhone());
                    vo.setMajor(student.getMajor());
                    vo.setGrade(student.getGrade());
                }
            }
            
            return vo;
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addProjectMember(Long projectId, String studentNo, Long operatorId) {
        // 验证项目是否存在
        Project project = projectMapper.selectById(projectId);
        if (project == null) {
            throw new BusinessException(ErrorCode.PROJECT_NOT_FOUND);
        }
        
        // 根据学号查找学生
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Student::getStudentNo, studentNo);
        Student student = studentMapper.selectOne(wrapper);
        
        if (student == null) {
            throw new BusinessException("学生不存在：" + studentNo);
        }
        
        Long studentId = student.getId();
        
        // 检查是否已经是成员
        LambdaQueryWrapper<ProjectMember> memberWrapper = new LambdaQueryWrapper<>();
        memberWrapper.eq(ProjectMember::getProjectId, projectId)
                    .eq(ProjectMember::getStudentId, studentId);
        Long count = projectMemberMapper.selectCount(memberWrapper);
        if (count > 0) {
            throw new BusinessException("该学生已经是项目成员");
        }
        
        // 添加学生成员，默认为普通成员
        ProjectMember member = new ProjectMember();
        member.setProjectId(projectId);
        member.setStudentId(studentId);
        member.setRole("MEMBER");
        projectMemberMapper.insert(member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeProjectMember(Long memberId, Long operatorId) {
        ProjectMember member = projectMemberMapper.selectById(memberId);
        if (member == null) {
            throw new BusinessException("成员不存在，成员 ID: " + memberId);
        }
        
        // 不能删除负责人
        if ("LEADER".equals(member.getRole())) {
            throw new BusinessException("不能删除项目负责人");
        }
        
        projectMemberMapper.deleteById(memberId);
    }
}
