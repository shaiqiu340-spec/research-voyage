package com.research.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "Research Process Create Request")
public class ResearchProcessCreateRequest {

    @Schema(description = "Project ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long projectId;

    @Schema(description = "Process Title", requiredMode = Schema.RequiredMode.REQUIRED)
    private String title;

    @Schema(description = "Process Content", requiredMode = Schema.RequiredMode.REQUIRED)
    private String content;

    @Schema(description = "Record Date", requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDate recordDate;

    @Schema(description = "Attachments (JSON)")
    private String attachments;

    @Schema(description = "Status (0: Draft, 1: Published)")
    private Integer status;
}
