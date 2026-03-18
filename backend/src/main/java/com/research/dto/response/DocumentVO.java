package com.research.dto.response;

import lombok.Data;

@Data
public class DocumentVO {

    private Long id;

    private String title;

    private String fileName;

    private String fileType;

    private String category;

    private String fileSizeText;

    private Long uploadUserId;

    private String uploadUserName;

    private String createTime;

    private String content;
}
