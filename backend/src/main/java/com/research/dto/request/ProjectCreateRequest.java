package com.research.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
public class ProjectCreateRequest {

    @NotBlank(message = "项目名称不能为空")
    private String projectName;

    private String projectCode;

    private String projectType;

    @NotNull(message = "开始日期不能为空")
    private LocalDate startDate;

    @NotNull(message = "结束日期不能为空")
    private LocalDate endDate;

    @NotNull(message = "预算金额不能为空")
    private BigDecimal budget;

    private String description;

    private List<Long> memberIds;

    private List<BudgetItemRequest> budgetItems;
}
