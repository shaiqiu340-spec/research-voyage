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

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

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

    @Operation(summary = "切换成果公开状态")
    @PutMapping("/{id}/public")
    public Result<String> togglePublicStatus(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        achievementService.togglePublicStatus(id, userDetails.getId());
        return Result.success("操作成功", null);
    }

    @Operation(summary = "获取成果公告栏列表")
    @GetMapping("/public")
    public Result<PageResult<AchievementVO>> getPublicAchievements(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type) {
        PageResult<AchievementVO> result = achievementService.getPublicAchievements(current, size, keyword, type);
        return Result.success(result);
    }

    @Operation(summary = "下载成果附件")
    @GetMapping("/{id}/attachment")
    public ResponseEntity<Resource> downloadAttachment(@PathVariable Long id) {
        AchievementVO achievement = achievementService.getAchievementDetail(id);
        if (achievement == null || achievement.getAttachment() == null) {
            return ResponseEntity.notFound().build();
        }

        try {
            String baseDir = System.getProperty("user.dir");
            String filePath = baseDir + File.separator + "uploads" + File.separator + "files" + File.separator + achievement.getAttachment();
            File file = new File(filePath);

            if (!file.exists()) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = new FileSystemResource(file);
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + achievement.getAttachment() + "\"")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
}
