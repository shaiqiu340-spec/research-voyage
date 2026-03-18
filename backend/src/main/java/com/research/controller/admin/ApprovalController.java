package com.research.controller.admin;

import com.research.common.PageResult;
import com.research.common.Result;
import com.research.dto.request.ApprovalRequest;
import com.research.dto.response.ApprovalVO;
import com.research.security.UserDetailsImpl;
import com.research.service.ApprovalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理端 - 审批管理")
@RestController
@RequestMapping("/api/admin/approvals")
@RequiredArgsConstructor
public class ApprovalController {

    private final ApprovalService approvalService;

    @Operation(summary = "获取待审批列表")
    @GetMapping("/pending")
    public Result<PageResult<ApprovalVO>> getPendingList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String approvalType) {
        PageResult<ApprovalVO> result = approvalService.getPendingList(current, size, approvalType);
        return Result.success(result);
    }

    @Operation(summary = "获取审批详情")
    @GetMapping("/{id}")
    public Result<ApprovalVO> getApprovalDetail(@PathVariable Long id) {
        ApprovalVO detail = approvalService.getApprovalDetail(id);
        return Result.success(detail);
    }

    @Operation(summary = "审批通过")
    @PostMapping("/{id}/approve")
    public Result<String> approve(
            @PathVariable Long id,
            @RequestBody ApprovalRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        approvalService.approve(id, userDetails.getId(), request);
        return Result.success("审批通过", null);
    }

    @Operation(summary = "审批拒绝")
    @PostMapping("/{id}/reject")
    public Result<String> reject(
            @PathVariable Long id,
            @RequestBody ApprovalRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        approvalService.reject(id, userDetails.getId(), request);
        return Result.success("已拒绝", null);
    }
}
