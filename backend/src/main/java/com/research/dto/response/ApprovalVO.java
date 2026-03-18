package com.research.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ApprovalVO {

    private Long id;

    private String approvalNo;

    private Long applicantId;

    private String applicantName;

    private String approvalType;

    private String approvalTypeText;

    private Long businessId;

    private String title;

    private String content;

    private Integer status;

    private String statusText;

    private BigDecimal amount;

    private LocalDateTime createTime;

    private LocalDateTime approveTime;
}
