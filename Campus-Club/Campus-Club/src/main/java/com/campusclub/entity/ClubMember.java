package com.campusclub.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;

@Data
@TableName("club_member")
public class ClubMember {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long clubId;
    private Long userId;
    private String role;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date joinTime;
    private String status;
    
    // 非持久化字段，用于显示关联信息
    @TableField(exist = false)
    private String clubName;
    @TableField(exist = false)
    private String userName;
    @TableField(exist = false)
    private String userStudentId;
    @TableField(exist = false)
    private String userEmail;
    @TableField(exist = false)
    private String userPhone;
}