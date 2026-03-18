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
@TableName("t_expense")
public class Expense extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long projectId;

    private String expenseItem;

    private BigDecimal expenseAmount;

    private LocalDate expenseDate;

    private String description;

    private String invoiceUrl;

    private Integer status;

    private Long applicantId;

    private Long approverId;

    private String approveOpinion;

    private LocalDateTime approveTime;

    @TableField(exist = false)
    private String projectName;

    @TableField(exist = false)
    private String applicantName;
}
