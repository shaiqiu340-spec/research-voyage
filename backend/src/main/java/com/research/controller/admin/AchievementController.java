package com.research.controller.admin;

import com.research.common.PageResult;
import com.research.common.Result;
import com.research.dto.response.AchievementVO;
import com.research.service.AchievementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理端 - 成果管理")
@RestController("adminAchievementController")
@RequestMapping("/api/admin/achievements")
@RequiredArgsConstructor
public class AchievementController {

    private final AchievementService achievementService;

    @Operation(summary = "获取成果列表")
    @GetMapping
    public Result<PageResult<AchievementVO>> getAchievementList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Long projectId,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Integer status) {
        PageResult<AchievementVO> result = achievementService.getAchievementList(current, size, projectId, type, status);
        return Result.success(result);
    }

    @Operation(summary = "获取成果详情")
    @GetMapping("/{id}")
    public Result<AchievementVO> getAchievementDetail(@PathVariable Long id) {
        AchievementVO detail = achievementService.getAchievementDetail(id);
        return Result.success(detail);
    }

    @Operation(summary = "删除成果记录")
    @DeleteMapping("/{id}")
    public Result<String> deleteAchievement(@PathVariable Long id) {
        achievementService.deleteAchievement(id);
        return Result.success("记录已删除", null);
    }

    @Operation(summary = "切换成果公开状态")
    @PutMapping("/{id}/public")
    public Result<String> adminTogglePublicStatus(@PathVariable Long id) {
        achievementService.adminTogglePublicStatus(id);
        return Result.success("操作成功", null);
    }
}
