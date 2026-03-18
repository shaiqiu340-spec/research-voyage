package com.research.controller.admin;

import com.research.common.PageResult;
import com.research.common.Result;
import com.research.dto.response.ExpenseVO;
import com.research.service.ExpenseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理端 - 经费管理")
@RestController("adminExpenseController")
@RequestMapping("/api/admin/expenses")
@RequiredArgsConstructor
public class ExpenseController {

    private final ExpenseService expenseService;

    @Operation(summary = "获取经费支出记录")
    @GetMapping
    public Result<PageResult<ExpenseVO>> getExpenseList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) Integer status) {
        PageResult<ExpenseVO> result = expenseService.getExpenseList(current, size, projectId, status);
        return Result.success(result);
    }

    @Operation(summary = "获取支出详情")
    @GetMapping("/{id}")
    public Result<ExpenseVO> getExpenseDetail(@PathVariable Long id) {
        ExpenseVO detail = expenseService.getExpenseDetail(id);
        return Result.success(detail);
    }

    @Operation(summary = "删除支出记录")
    @DeleteMapping("/{id}")
    public Result<String> deleteExpense(@PathVariable Long id) {
        expenseService.deleteExpense(id);
        return Result.success("记录已删除", null);
    }
}
