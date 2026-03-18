package com.research.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.research.common.BusinessException;
import com.research.common.PageResult;
import com.research.common.constants.ErrorCode;
import com.research.dto.request.StudentCreateRequest;
import com.research.dto.response.StudentVO;
import com.research.entity.Student;
import com.research.mapper.StudentMapper;
import com.research.service.StudentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentMapper studentMapper;

    @Override
    public PageResult<StudentVO> getStudentList(Integer current, Integer size, String keyword, Integer grade, String major) {
        Page<Student> page = new Page<>(current, size);
        
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                .like(Student::getStudentNo, keyword)
                .or()
                .like(Student::getRealName, keyword)
            );
        }
        
        if (grade != null) {
            wrapper.eq(Student::getGrade, grade);
        }
        
        if (StringUtils.hasText(major)) {
            wrapper.eq(Student::getMajor, major);
        }
        
        wrapper.orderByDesc(Student::getCreateTime);
        
        Page<Student> result = studentMapper.selectPage(page, wrapper);
        
        List<StudentVO> voList = result.getRecords().stream()
            .map(this::convertToStudentVO)
            .collect(Collectors.toList());
        
        return new PageResult<>(voList, result.getTotal(), result.getSize(), result.getCurrent());
    }

    @Override
    public StudentVO getStudentDetail(Long id) {
        Student student = studentMapper.selectById(id);
        if (student == null) {
            throw new BusinessException("学生不存在");
        }
        return convertToStudentVO(student);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createStudent(StudentCreateRequest request) {
        // 检查学号是否已存在
        LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Student::getStudentNo, request.getStudentNo());
        Long count = studentMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BusinessException("学号已存在：" + request.getStudentNo());
        }
        
        Student student = new Student();
        student.setStudentNo(request.getStudentNo());
        student.setRealName(request.getRealName());
        student.setGender(request.getGender());
        student.setEmail(request.getEmail());
        student.setPhone(request.getPhone());
        student.setDeptId(request.getDeptId());
        student.setGrade(request.getGrade());
        student.setMajor(request.getMajor());
        
        studentMapper.insert(student);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStudent(Long id, StudentCreateRequest request) {
        Student student = studentMapper.selectById(id);
        if (student == null) {
            throw new BusinessException("学生不存在");
        }
        
        // 如果学号变更，检查是否已存在
        if (!student.getStudentNo().equals(request.getStudentNo())) {
            LambdaQueryWrapper<Student> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Student::getStudentNo, request.getStudentNo());
            Long count = studentMapper.selectCount(wrapper);
            if (count > 0) {
                throw new BusinessException("学号已存在：" + request.getStudentNo());
            }
        }
        
        student.setStudentNo(request.getStudentNo());
        student.setRealName(request.getRealName());
        student.setGender(request.getGender());
        student.setEmail(request.getEmail());
        student.setPhone(request.getPhone());
        student.setDeptId(request.getDeptId());
        student.setGrade(request.getGrade());
        student.setMajor(request.getMajor());
        
        studentMapper.updateById(student);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteStudent(Long id) {
        Student student = studentMapper.selectById(id);
        if (student == null) {
            throw new BusinessException("学生不存在");
        }
        
        studentMapper.deleteById(id);
    }

    private StudentVO convertToStudentVO(Student student) {
        StudentVO vo = new StudentVO();
        vo.setId(student.getId());
        vo.setStudentNo(student.getStudentNo());
        vo.setRealName(student.getRealName());
        vo.setGender(student.getGender());
        vo.setGenderText(getGenderText(student.getGender()));
        vo.setEmail(student.getEmail());
        vo.setPhone(student.getPhone());
        vo.setDeptId(student.getDeptId());
        vo.setGrade(student.getGrade());
        vo.setMajor(student.getMajor());
        
        return vo;
    }

    private String getGenderText(Integer gender) {
        if (gender == null) {
            return "未知";
        }
        return switch (gender) {
            case 1 -> "男";
            case 2 -> "女";
            default -> "未知";
        };
    }
}
