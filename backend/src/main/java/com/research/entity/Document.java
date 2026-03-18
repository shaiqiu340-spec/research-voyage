package com.research.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("t_document")
public class Document extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String fileName;

    private String filePath;

    private Long fileSize;

    private String fileType;

    private String category;

    private Long uploadUserId;

    private String uploadUserName;

    private String content;
}
