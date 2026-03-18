package com.research.controller.admin;

import com.research.common.Result;
import com.research.dto.response.DashboardStatVO;
import com.research.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "管理端 - 仪表盘")
@RestController("adminDashboardController")
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final ProjectService projectService;

    @Operation(summary = "获取仪表盘统计数据")
    @GetMapping("/stat")
    public Result<DashboardStatVO> getDashboardStat() {
        DashboardStatVO stat = projectService.getAdminDashboardStat();
        return Result.success(stat);
    }
}
