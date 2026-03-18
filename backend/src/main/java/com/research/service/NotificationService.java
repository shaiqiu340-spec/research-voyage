package com.research.service;

import com.research.common.PageResult;
import com.research.dto.response.NotificationVO;

public interface NotificationService {

    PageResult<NotificationVO> listMyNotifications(Integer current, Integer size, Integer isRead, String type);

    void markAsRead(Long id);

    long countUnread();
}
