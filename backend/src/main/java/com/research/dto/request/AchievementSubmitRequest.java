package com.research.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class AchievementSubmitRequest {

    private Long projectId;

    @NotBlank(message = "成果名称不能为空")
    private String achievementName;

    @NotBlank(message = "成果类型不能为空")
    private String achievementType;

    private String author;

    private LocalDate publishDate;

    private String journalOrPatent;

    private BigDecimal impactFactor;

    private String partitionLevel;

    private String summary;

    private String attachment;
}
