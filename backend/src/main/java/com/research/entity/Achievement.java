package com.research.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_achievement")
public class Achievement extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long projectId;

    private String achievementName;

    private String achievementType;

    private String author;

    private LocalDate publishDate;

    private String journalOrPatent;

    private BigDecimal impactFactor;

    private String partitionLevel;

    private String summary;

    private String attachment;

    private Boolean isPublic;

    private Integer status;

    private Long applicantId;

    private Long reviewerId;

    private String reviewOpinion;

    private LocalDateTime reviewTime;

    @TableField(exist = false)
    private String projectName;

    @TableField(exist = false)
    private String applicantName;
}
