package com.campusclub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campusclub.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
