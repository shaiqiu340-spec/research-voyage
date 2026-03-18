package com.research.controller.teacher;

import com.research.common.PageResult;
import com.research.common.Result;
import com.research.dto.request.StudentCreateRequest;
import com.research.dto.response.StudentVO;
import com.research.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "教师端 - 学生管理")
@RestController
@RequestMapping("/api/teacher/students")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    @Operation(summary = "获取学生列表")
    @GetMapping
    public Result<PageResult<StudentVO>> getStudentList(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer grade,
            @RequestParam(required = false) String major) {
        PageResult<StudentVO> result = studentService.getStudentList(current, size, keyword, grade, major);
        return Result.success(result);
    }

    @Operation(summary = "获取学生详情")
    @GetMapping("/{id}")
    public Result<StudentVO> getStudentDetail(@PathVariable Long id) {
        StudentVO detail = studentService.getStudentDetail(id);
        return Result.success(detail);
    }

    @Operation(summary = "创建学生")
    @PostMapping
    public Result<String> createStudent(
            @RequestBody @Valid StudentCreateRequest request) {
        studentService.createStudent(request);
        return Result.success("创建成功", null);
    }

    @Operation(summary = "更新学生")
    @PutMapping("/{id}")
    public Result<String> updateStudent(
            @PathVariable Long id,
            @RequestBody @Valid StudentCreateRequest request) {
        studentService.updateStudent(id, request);
        return Result.success("更新成功", null);
    }

    @Operation(summary = "删除学生")
    @DeleteMapping("/{id}")
    public Result<String> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return Result.success("删除成功", null);
    }
}
