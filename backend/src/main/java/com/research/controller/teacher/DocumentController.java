package com.research.controller.teacher;

import com.research.common.PageResult;
import com.research.common.Result;
import com.research.dto.response.DocumentVO;
import com.research.entity.Document;
import com.research.mapper.DocumentMapper;
import com.research.security.UserDetailsImpl;
import com.research.service.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Files;
import java.nio.file.Paths;

@Tag(name = "教师端 - 文档资料")
@RestController
@RequestMapping("/api/teacher/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;
    private final DocumentMapper documentMapper;

    @Operation(summary = "获取文档列表")
    @GetMapping
    public Result<PageResult<DocumentVO>> getDocumentList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category) {
        PageResult<DocumentVO> result = documentService.getDocumentList(current, size, keyword, category);
        return Result.success(result);
    }

    @Operation(summary = "获取文档详情")
    @GetMapping("/{id}")
    public Result<DocumentVO> getDocumentDetail(@PathVariable Long id) {
        DocumentVO detail = documentService.getDocumentDetail(id);
        return Result.success(detail);
    }

    @Operation(summary = "下载文档")
    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long id) {
        Document document = documentMapper.selectById(id);
        if (document == null) {
            return ResponseEntity.notFound().build();
        }
        
        try {
            java.io.File file = new java.io.File(document.getFilePath());
            if (!file.exists()) {
                return ResponseEntity.notFound().build();
            }
            
            Resource resource = new FileSystemResource(file);
            String contentType = document.getFileType() != null ? document.getFileType() : "application/octet-stream";
            
            return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, 
                    "attachment; filename=\"" + java.net.URLEncoder.encode(document.getFileName(), "UTF-8") + "\"")
                .header(HttpHeaders.CONTENT_LENGTH, String.valueOf(file.length()))
                .body(resource);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }

    @Operation(summary = "上传文档")
    @PostMapping
    public Result<String> uploadDocument(
            @RequestParam("file") MultipartFile file,
            @RequestParam("title") String title,
            @RequestParam(value = "category", required = false) String category,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        documentService.uploadDocument(file, title, category, userDetails.getId(), userDetails.getUsername());
        return Result.success("上传成功", null);
    }

    @Operation(summary = "删除文档")
    @DeleteMapping("/{id}")
    public Result<String> deleteDocument(@PathVariable Long id) {
        documentService.deleteDocument(id);
        return Result.success("删除成功", null);
    }
}
