package com.research.dto.request;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
public class StudentCreateRequest {

    @NotBlank(message = "学号不能为空")
    private String studentNo;

    @NotBlank(message = "姓名不能为空")
    private String realName;

    private Integer gender;

    private String email;

    private String phone;

    private Long deptId;

    @NotNull(message = "年级不能为空")
    private Integer grade;

    @NotBlank(message = "专业不能为空")
    private String major;
}
