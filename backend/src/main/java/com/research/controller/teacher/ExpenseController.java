package com.research.controller.teacher;

import com.research.common.PageResult;
import com.research.common.Result;
import com.research.dto.request.ExpenseApplyRequest;
import com.research.dto.response.ExpenseVO;
import com.research.security.UserDetailsImpl;
import com.research.service.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "教师端 - 经费管理")
@RestController("teacherExpenseController")
@RequestMapping("/api/teacher/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @Operation(summary = "获取我的经费支出记录")
    @GetMapping
    public Result<PageResult<ExpenseVO>> getMyExpenses(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer status,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        PageResult<ExpenseVO> result = expenseService.getMyExpenses(userDetails.getId(), current, size, status);
        return Result.success(result);
    }

    @Operation(summary = "获取支出详情")
    @GetMapping("/{id}")
    public Result<ExpenseVO> getExpenseDetail(@PathVariable Long id) {
        ExpenseVO detail = expenseService.getExpenseDetail(id);
        return Result.success(detail);
    }

    @Operation(summary = "申请经费支出")
    @PostMapping
    public Result<String> applyExpense(
            @RequestBody @Valid ExpenseApplyRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        expenseService.applyExpense(userDetails.getId(), request);
        return Result.success("申请已提交", null);
    }
}
