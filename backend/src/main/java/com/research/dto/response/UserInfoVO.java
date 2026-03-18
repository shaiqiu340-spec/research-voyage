package com.research.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class UserInfoVO {

    private Long id;

    private String username;

    private String realName;

    private String employeeNo;

    private Integer gender;

    private String email;

    private String phone;

    private Long deptId;

    private String deptName;

    private String role;

    private Integer status;

    private String avatar;

    private LocalDateTime createTime;
}
