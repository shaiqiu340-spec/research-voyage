package com.research.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDate;

@Data
@Schema(description = "Research Process Update Request")
public class ResearchProcessUpdateRequest {

    @Schema(description = "Process ID", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(description = "Project ID")
    private Long projectId;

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
}
