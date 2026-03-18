package com.research.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class LoginResponse {

    private String token;

    private String username;

    private String realName;

    private String role;

    private String avatar;

    private List<String> permissions;
}
