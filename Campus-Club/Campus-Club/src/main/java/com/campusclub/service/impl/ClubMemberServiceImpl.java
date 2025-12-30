package com.campusclub.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campusclub.entity.ClubMember;
import com.campusclub.mapper.ClubMemberMapper;
import com.campusclub.service.ClubMemberService;
import org.springframework.stereotype.Service;

@Service
public class ClubMemberServiceImpl extends ServiceImpl<ClubMemberMapper, ClubMember> implements ClubMemberService {
    // 可以添加自定义方法的实现
}