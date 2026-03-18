package com.research.controller.teacher;

import com.research.common.PageResult;
import com.research.common.Result;
import com.research.dto.request.AchievementSubmitRequest;
import com.research.dto.response.AchievementVO;
import com.research.security.UserDetailsImpl;
import com.research.service.AchievementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "教师端 - 成果管理")
@RestController("teacherAchievementController")
@RequestMapping("/api/teacher/achievements")
@RequiredArgsConstructor
public class AchievementController {

    private final AchievementService achievementService;

    @Operation(summary = "获取我的成果列表")
    @GetMapping
    public Result<PageResult<AchievementVO>> getMyAchievements(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer status,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        PageResult<AchievementVO> result = achievementService.getMyAchievements(userDetails.getId(), current, size, type, status);
        return Result.success(result);
    }

    @Operation(summary = "获取成果详情")
    @GetMapping("/{id}")
    public Result<AchievementVO> getAchievementDetail(@PathVariable Long id) {
        AchievementVO detail = achievementService.getAchievementDetail(id);
        return Result.success(detail);
    }

    @Operation(summary = "提交成果审核")
    @PostMapping
    public Result<String> submitAchievement(
            @RequestBody @Valid AchievementSubmitRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        achievementService.submitAchievement(userDetails.getId(), request);
        return Result.success("提交成功", null);
    }
}
