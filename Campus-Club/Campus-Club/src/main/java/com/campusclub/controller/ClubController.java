package com.campusclub.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campusclub.common.Result;
import com.campusclub.entity.Club;
import com.campusclub.entity.ClubMember;
import com.campusclub.service.ClubMemberService;
import com.campusclub.service.ClubService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/club")
public class ClubController {

    @Autowired
    private ClubService clubService;
    
    @Autowired
    private ClubMemberService clubMemberService;

    // 获取所有社团
    @GetMapping
    public Result<Page<Club>> getAllClubs(@RequestParam(defaultValue = "1") Integer page, 
                                          @RequestParam(defaultValue = "10") Integer pageSize,
                                          @RequestParam(required = false) String name,
                                          @RequestParam(required = false) Integer status) {
        Page<Club> clubPage = new Page<>(page, pageSize);
        // 构建查询条件
        QueryWrapper<Club> wrapper = new QueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            wrapper.like("name", name);
        }
        if (status != null) {
            wrapper.eq("status", status);
        }
        Page<Club> result = clubService.page(clubPage, wrapper);
        
        // 计算每个社团的成员数
        if (result.getRecords() != null && !result.getRecords().isEmpty()) {
            List<Long> clubIds = result.getRecords().stream().map(Club::getId).collect(Collectors.toList());
            // 统计每个社团的成员数（包括状态为ACTIVE或状态为空的成员）
            for (Club club : result.getRecords()) {
                long count = clubMemberService.count(new QueryWrapper<ClubMember>()
                        .eq("club_id", club.getId())
                        .and(w -> w
                                .eq("status", "ACTIVE")
                                .or()
                                .isNull("status")
                                .or()
                                .eq("status", "")));
                club.setMemberCount((int) count);
            }
        }
        
        return Result.success(result);
    }

    // 根据ID获取社团
    @GetMapping("/{id}")
    public Result<Club> getClubById(@PathVariable Long id) {
        Club club = clubService.getById(id);
        if (club != null) {
            // 计算成员数（包括状态为ACTIVE或状态为空的成员）
            long count = clubMemberService.count(new QueryWrapper<ClubMember>()
                    .eq("club_id", id)
                    .and(wrapper -> wrapper
                            .eq("status", "ACTIVE")
                            .or()
                            .isNull("status")
                            .or()
                            .eq("status", "")));
            club.setMemberCount((int) count);
            return Result.success(club);
        } else {
            return Result.error("社团不存在");
        }
    }

    // 创建社团
    @PostMapping
    public Result<Club> createClub(@RequestBody Club club) {
        club.setMemberCount(0);
        clubService.save(club);
        return Result.success("创建成功", club);
    }

    // 更新社团
    @PutMapping("/{id}")
    public Result<Club> updateClub(@PathVariable Long id, @RequestBody Club club) {
        club.setId(id);
        // 不更新成员数，由系统自动计算
        Club existingClub = clubService.getById(id);
        if (existingClub != null) {
            club.setMemberCount(existingClub.getMemberCount());
        }
        clubService.updateById(club);
        return Result.success("更新成功", club);
    }

    // 删除社团
    @DeleteMapping("/{id}")
    public Result<String> deleteClub(@PathVariable Long id) {
        clubService.removeById(id);
        return Result.success("删除成功");
    }
}