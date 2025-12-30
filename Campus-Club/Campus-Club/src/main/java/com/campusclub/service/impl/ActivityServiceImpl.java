package com.campusclub.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campusclub.entity.Activity;
import com.campusclub.mapper.ActivityMapper;
import com.campusclub.service.ActivityService;
import org.springframework.stereotype.Service;

@Service
public class ActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements ActivityService {
    // 可以添加自定义方法的实现
}