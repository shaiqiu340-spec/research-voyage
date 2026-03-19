package com.research.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Research Process Query Request")
public class ResearchProcessQueryRequest {

    @Schema(description = "Page Number")
    private Integer pageNum = 1;

    @Schema(description = "Page Size")
    private Integer pageSize = 10;

    @Schema(description = "Project ID")
    private Long projectId;

    @Schema(description = "Search Keyword (Title/Content)")
    private String keyword;
}
