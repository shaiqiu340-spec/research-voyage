package com.research.controller.teacher;

import com.research.common.Result;
import com.research.dto.response.ProjectMemberVO;
import com.research.security.UserDetailsImpl;
import com.research.service.ProjectMemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "教师端 - 项目成员管理")
@RestController
@RequestMapping("/api/teacher/members")
@RequiredArgsConstructor
public class ProjectMemberController {

    private final ProjectMemberService projectMemberService;

    @Operation(summary = "获取项目成员列表")
    @GetMapping
    public Result<List<ProjectMemberVO>> getProjectMembers(
            @RequestParam Long projectId) {
        List<ProjectMemberVO> members = projectMemberService.getProjectMembers(projectId);
        return Result.success(members);
    }

    @Operation(summary = "添加项目成员")
    @PostMapping
    public Result<String> addProjectMember(
            @RequestParam Long projectId,
            @RequestParam String studentNo,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        projectMemberService.addProjectMember(projectId, studentNo, userDetails.getId());
        return Result.success("成员添加成功", null);
    }

    @Operation(summary = "删除项目成员")
    @DeleteMapping("/{id}")
    public Result<String> removeProjectMember(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        projectMemberService.removeProjectMember(id, userDetails.getId());
        return Result.success("成员已删除", null);
    }
}
