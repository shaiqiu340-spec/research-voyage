package com.research.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_approval")
public class Approval extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String approvalNo;

    private Long applicantId;

    private String approvalType;

    private Long businessId;

    private String title;

    private String content;

    private Integer status;

    private Long approverId;

    private String approveOpinion;

    private LocalDateTime approveTime;

    @TableField(exist = false)
    private String applicantName;

    @TableField(exist = false)
    private String approverName;
}
