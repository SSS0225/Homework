package com.campusclub.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campusclub.entity.ClubMember;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ClubMemberMapper extends BaseMapper<ClubMember> {
}
