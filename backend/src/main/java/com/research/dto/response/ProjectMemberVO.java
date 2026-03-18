package com.research.dto.response;

import lombok.Data;

@Data
public class ProjectMemberVO {

    private Long id;

    private Long projectId;

    private Long userId;

    private Long studentId;

    private String username;

    private String realName;

    private String studentNo;

    private String studentName;

    private String role;

    private String employeeNo;

    private String email;

    private String phone;

    private String major;

    private Integer grade;
}
