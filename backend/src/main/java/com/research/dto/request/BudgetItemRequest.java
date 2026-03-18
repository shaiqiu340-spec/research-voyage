package com.research.dto.request;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class BudgetItemRequest {

    private String budgetItem;

    private BigDecimal budgetAmount;

    private String description;
}
