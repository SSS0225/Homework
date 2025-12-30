package com.campusclub.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campusclub.common.Result;
import com.campusclub.entity.Activity;
import com.campusclub.entity.ActivityParticipant;
import com.campusclub.entity.User;
import com.campusclub.mapper.ActivityParticipantMapper;
import com.campusclub.service.ActivityService;
import com.campusclub.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/activity-participant")
public class ActivityParticipantController {

    @Autowired
    private ActivityParticipantMapper activityParticipantMapper;

    @Autowired
    private ActivityService activityService;
    
    @Autowired
    private UserService userService;

    // 获取活动参与者列表
    @GetMapping
    public Result<Page<ActivityParticipant>> getParticipants(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long activityId,
            @RequestParam(required = false) Long userId) {
        Page<ActivityParticipant> participantPage = new Page<>(page, pageSize);
        QueryWrapper<ActivityParticipant> wrapper = new QueryWrapper<>();
        if (activityId != null) {
            wrapper.eq("activity_id", activityId);
        }
        if (userId != null) {
            wrapper.eq("user_id", userId);
        }
        wrapper.orderByDesc("join_time");
        Page<ActivityParticipant> result = activityParticipantMapper.selectPage(participantPage, wrapper);
        
        // 填充用户信息
        if (result.getRecords() != null && !result.getRecords().isEmpty()) {
            List<Long> userIds = result.getRecords().stream()
                    .map(ActivityParticipant::getUserId)
                    .distinct()
                    .collect(Collectors.toList());
            Map<Long, User> userMap = userService.listByIds(userIds).stream()
                    .collect(Collectors.toMap(User::getId, u -> u));
            
            for (ActivityParticipant participant : result.getRecords()) {
                User user = userMap.get(participant.getUserId());
                if (user != null) {
                    participant.setUserName(user.getName());
                    participant.setUserStudentId(user.getStudentId());
                    participant.setUserEmail(user.getEmail());
                    participant.setUserPhone(user.getPhone());
                }
            }
        }
        
        return Result.success(result);
    }

    // 添加参与者
    @PostMapping("/{activityId}")
    public Result<ActivityParticipant> addParticipant(
            @PathVariable Long activityId,
            @RequestBody ActivityParticipant participant) {
        // 检查活动是否存在
        Activity activity = activityService.getById(activityId);
        if (activity == null) {
            return Result.error("活动不存在");
        }
        // 检查用户是否存在
        if (participant.getUserId() == null) {
            return Result.error("请选择用户");
        }
        User user = userService.getById(participant.getUserId());
        if (user == null) {
            return Result.error("用户不存在");
        }
        // 检查是否已经参与
        QueryWrapper<ActivityParticipant> wrapper = new QueryWrapper<>();
        wrapper.eq("activity_id", activityId).eq("user_id", participant.getUserId());
        if (activityParticipantMapper.selectCount(wrapper) > 0) {
            return Result.error("该用户已经参与此活动");
        }
        // 检查人数限制
        if (activity.getMaxParticipants() != null && 
            activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
            return Result.error("活动参与人数已满");
        }
        
        participant.setActivityId(activityId);
        participant.setJoinTime(new Date());
        participant.setStatus("JOINED");
        activityParticipantMapper.insert(participant);
        
        // 更新活动当前参与人数
        activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
        activityService.updateById(activity);
        
        // 填充用户信息返回
        participant.setUserName(user.getName());
        participant.setUserStudentId(user.getStudentId());
        participant.setUserEmail(user.getEmail());
        participant.setUserPhone(user.getPhone());
        
        return Result.success("添加成功", participant);
    }

    // 移除参与者
    @DeleteMapping("/{activityId}/{participantId}")
    public Result<String> removeParticipant(
            @PathVariable Long activityId,
            @PathVariable Long participantId) {
        ActivityParticipant participant = activityParticipantMapper.selectById(participantId);
        if (participant == null || !participant.getActivityId().equals(activityId)) {
            return Result.error("参与者不存在");
        }
        
        activityParticipantMapper.deleteById(participantId);
        
        // 更新活动当前参与人数
        Activity activity = activityService.getById(activityId);
        if (activity != null && activity.getCurrentParticipants() > 0) {
            activity.setCurrentParticipants(activity.getCurrentParticipants() - 1);
            activityService.updateById(activity);
        }
        
        return Result.success("移除成功");
    }
}
