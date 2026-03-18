package com.research.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_student")
public class Student extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String studentNo;

    private String realName;

    private Integer gender;

    private String email;

    private String phone;

    private Long deptId;

    private Integer grade;

    private String major;

    @TableField(exist = false)
    private String deptName;
}
