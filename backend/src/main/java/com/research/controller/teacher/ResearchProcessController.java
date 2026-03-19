package com.research.controller.teacher;

import com.research.common.PageResult;
import com.research.common.Result;
import com.research.dto.request.ResearchProcessCreateRequest;
import com.research.dto.request.ResearchProcessQueryRequest;
import com.research.dto.request.ResearchProcessUpdateRequest;
import com.research.dto.response.ResearchProcessVO;
import com.research.service.ResearchProcessService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "教师端 - 科研过程管理")
@RestController("teacherResearchProcessController")
@RequestMapping("/api/teacher/research-process")
@RequiredArgsConstructor
public class ResearchProcessController {

    private final ResearchProcessService researchProcessService;

    @Operation(summary = "创建科研过程记录")
    @PostMapping
    public Result<String> createProcess(@RequestBody ResearchProcessCreateRequest request) {
        researchProcessService.createProcess(request);
        return Result.success("创建成功");
    }

    @Operation(summary = "更新科研过程记录")
    @PutMapping
    public Result<String> updateProcess(@RequestBody ResearchProcessUpdateRequest request) {
        researchProcessService.updateProcess(request);
        return Result.success("更新成功");
    }

    @Operation(summary = "删除科研过程记录")
    @DeleteMapping("/{id}")
    public Result<String> deleteProcess(@PathVariable Long id) {
        researchProcessService.deleteProcess(id);
        return Result.success("删除成功");
    }

    @Operation(summary = "获取科研过程记录详情")
    @GetMapping("/{id}")
    public Result<ResearchProcessVO> getProcessById(@PathVariable Long id) {
        return Result.success(researchProcessService.getProcessById(id));
    }

    @Operation(summary = "分页获取科研过程记录")
    @GetMapping("/page")
    public Result<PageResult<ResearchProcessVO>> getProcessPage(@ModelAttribute ResearchProcessQueryRequest request) {
        try {
            return Result.success(researchProcessService.getProcessPage(request));
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(500, "获取列表失败: " + e.getClass().getSimpleName() + " - " + e.getMessage());
        }
    }
}
