package com.research.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class ProjectVO {

    private Long id;

    private String projectCode;

    private String projectName;

    private String projectType;

    private Long leaderId;

    private String leaderName;

    private String description;

    private LocalDate startDate;

    private LocalDate endDate;

    private BigDecimal budget;

    private BigDecimal usedBudget;

    private Integer status;

    private String statusText;

    private Integer progress;

    private LocalDateTime createTime;
}
