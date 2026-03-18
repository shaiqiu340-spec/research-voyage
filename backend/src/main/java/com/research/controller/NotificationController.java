package com.research.controller;

import com.research.common.PageResult;
import com.research.common.Result;
import com.research.dto.response.NotificationVO;
import com.research.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "通知")
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @Operation(summary = "我的通知列表")
    @GetMapping
    public Result<PageResult<NotificationVO>> list(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) Integer isRead,
            @RequestParam(required = false) String type
    ) {
        PageResult<NotificationVO> page = notificationService.listMyNotifications(current, size, isRead, type);
        return Result.success(page);
    }

    @Operation(summary = "标记已读")
    @PutMapping("/{id}/read")
    public Result<String> markRead(@PathVariable Long id) {
        notificationService.markAsRead(id);
        return Result.success("已标记为已读", null);
    }

    @Operation(summary = "未读数量")
    @GetMapping("/unread-count")
    public Result<Long> unreadCount() {
        long cnt = notificationService.countUnread();
        return Result.success(cnt);
    }
}
