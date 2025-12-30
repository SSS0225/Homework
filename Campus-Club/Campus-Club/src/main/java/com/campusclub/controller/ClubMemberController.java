package com.campusclub.controller;

import com.baomidou.mybatisplus.plugins.Page;
import com.campusclub.common.Result;
import com.campusclub.entity.Club;
import com.campusclub.entity.ClubMember;
import com.campusclub.entity.User;
import com.campusclub.service.ClubMemberService;
import com.campusclub.service.ClubService;
import com.campusclub.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/club-member")
public class ClubMemberController {

    @Autowired
    private ClubMemberService clubMemberService;
    
    @Autowired
    private ClubService clubService;
    
    @Autowired
    private UserService userService;

    // 获取所有成员
    @GetMapping
    public Result<Page<ClubMember>> getAllMembers(@RequestParam(defaultValue = "1") Integer page, 
                                                 @RequestParam(defaultValue = "10") Integer pageSize,
                                                 @RequestParam(required = false) Long clubId,
                                                 @RequestParam(required = false) String role,
                                                 @RequestParam(required = false) String status) {
        Page<ClubMember> memberPage = new Page<>(page, pageSize);
        // 构建查询条件
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<ClubMember> wrapper = new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        if (clubId != null) {
            wrapper.eq("club_id", clubId);
        }
        if (role != null && !role.isEmpty()) {
            wrapper.eq("role", role);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq("status", status);
        }
        Page<ClubMember> result = clubMemberService.page(memberPage, wrapper);
        
        // 填充关联信息
        if (result.getRecords() != null && !result.getRecords().isEmpty()) {
            // 获取所有相关的社团和用户ID
            List<Long> clubIds = result.getRecords().stream().map(ClubMember::getClubId).distinct().collect(Collectors.toList());
            List<Long> userIds = result.getRecords().stream().map(ClubMember::getUserId).distinct().collect(Collectors.toList());
            
            // 批量查询社团和用户
            Map<Long, Club> clubMap = clubService.listByIds(clubIds).stream().collect(Collectors.toMap(Club::getId, c -> c));
            Map<Long, User> userMap = userService.listByIds(userIds).stream().collect(Collectors.toMap(User::getId, u -> u));
            
            // 填充关联信息
            for (ClubMember member : result.getRecords()) {
                Club club = clubMap.get(member.getClubId());
                User user = userMap.get(member.getUserId());
                if (club != null) {
                    member.setClubName(club.getName());
                }
                if (user != null) {
                    member.setUserName(user.getName());
                    member.setUserStudentId(user.getStudentId());
                    member.setUserEmail(user.getEmail());
                    member.setUserPhone(user.getPhone());
                }
            }
        }
        
        return Result.success(result);
    }

    // 根据ID获取成员
    @GetMapping("/{id}")
    public Result<ClubMember> getMemberById(@PathVariable Long id) {
        ClubMember member = clubMemberService.getById(id);
        if (member != null) {
            // 填充关联信息
            Club club = clubService.getById(member.getClubId());
            User user = userService.getById(member.getUserId());
            if (club != null) {
                member.setClubName(club.getName());
            }
            if (user != null) {
                member.setUserName(user.getName());
                member.setUserStudentId(user.getStudentId());
                member.setUserEmail(user.getEmail());
                member.setUserPhone(user.getPhone());
            }
            return Result.success(member);
        } else {
            return Result.error("成员不存在");
        }
    }

    // 添加成员
    @PostMapping
    public Result<ClubMember> addMember(@RequestBody ClubMember clubMember) {
        clubMemberService.save(clubMember);
        return Result.success("添加成功", clubMember);
    }

    // 更新成员信息
    @PutMapping("/{id}")
    public Result<ClubMember> updateMember(@PathVariable Long id, @RequestBody ClubMember clubMember) {
        clubMember.setId(id);
        clubMemberService.updateById(clubMember);
        return Result.success("更新成功", clubMember);
    }

    // 删除成员
    @DeleteMapping("/{id}")
    public Result<String> deleteMember(@PathVariable Long id) {
        clubMemberService.removeById(id);
        return Result.success("删除成功");
    }
}