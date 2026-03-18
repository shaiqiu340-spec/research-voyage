package com.research.dto.response;

import lombok.Data;

@Data
public class StudentVO {

    private Long id;

    private String studentNo;

    private String realName;

    private Integer gender;

    private String genderText;

    private String email;

    private String phone;

    private Long deptId;

    private String deptName;

    private Integer grade;

    private String major;
}
