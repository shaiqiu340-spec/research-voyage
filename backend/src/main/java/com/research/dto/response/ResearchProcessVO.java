package com.research.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Schema(description = "Research Process VO")
public class ResearchProcessVO {

    @Schema(description = "Process ID")
    private Long id;

    @Schema(description = "Project ID")
    private Long projectId;

    @Schema(description = "Project Name")
    private String projectName;

    @Schema(description = "Process Title")
    private String title;

    @Schema(description = "Process Content")
    private String content;

    @Schema(description = "Record Date")
    private LocalDate recordDate;

    @Schema(description = "Attachments (JSON)")
    private String attachments;

    @Schema(description = "Status (0: Draft, 1: Published)")
    private Integer status;

    @Schema(description = "Create Time")
    private LocalDateTime createTime;

    @Schema(description = "Update Time")
    private LocalDateTime updateTime;
}
