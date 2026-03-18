package com.research.dto.request;

import jakarta.validation.constraints.Email;
import lombok.Data;

@Data
public class UserUpdateRequest {

    private String realName;

    private Integer gender;

    @Email(message = "邮箱格式不正确")
    private String email;

    private String phone;

    private Long deptId;

    private Integer status;
}
