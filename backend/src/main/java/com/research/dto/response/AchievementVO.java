package com.research.dto.response;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class AchievementVO {

    private Long id;

    private Long projectId;

    private String projectName;

    private String achievementName;

    private String achievementType;

    private String achievementTypeText;

    private String author;

    private LocalDate publishDate;

    private String journalOrPatent;

    private BigDecimal impactFactor;

    private String partitionLevel;

    private String summary;

    private String attachment;

    private Boolean isPublic;

    private Integer status;

    private String statusText;

    private Long applicantId;

    private String applicantName;

    private String reviewOpinion;

    private LocalDateTime reviewTime;

    private LocalDateTime createTime;
}
