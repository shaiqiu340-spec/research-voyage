
package com.research.config;

import com.research.entity.Department;
import com.research.entity.User;
import com.research.mapper.DepartmentMapper;
import com.research.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final DepartmentMapper departmentMapper;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        initSchema();
        initDepartments();
        initUsers();
    }

    private void initSchema() {
        try {
            // AI 问答会话表
            jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS t_ai_chat_session (
                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                    user_id BIGINT NOT NULL COMMENT '用户ID',
                    title VARCHAR(100) NOT NULL COMMENT '会话标题',
                    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    deleted INT DEFAULT 0,
                    INDEX idx_user_id (user_id)
                ) COMMENT 'AI 问答会话表'
            """);

            // AI 问答消息表
            jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS t_ai_chat_message (
                    id BIGINT PRIMARY KEY AUTO_INCREMENT,
                    session_id BIGINT NOT NULL COMMENT '会话ID',
                    role VARCHAR(20) NOT NULL COMMENT '角色：user/ai',
                    content TEXT NOT NULL COMMENT '消息内容',
                    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                    deleted INT DEFAULT 0,
                    INDEX idx_session_id (session_id)
                ) COMMENT 'AI 问答消息表'
            """);

            log.info("数据库表结构检查完成");
        } catch (Exception e) {
            log.error("数据库表结构初始化失败", e);
        }
    }

    private void initDepartments() {
        if (departmentMapper.selectCount(null) == 0) {
            Department dept1 = new Department();
            dept1.setDeptName("计算机科学学院");
            dept1.setDeptCode("CS");
            dept1.setParentId(0L);
            dept1.setSort(1);
            dept1.setStatus(1);
            departmentMapper.insert(dept1);

            Department dept2 = new Department();
            dept2.setDeptName("软件工程系");
            dept2.setDeptCode("SE");
            dept2.setParentId(1L);
            dept2.setSort(1);
            dept2.setStatus(1);
            departmentMapper.insert(dept2);

            Department dept3 = new Department();
            dept3.setDeptName("人工智能系");
            dept3.setDeptCode("AI");
            dept3.setParentId(1L);
            dept3.setSort(2);
            dept3.setStatus(1);
            departmentMapper.insert(dept3);

            Department dept4 = new Department();
            dept4.setDeptName("数据科学系");
            dept4.setDeptCode("DS");
            dept4.setParentId(1L);
            dept4.setSort(3);
            dept4.setStatus(1);
            departmentMapper.insert(dept4);

            log.info("部门数据初始化完成");
        }
    }

    private void initUsers() {
        String adminPassword = passwordEncoder.encode("admin123");
        String teacherPassword = passwordEncoder.encode("teacher123");

        User admin = userMapper.selectOne(new QueryWrapper<User>().eq("username", "admin"));
        if (admin == null) {
            admin = new User();
            admin.setUsername("admin");
            admin.setPassword(adminPassword);
            admin.setRealName("系统管理员");
            admin.setEmployeeNo("A001");
            admin.setGender(1);
            admin.setEmail("admin@example.com");
            admin.setPhone("13800138000");
            admin.setDeptId(1L);
            admin.setRole("admin");
            admin.setStatus(1);
            userMapper.insert(admin);
        } else {
            admin.setPassword(adminPassword);
            userMapper.updateById(admin);
        }

        String[] teachers = {"teacher1", "teacher2", "teacher3"};
        String[] names = {"张三", "李四", "王五"};
        String[] nos = {"T001", "T002", "T003"};
        Long[] deptIds = {2L, 3L, 4L};
        Integer[] genders = {1, 0, 1};
        String[] emails = {"zhangsan@example.com", "lisi@example.com", "wangwu@example.com"};
        String[] phones = {"13800138001", "13800138002", "13800138003"};

        for (int i = 0; i < teachers.length; i++) {
            User teacher = userMapper.selectOne(new QueryWrapper<User>().eq("username", teachers[i]));
            if (teacher == null) {
                teacher = new User();
                teacher.setUsername(teachers[i]);
                teacher.setPassword(teacherPassword);
                teacher.setRealName(names[i]);
                teacher.setEmployeeNo(nos[i]);
                teacher.setGender(genders[i]);
                teacher.setEmail(emails[i]);
                teacher.setPhone(phones[i]);
                teacher.setDeptId(deptIds[i]);
                teacher.setRole("teacher");
                teacher.setStatus(1);
                userMapper.insert(teacher);
            } else {
                teacher.setPassword(teacherPassword);
                userMapper.updateById(teacher);
            }
        }

        log.info("用户数据初始化完成");
        log.info("管理员账号：admin / admin123");
        log.info("教师账号：teacher1 / teacher123");
    }
}
