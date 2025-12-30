package com.campusclub.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campusclub.common.Result;
import com.campusclub.entity.Activity;
import com.campusclub.entity.Club;
import com.campusclub.service.ActivityService;
import com.campusclub.service.ClubService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/activity")
public class ActivityController {

    @Autowired
    private ActivityService activityService;
    
    @Autowired
    private ClubService clubService;

    // 获取所有活动
    @GetMapping
    public Result<Page<Activity>> getAllActivities(@RequestParam(defaultValue = "1") Integer page, 
                                                  @RequestParam(defaultValue = "10") Integer pageSize,
                                                  @RequestParam(required = false) String title,
                                                  @RequestParam(required = false) Long clubId,
                                                  @RequestParam(required = false) String status,
                                                  @RequestParam(required = false) String startDate,
                                                  @RequestParam(required = false) String endDate) {
        Page<Activity> activityPage = new Page<>(page, pageSize);
        // 构建查询条件
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Activity> wrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        if (title != null && !title.isEmpty()) {
            wrapper.like("title", title);
        }
        if (clubId != null) {
            wrapper.eq("club_id", clubId);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq("status", status);
        }
        if (startDate != null && !startDate.isEmpty()) {
            wrapper.ge("start_time", startDate);
        }
        if (endDate != null && !endDate.isEmpty()) {
            wrapper.le("end_time", endDate);
        }
        Page<Activity> result = activityService.page(activityPage, wrapper);
        
        // 填充社团名称
        if (result.getRecords() != null && !result.getRecords().isEmpty()) {
            List<Long> clubIds = result.getRecords().stream().map(Activity::getClubId).distinct().collect(Collectors.toList());
            Map<Long, Club> clubMap = clubService.listByIds(clubIds).stream().collect(Collectors.toMap(Club::getId, c -> c));
            for (Activity activity : result.getRecords()) {
                Club club = clubMap.get(activity.getClubId());
                if (club != null) {
                    activity.setClubName(club.getName());
                }
            }
        }
        
        return Result.success(result);
    }

    // 根据ID获取活动
    @GetMapping("/{id}")
    public Result<Activity> getActivityById(@PathVariable Long id) {
        Activity activity = activityService.getById(id);
        if (activity != null) {
            // 填充社团名称
            Club club = clubService.getById(activity.getClubId());
            if (club != null) {
                activity.setClubName(club.getName());
            }
            return Result.success(activity);
        } else {
            return Result.error("活动不存在");
        }
    }

    // 创建活动
    @PostMapping
    public Result<Activity> createActivity(@RequestBody Activity activity) {
        activityService.save(activity);
        return Result.success("创建成功", activity);
    }

    // 更新活动
    @PutMapping("/{id}")
    public Result<Activity> updateActivity(@PathVariable Long id, @RequestBody Activity activity) {
        activity.setId(id);
        activityService.updateById(activity);
        return Result.success("更新成功", activity);
    }

    // 删除活动
    @DeleteMapping("/{id}")
    public Result<String> deleteActivity(@PathVariable Long id) {
        activityService.removeById(id);
        return Result.success("删除成功");
    }
}