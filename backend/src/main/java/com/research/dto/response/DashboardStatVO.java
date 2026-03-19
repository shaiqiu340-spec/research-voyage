package com.research.dto.response;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DashboardStatVO {

    private Long pendingCount;

    private Long processingCount;

    private Long projectCount;

    private Long userCount;

    private BigDecimal totalBudget;

    private BigDecimal usedBudget;
    
    // 审批统计数据
    private Long approvedCount;
    
    private Long rejectedCount;

    // 成果统计数据
    private Long achievementPaperCount;
    private Long achievementPatentCount;
    private Long achievementSoftwareCount;
}
