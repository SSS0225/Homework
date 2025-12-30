package com.campusclub.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campusclub.entity.Activity;

public interface ActivityService extends IService<Activity> {
    void removeById(Long id);
    // 可以添加自定义方法
}