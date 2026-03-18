package com.research.controller.teacher;

import com.research.common.PageResult;
import com.research.common.Result;
import com.research.dto.request.ProjectCreateRequest;
import com.research.dto.response.ProjectVO;
import com.research.security.UserDetailsImpl;
import com.research.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "教师端 - 项目管理")
@RestController("teacherProjectController")
@RequestMapping("/api/teacher/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @Operation(summary = "获取我的项目列表")
    @GetMapping
    public Result<PageResult<ProjectVO>> getMyProjects(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        PageResult<ProjectVO> result = projectService.getMyProjects(userDetails.getId(), current, size, status);
        return Result.success(result);
    }

    @Operation(summary = "获取项目详情")
    @GetMapping("/{id}")
    public Result<ProjectVO> getProjectDetail(@PathVariable Long id) {
        ProjectVO detail = projectService.getProjectDetail(id);
        return Result.success(detail);
    }

    @Operation(summary = "创建项目申请")
    @PostMapping
    public Result<String> createProject(
            @RequestBody @Valid ProjectCreateRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        projectService.createProject(userDetails.getId(), request);
        return Result.success("申请已提交", null);
    }

    @Operation(summary = "提交项目立项审批")
    @PostMapping("/approval")
    public Result<String> submitProjectApproval(
            @RequestBody @Valid ProjectCreateRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        projectService.submitProjectApproval(userDetails.getId(), request);
        return Result.success("立项申请已提交，等待审批", null);
    }

    @Operation(summary = "更新项目")
    @PutMapping("/{id}")
    public Result<String> updateProject(
            @PathVariable Long id,
            @RequestBody @Valid ProjectCreateRequest request) {
        projectService.updateProject(id, request);
        return Result.success("更新成功", null);
    }

    @Operation(summary = "更新项目进度")
    @PutMapping("/{id}/progress")
    public Result<String> updateProgress(
            @PathVariable Long id,
            @RequestParam Integer progress) {
        projectService.updateProgress(id, progress);
        return Result.success("进度更新成功", null);
    }

    @Operation(summary = "添加项目成员")
    @PostMapping("/{id}/members")
    public Result<String> addProjectMember(
            @PathVariable Long id,
            @RequestParam Long userId,
            @RequestParam(defaultValue = "MEMBER") String role,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        projectService.addProjectMember(id, userId, role, userDetails.getId());
        return Result.success("成员添加成功", null);
    }

    @Operation(summary = "获取项目成员列表")
    @GetMapping("/{id}/members")
    public Result<java.util.List<com.research.dto.response.ProjectMemberVO>> getProjectMembers(
            @PathVariable Long id) {
        return Result.success(projectService.getProjectMembers(id));
    }

    @Operation(summary = "删除项目成员")
    @DeleteMapping("/{id}/members/{userId}")
    public Result<String> removeProjectMember(
            @PathVariable Long id,
            @PathVariable Long userId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        projectService.removeProjectMember(id, userId, userDetails.getId());
        return Result.success("成员已删除", null);
    }

    @Operation(summary = "根据姓名添加项目成员")
    @PostMapping("/{id}/members/by-realname")
    public Result<String> addProjectMemberByRealName(
            @PathVariable Long id,
            @RequestParam String realName,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        projectService.addProjectMemberByRealName(id, realName, userDetails.getId());
        return Result.success("成员添加成功", null);
    }
}



