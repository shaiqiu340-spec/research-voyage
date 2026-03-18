package com.research.service;

import com.research.common.PageResult;
import com.research.dto.request.LoginRequest;
import com.research.dto.response.LoginResponse;
import com.research.dto.response.UserInfoVO;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    void logout();

    UserInfoVO getCurrentUserInfo();
}
