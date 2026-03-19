package com.research.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.research.common.PageResult;
import com.research.dto.request.ResearchProcessCreateRequest;
import com.research.dto.request.ResearchProcessQueryRequest;
import com.research.dto.request.ResearchProcessUpdateRequest;
import com.research.dto.response.ResearchProcessVO;
import com.research.entity.ResearchProcess;

public interface ResearchProcessService extends IService<ResearchProcess> {

    /**
     * Create a new research process record
     */
    void createProcess(ResearchProcessCreateRequest request);

    /**
     * Update an existing research process record
     */
    void updateProcess(ResearchProcessUpdateRequest request);

    /**
     * Delete a research process record
     */
    void deleteProcess(Long id);

    /**
     * Get a research process record by ID
     */
    ResearchProcessVO getProcessById(Long id);

    /**
     * Get a page of research process records
     */
    PageResult<ResearchProcessVO> getProcessPage(ResearchProcessQueryRequest request);
}
