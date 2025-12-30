package com.campusclub.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campusclub.entity.User;

public interface UserService extends IService<User> {
    User findByUsername(String username);
    boolean login(String username, String password);
    User register(User user);
    void updatePassword(Long userId, String newPassword);
}