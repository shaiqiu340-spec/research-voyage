package com.research.controller.admin;

import com.research.common.PageResult;
import com.research.common.Result;
import com.research.dto.request.UserCreateRequest;
import com.research.dto.request.UserUpdateRequest;
import com.research.dto.response.UserInfoVO;
import com.research.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理端 - 用户管理")
@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "获取用户列表")
    @GetMapping
    public Result<PageResult<UserInfoVO>> getUserList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Integer status) {
        PageResult<UserInfoVO> result = userService.getUserList(current, size, keyword, role, status);
        return Result.success(result);
    }

    @Operation(summary = "获取用户详情")
    @GetMapping("/{id}")
    public Result<UserInfoVO> getUserDetail(@PathVariable Long id) {
        UserInfoVO detail = userService.getUserDetail(id);
        return Result.success(detail);
    }

    @Operation(summary = "创建用户")
    @PostMapping
    public Result<String> createUser(@RequestBody @Valid UserCreateRequest request) {
        userService.createUser(request);
        return Result.success("创建成功", null);
    }

    @Operation(summary = "更新用户")
    @PutMapping("/{id}")
    public Result<String> updateUser(
            @PathVariable Long id,
            @RequestBody @Valid UserUpdateRequest request) {
        userService.updateUser(id, request);
        return Result.success("更新成功", null);
    }

    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    public Result<String> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("删除成功", null);
    }

    @Operation(summary = "重置密码")
    @PostMapping("/{id}/reset-password")
    public Result<String> resetPassword(@PathVariable Long id) {
        userService.resetPassword(id);
        return Result.success("密码已重置为 123456", null);
    }

    @Operation(summary = "更新用户状态")
    @PutMapping("/{id}/status")
    public Result<String> updateStatus(
            @PathVariable Long id,
            @RequestParam Integer status) {
        userService.updateStatus(id, status);
        return Result.success("状态更新成功", null);
    }
}
