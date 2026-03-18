package com.research.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.research.common.PageResult;
import com.research.dto.request.UserCreateRequest;
import com.research.dto.request.UserUpdateRequest;
import com.research.dto.response.UserInfoVO;
import com.research.entity.User;

public interface UserService {

    User getByUsername(String username);

    User getById(Long id);

    UserInfoVO getUserDetail(Long id);

    PageResult<UserInfoVO> getUserList(Integer current, Integer size, String keyword, String role, Integer status);

    void createUser(UserCreateRequest request);

    void updateUser(Long id, UserUpdateRequest request);

    void deleteUser(Long id);

    void resetPassword(Long id);

    void updateStatus(Long id, Integer status);
}
