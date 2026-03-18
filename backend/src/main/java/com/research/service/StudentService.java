package com.research.service;

import com.research.common.PageResult;
import com.research.dto.request.StudentCreateRequest;
import com.research.dto.response.StudentVO;

public interface StudentService {

    PageResult<StudentVO> getStudentList(Integer current, Integer size, String keyword, Integer grade, String major);

    StudentVO getStudentDetail(Long id);

    void createStudent(StudentCreateRequest request);

    void updateStudent(Long id, StudentCreateRequest request);

    void deleteStudent(Long id);
}
