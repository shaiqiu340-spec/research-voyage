package com.research.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.research.common.PageResult;
import com.research.dto.request.ResearchProcessCreateRequest;
import com.research.dto.request.ResearchProcessQueryRequest;
import com.research.dto.request.ResearchProcessUpdateRequest;
import com.research.dto.response.ResearchProcessVO;
import com.research.entity.Project;
import com.research.entity.ResearchProcess;
import com.research.mapper.ProjectMapper;
import com.research.mapper.ResearchProcessMapper;
import com.research.service.ResearchProcessService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ResearchProcessServiceImpl extends ServiceImpl<ResearchProcessMapper, ResearchProcess> implements ResearchProcessService {

    @Autowired
    private ProjectMapper projectMapper;

    @Override
    public void createProcess(ResearchProcessCreateRequest request) {
        ResearchProcess process = new ResearchProcess();
        BeanUtils.copyProperties(request, process);
        this.save(process);
    }

    @Override
    public void updateProcess(ResearchProcessUpdateRequest request) {
        ResearchProcess process = this.getById(request.getId());
        if (process != null) {
            BeanUtils.copyProperties(request, process);
            this.updateById(process);
        }
    }

    @Override
    public void deleteProcess(Long id) {
        this.removeById(id);
    }

    @Override
    public ResearchProcessVO getProcessById(Long id) {
        ResearchProcess process = this.getById(id);
        if (process == null) {
            return null;
        }
        return convertToVO(process);
    }

    @Override
    public PageResult<ResearchProcessVO> getProcessPage(ResearchProcessQueryRequest request) {
        Page<ResearchProcess> page = new Page<>(request.getPageNum(), request.getPageSize());
        LambdaQueryWrapper<ResearchProcess> wrapper = new LambdaQueryWrapper<>();

        if (request.getProjectId() != null) {
            wrapper.eq(ResearchProcess::getProjectId, request.getProjectId());
        }

        if (StringUtils.hasText(request.getKeyword())) {
            wrapper.and(w -> w.like(ResearchProcess::getTitle, request.getKeyword())
                    .or()
                    .like(ResearchProcess::getContent, request.getKeyword()));
        }

        wrapper.orderByDesc(ResearchProcess::getRecordDate);

        Page<ResearchProcess> resultPage = this.page(page, wrapper);

        List<ResearchProcessVO> voList = resultPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());

        return new PageResult<>(voList, resultPage.getTotal(), resultPage.getSize(), resultPage.getCurrent());
    }

    private ResearchProcessVO convertToVO(ResearchProcess process) {
        ResearchProcessVO vo = new ResearchProcessVO();
        BeanUtils.copyProperties(process, vo);

        // Fetch project name
        if (process.getProjectId() != null) {
            Project project = projectMapper.selectById(process.getProjectId());
            if (project != null) {
                vo.setProjectName(project.getProjectName());
            }
        }

        return vo;
    }
}
