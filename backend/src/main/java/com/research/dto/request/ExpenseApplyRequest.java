package com.research.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ExpenseApplyRequest {

    @NotNull(message = "项目ID不能为空")
    private Long projectId;

    @NotBlank(message = "支出项不能为空")
    private String expenseItem;

    @NotNull(message = "支出金额不能为空")
    private BigDecimal expenseAmount;

    private LocalDate expenseDate;

    private String description;

    private String invoiceUrl;
}
