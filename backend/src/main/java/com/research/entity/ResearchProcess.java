package com.research.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_research_process")
public class ResearchProcess extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * Associated Project ID
     */
    private Long projectId;

    /**
     * Process Title
     */
    private String title;

    /**
     * Process Content/Description
     */
    private String content;

    /**
     * Record Date
     */
    private LocalDate recordDate;

    /**
     * Attachments (JSON string or file path)
     */
    private String attachments;

    /**
     * Status (e.g., 0: Draft, 1: Published)
     */
    private Integer status;
}
