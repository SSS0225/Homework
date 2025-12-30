package com.campusclub.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campusclub.entity.User;
import com.campusclub.mapper.UserMapper;
import com.campusclub.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    public User findByUsername(String username) {
        return baseMapper.selectOne(new QueryWrapper<User>().eq("username", username));
    }

    @Override
    public boolean login(String username, String password) {
        System.out.println("Login attempt with username: " + username);
        System.out.println("Login attempt with password: " + password);
        User user = findByUsername(username);
        if (user == null) {
            System.out.println("User not found: " + username);
            return false;
        }
        System.out.println("Found user: " + user.getUsername());
        System.out.println("Stored password: " + user.getPassword());
        boolean matches = passwordEncoder.matches(password, user.getPassword());
        System.out.println("Password matches: " + matches);
        return matches;
    }

    @Override
    public User register(User user) {
        // 检查用户名是否已存在
        if (findByUsername(user.getUsername()) != null) {
            return null;
        }
        // 加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        // 设置默认角色
        if (user.getRole() == null) {
            user.setRole("MEMBER");
        }
        baseMapper.insert(user);
        return user;
    }

    @Override
    public void updatePassword(Long userId, String newPassword) {
        User user = baseMapper.selectById(userId);
        if (user != null) {
            user.setPassword(passwordEncoder.encode(newPassword));
            baseMapper.updateById(user);
        }
    }
}