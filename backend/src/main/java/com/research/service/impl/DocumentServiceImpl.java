package com.research.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.research.common.BusinessException;
import com.research.common.PageResult;
import com.research.dto.response.DocumentVO;
import com.research.entity.Document;
import com.research.mapper.DocumentMapper;
import com.research.service.DocumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.extractor.XWPFWordExtractor;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DecimalFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DocumentServiceImpl implements DocumentService {

    private final DocumentMapper documentMapper;

    @Value("${upload.path:./uploads/documents}")
    private String uploadPath;

    @Override
    public PageResult<DocumentVO> getDocumentList(Integer current, Integer size, String keyword, String category) {
        Page<Document> page = new Page<>(current, size);
        
        LambdaQueryWrapper<Document> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                .like(Document::getTitle, keyword)
                .or()
                .like(Document::getFileName, keyword)
                .or()
                .like(Document::getContent, keyword)
            );
        }
        
        if (StringUtils.hasText(category)) {
            wrapper.eq(Document::getCategory, category);
        }
        
        wrapper.orderByDesc(Document::getCreateTime);
        
        Page<Document> result = documentMapper.selectPage(page, wrapper);
        
        List<DocumentVO> voList = result.getRecords().stream()
            .map(this::convertToDocumentVO)
            .collect(Collectors.toList());
        
        return new PageResult<>(voList, result.getTotal(), result.getSize(), result.getCurrent());
    }

    @Override
    public DocumentVO getDocumentDetail(Long id) {
        Document document = documentMapper.selectById(id);
        if (document == null) {
            throw new BusinessException("文档不存在");
        }
        return convertToDocumentVO(document);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void uploadDocument(MultipartFile file, String title, String category, Long uploadUserId, String uploadUserName) {
        if (file.isEmpty()) {
            throw new BusinessException("上传文件不能为空");
        }
        
        if (!StringUtils.hasText(title)) {
            throw new BusinessException("文档标题不能为空");
        }
        
        // 使用绝对路径，确保目录存在
        String baseDir = System.getProperty("user.dir");
        String fullUploadPath = baseDir + File.separator + "uploads" + File.separator + "documents";
        File uploadDir = new File(fullUploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }
        
        // 生成文件名
        String originalFileName = file.getOriginalFilename();
        String fileExtension = originalFileName != null && originalFileName.contains(".") 
            ? originalFileName.substring(originalFileName.lastIndexOf(".")) : "";
        String newFileName = UUID.randomUUID().toString().replace("-", "") + fileExtension;
        String filePath = Paths.get(fullUploadPath, newFileName).toString();
        
        try {
            // 保存文件
            file.transferTo(new File(filePath));
            
            // 创建文档记录
            Document document = new Document();
            document.setTitle(title);
            document.setFileName(originalFileName);
            document.setFilePath(filePath);
            document.setFileSize(file.getSize());
            document.setFileType(file.getContentType());
            document.setCategory(category);
            document.setUploadUserId(uploadUserId);
            document.setUploadUserName(uploadUserName);
            document.setContent(extractContent(filePath, originalFileName, file.getContentType()));
            
            documentMapper.insert(document);
            
            log.info("文档上传成功：{}, 路径：{}", title, filePath);
        } catch (IOException e) {
            log.error("文档上传失败：{}", title, e);
            throw new BusinessException("文档上传失败：" + e.getMessage());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteDocument(Long id) {
        Document document = documentMapper.selectById(id);
        if (document == null) {
            throw new BusinessException("文档不存在");
        }
        
        // 删除文件
        try {
            Files.deleteIfExists(Paths.get(document.getFilePath()));
        } catch (IOException e) {
            log.error("删除文件失败：{}", document.getFilePath(), e);
        }
        
        // 删除数据库记录
        documentMapper.deleteById(id);
    }

    private DocumentVO convertToDocumentVO(Document document) {
        DocumentVO vo = new DocumentVO();
        vo.setId(document.getId());
        vo.setTitle(document.getTitle());
        vo.setFileName(document.getFileName());
        vo.setFileType(document.getFileType());
        vo.setCategory(document.getCategory());
        vo.setFileSizeText(formatFileSize(document.getFileSize()));
        vo.setUploadUserId(document.getUploadUserId());
        vo.setUploadUserName(document.getUploadUserName());
        vo.setCreateTime(document.getCreateTime() != null 
            ? document.getCreateTime().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) : null);
        vo.setContent(document.getContent());
        
        return vo;
    }

    private String extractContent(String filePath, String originalFileName, String fileType) {
        String ext = "";
        if (StringUtils.hasText(originalFileName) && originalFileName.contains(".")) {
            ext = originalFileName.substring(originalFileName.lastIndexOf(".") + 1).toLowerCase(Locale.ROOT);
        }
        try {
            return switch (ext) {
                case "txt", "md", "csv", "log", "json", "xml" ->
                    trimContent(Files.readString(Paths.get(filePath), StandardCharsets.UTF_8));
                case "docx" -> trimContent(extractDocxContent(filePath));
                case "pdf" -> trimContent(extractPdfContent(filePath));
                default -> {
                    if (StringUtils.hasText(fileType) && fileType.startsWith("text/")) {
                        yield trimContent(Files.readString(Paths.get(filePath), StandardCharsets.UTF_8));
                    }
                    yield null;
                }
            };
        } catch (Exception e) {
            log.warn("文档正文提取失败：{}", originalFileName, e);
            return null;
        }
    }

    private String extractDocxContent(String filePath) throws IOException {
        try (InputStream inputStream = Files.newInputStream(Paths.get(filePath));
             XWPFDocument document = new XWPFDocument(inputStream);
             XWPFWordExtractor extractor = new XWPFWordExtractor(document)) {
            return extractor.getText();
        }
    }

    private String extractPdfContent(String filePath) throws IOException {
        try (PDDocument document = PDDocument.load(new File(filePath))) {
            PDFTextStripper textStripper = new PDFTextStripper();
            return textStripper.getText(document);
        }
    }

    private String trimContent(String content) {
        if (!StringUtils.hasText(content)) {
            return null;
        }
        String normalized = content.trim();
        if (normalized.length() > 60000) {
            return normalized.substring(0, 60000);
        }
        return normalized;
    }

    private String formatFileSize(Long size) {
        if (size == null || size == 0) {
            return "0 B";
        }
        String[] units = new String[]{"B", "KB", "MB", "GB", "TB"};
        int digitGroups = (int) (Math.log10(size) / Math.log10(1024));
        return new DecimalFormat("#,##0.#").format(size / Math.pow(1024, digitGroups)) + " " + units[digitGroups];
    }
}
