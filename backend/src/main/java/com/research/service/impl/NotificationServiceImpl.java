package com.research.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.research.common.BusinessException;
import com.research.common.PageResult;
import com.research.common.constants.ErrorCode;
import com.research.dto.response.NotificationVO;
import com.research.entity.Notification;
import com.research.mapper.NotificationMapper;
import com.research.security.UserDetailsImpl;
import com.research.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;

    @Override
    public PageResult<NotificationVO> listMyNotifications(Integer current, Integer size, Integer isRead, String type) {
        Long userId = currentUserId();

        Page<Notification> page = new Page<>(current, size);
        LambdaQueryWrapper<Notification> qw = new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId);

        if (isRead != null) {
            qw.eq(Notification::getIsRead, isRead);
        }
        if (type != null && !type.isEmpty()) {
            qw.eq(Notification::getType, type);
        }
        qw.orderByDesc(Notification::getCreateTime);

        Page<Notification> result = notificationMapper.selectPage(page, qw);
        List<NotificationVO> list = result.getRecords().stream()
                .map(this::toVO)
                .collect(Collectors.toList());

        return new PageResult<>(list, result.getTotal(), result.getSize(), result.getCurrent());
    }

    @Override
    public void markAsRead(Long id) {
        Long userId = currentUserId();
        Notification n = notificationMapper.selectById(id);
        if (n == null || !userId.equals(n.getUserId())) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        n.setIsRead(1);
        notificationMapper.updateById(n);
    }

    @Override
    public long countUnread() {
        Long userId = currentUserId();
        return notificationMapper.selectCount(new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .eq(Notification::getIsRead, 0));
    }

    private Long currentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        UserDetailsImpl principal = (UserDetailsImpl) authentication.getPrincipal();
        return principal.getId();
    }

    private NotificationVO toVO(Notification n) {
        NotificationVO vo = new NotificationVO();
        vo.setId(n.getId());
        vo.setTitle(n.getTitle());
        vo.setContent(n.getContent());
        vo.setType(n.getType());
        vo.setIsRead(n.getIsRead());
        vo.setCreateTime(n.getCreateTime());
        return vo;
    }
}
