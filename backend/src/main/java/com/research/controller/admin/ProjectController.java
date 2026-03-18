package com.research.controller.admin;

import com.research.common.PageResult;
import com.research.common.Result;
import com.research.dto.response.ProjectVO;
import com.research.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理端 - 项目管理")
@RestController("adminProjectController")
@RequestMapping("/api/admin/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectService projectService;

    @Operation(summary = "获取项目列表")
    @GetMapping
    public Result<PageResult<ProjectVO>> getProjectList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String type) {
        PageResult<ProjectVO> result = projectService.getProjectList(current, size, keyword, status, type);
        return Result.success(result);
    }

    @Operation(summary = "获取项目详情")
    @GetMapping("/{id}")
    public Result<ProjectVO> getProjectDetail(@PathVariable Long id) {
        ProjectVO detail = projectService.getProjectDetail(id);
        return Result.success(detail);
    }

    @Operation(summary = "终止项目")
    @PutMapping("/{id}/terminate")
    public Result<String> terminateProject(@PathVariable Long id) {
        projectService.terminateProject(id);
        return Result.success("项目已终止", null);
    }

    @Operation(summary = "删除项目")
    @DeleteMapping("/{id}")
    public Result<String> deleteProject(@PathVariable Long id) {
        projectService.deleteProject(id);
        return Result.success("项目已删除", null);
    }
}
