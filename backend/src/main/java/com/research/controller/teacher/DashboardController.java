package com.research.controller.teacher;

import com.research.common.Result;
import com.research.dto.response.DashboardStatVO;
import com.research.security.UserDetailsImpl;
import com.research.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "教师端 - 仪表盘")
@RestController("teacherDashboardController")
@RequestMapping("/api/teacher/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final ProjectService projectService;

    @Operation(summary = "获取仪表盘统计数据")
    @GetMapping("/stat")
    public Result<DashboardStatVO> getDashboardStat(@AuthenticationPrincipal UserDetailsImpl userDetails) {
        DashboardStatVO stat = projectService.getTeacherDashboardStat(userDetails.getId());
        return Result.success(stat);
    }
}
