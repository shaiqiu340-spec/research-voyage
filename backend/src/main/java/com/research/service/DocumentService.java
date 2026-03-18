package com.research.service;

import com.research.common.PageResult;
import com.research.dto.response.DocumentVO;
import org.springframework.web.multipart.MultipartFile;

public interface DocumentService {

    PageResult<DocumentVO> getDocumentList(Integer current, Integer size, String keyword, String category);

    DocumentVO getDocumentDetail(Long id);

    void uploadDocument(MultipartFile file, String title, String category, Long uploadUserId, String uploadUserName);

    void deleteDocument(Long id);
}
