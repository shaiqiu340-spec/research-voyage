package com.research.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.research.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
