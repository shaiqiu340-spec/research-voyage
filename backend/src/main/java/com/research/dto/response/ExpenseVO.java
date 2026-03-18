package com.research.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ExpenseVO {

    private Long id;

    private Long projectId;

    private String projectName;

    private String expenseItem;

    private BigDecimal expenseAmount;

    private LocalDate expenseDate;

    private String description;

    private String invoiceUrl;

    private Integer status;

    private String statusText;

    private Long applicantId;

    private String applicantName;

    private String approveOpinion;

    private LocalDateTime approveTime;

    private LocalDateTime createTime;
}
