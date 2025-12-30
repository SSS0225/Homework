package com.campusclub.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campusclub.entity.Club;
import com.campusclub.mapper.ClubMapper;
import com.campusclub.service.ClubService;
import org.springframework.stereotype.Service;

@Service
public class ClubServiceImpl extends ServiceImpl<ClubMapper, Club> implements ClubService {
    // 可以添加自定义方法的实现
}