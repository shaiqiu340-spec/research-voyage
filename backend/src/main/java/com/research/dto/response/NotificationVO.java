package com.research.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NotificationVO {

    private Long id;

    private String title;

    private String content;

    private String type;

    private Integer isRead;

    private LocalDateTime createTime;
}
