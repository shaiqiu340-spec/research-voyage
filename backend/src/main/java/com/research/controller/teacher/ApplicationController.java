package com.research.controller.teacher;

import com.research.common.PageResult;
import com.research.common.Result;
import com.research.dto.response.ApprovalVO;
import com.research.security.UserDetailsImpl;
import com.research.service.ApprovalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "教师端 - 申请管理")
@RestController
@RequestMapping("/api/teacher/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApprovalService approvalService;

    @Operation(summary = "获取我的申请列表")
    @GetMapping
    public Result<PageResult<ApprovalVO>> getMyApplications(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer status,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        PageResult<ApprovalVO> result = approvalService.getMyApplications(userDetails.getId(), current, size, type, status);
        return Result.success(result);
    }

    @Operation(summary = "获取申请详情")
    @GetMapping("/{id}")
    public Result<ApprovalVO> getApplicationDetail(@PathVariable Long id) {
        ApprovalVO detail = approvalService.getApprovalDetail(id);
        return Result.success(detail);
    }

    @Operation(summary = "撤回申请")
    @PostMapping("/{id}/withdraw")
    public Result<String> withdrawApplication(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        approvalService.withdrawApplication(id, userDetails.getId());
        return Result.success("撤回成功", null);
    }
}
