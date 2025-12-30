package com.campusclub.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campusclub.common.Result;
import com.campusclub.entity.Activity;
import com.campusclub.entity.Club;
import com.campusclub.entity.ClubMember;
import com.campusclub.service.ActivityService;
import com.campusclub.service.ClubMemberService;
import com.campusclub.service.ClubService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    @Autowired
    private ClubService clubService;
    
    @Autowired
    private ClubMemberService clubMemberService;
    
    @Autowired
    private ActivityService activityService;

    // 获取统计数据
    @GetMapping("/statistics")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> statistics = new HashMap<>();
        
        // 获取社团数量
        long clubCount = clubService.count();
        statistics.put("clubCount", clubCount);
        
        // 获取成员数量
        long memberCount = clubMemberService.count();
        statistics.put("memberCount", memberCount);
        
        // 获取活动数量
        long eventCount = activityService.count();
        statistics.put("eventCount", eventCount);
        
        // 获取活跃活动数量（状态为ONGOING的活动）
        long activeEventCount = activityService.count(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Activity>()
                .eq("status", "ONGOING"));
        statistics.put("activeEventCount", activeEventCount);
        
        return Result.success(statistics);
    }

    // 获取最近动态
    @GetMapping("/recent-activities")
    public Result<Page<Activity>> getRecentActivities(@RequestParam(defaultValue = "1") Integer page, 
                                                   @RequestParam(defaultValue = "10") Integer pageSize) {
        // 按创建时间倒序排列，获取最近的活动
        Page<Activity> activityPage = activityService.page(new Page<>(page, pageSize), 
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Activity>()
                        .orderByDesc("create_time"));
        
        return Result.success(activityPage);
    }
}
