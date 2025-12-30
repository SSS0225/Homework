package com.campusclub.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campusclub.common.Result;
import com.campusclub.entity.User;
import com.campusclub.service.UserService;
import com.campusclub.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    // 获取用户列表（用于下拉选择）
    @GetMapping("/list")
    public Result<List<User>> getUserList(@RequestParam(required = false) String name) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        if (name != null && !name.isEmpty()) {
            wrapper.like("name", name).or().like("username", name);
        }
        wrapper.select("id", "username", "name", "email", "phone", "student_id", "role");
        List<User> users = userService.list(wrapper);
        return Result.success(users);
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody User user) {
        try {
            System.out.println("Login attempt with username: " + user.getUsername());
            System.out.println("Login attempt with password: " + user.getPassword());
            
            User existingUser = userService.findByUsername(user.getUsername());
            if (existingUser == null) {
                System.out.println("User not found: " + user.getUsername());
                return Result.error(401, "用户名或密码错误");
            }
            
            System.out.println("Found user: " + existingUser.getUsername());
            System.out.println("Stored password hash: " + existingUser.getPassword());
            
            boolean passwordMatch = userService.login(user.getUsername(), user.getPassword());
            System.out.println("Password match: " + passwordMatch);
            
            if (passwordMatch) {
                // 生成Token
                String token = jwtUtil.generateToken(user.getUsername());
                // 获取用户信息
                User loginUser = userService.findByUsername(user.getUsername());
                loginUser.setPassword(null); // 不返回密码
                Map<String, Object> data = new HashMap<>();
                data.put("token", token);
                data.put("user", loginUser);
                return Result.success(data);
            } else {
                return Result.error(401, "用户名或密码错误");
            }
        } catch (Exception e) {
            System.out.println("Error during login: " + e.getMessage());
            e.printStackTrace();
            return Result.error(500, "登录失败：" + e.getMessage());
        }
    }

    @PostMapping("/register")
    public Result<User> register(@RequestBody User user) {
        try {
            System.out.println("Received registration request with user: " + user);
            System.out.println("Username: " + user.getUsername());
            System.out.println("Password: " + user.getPassword());
            System.out.println("Name: " + user.getName());
            System.out.println("Email: " + user.getEmail());
            System.out.println("Phone: " + user.getPhone());
            User newUser = userService.register(user);
            if (newUser != null) {
                newUser.setPassword(null); // 不返回密码
                return Result.success("注册成功", newUser);
            } else {
                return Result.error("用户名已存在");
            }
        } catch (Exception e) {
            System.out.println("Error during registration: " + e.getMessage());
            e.printStackTrace();
            return Result.error("注册失败：" + e.getMessage());
        }
    }

    @GetMapping("/info")
    public Result<User> getUserInfo(@RequestHeader("Authorization") String token) {
        try {
            System.out.println("Received user info request with token: " + token);
            // 解析Token，获取用户名
            String username = jwtUtil.getUsernameFromToken(token.replace("Bearer ", ""));
            System.out.println("Extracted username from token: " + username);
            // 根据用户名获取用户信息
            User user = userService.findByUsername(username);
            if (user != null) {
                user.setPassword(null); // 不返回密码
                return Result.success(user);
            } else {
                return Result.error(404, "用户不存在");
            }
        } catch (Exception e) {
            System.out.println("Error during user info retrieval: " + e.getMessage());
            e.printStackTrace();
            return Result.error(500, "获取用户信息失败：" + e.getMessage());
        }
    }

    // 更新用户信息
    @PostMapping("/update")
    public Result<User> updateUserInfo(@RequestHeader("Authorization") String token, @RequestBody User updateUser) {
        try {
            String username = jwtUtil.getUsernameFromToken(token.replace("Bearer ", ""));
            User user = userService.findByUsername(username);
            if (user == null) {
                return Result.error(404, "用户不存在");
            }
            
            // 更新允许修改的字段
            if (updateUser.getName() != null) {
                user.setName(updateUser.getName());
            }
            if (updateUser.getEmail() != null) {
                user.setEmail(updateUser.getEmail());
            }
            if (updateUser.getPhone() != null) {
                user.setPhone(updateUser.getPhone());
            }
            if (updateUser.getStudentId() != null) {
                user.setStudentId(updateUser.getStudentId());
            }
            if (updateUser.getAvatar() != null) {
                user.setAvatar(updateUser.getAvatar());
            }
            
            userService.updateById(user);
            user.setPassword(null);
            return Result.success("更新成功", user);
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(500, "更新失败：" + e.getMessage());
        }
    }

    // 修改密码
    @PostMapping("/change-password")
    public Result<String> changePassword(@RequestHeader("Authorization") String token, @RequestBody Map<String, String> passwordData) {
        try {
            String username = jwtUtil.getUsernameFromToken(token.replace("Bearer ", ""));
            User user = userService.findByUsername(username);
            if (user == null) {
                return Result.error(404, "用户不存在");
            }
            
            String oldPassword = passwordData.get("oldPassword");
            String newPassword = passwordData.get("newPassword");
            
            if (oldPassword == null || newPassword == null) {
                return Result.error(400, "请提供旧密码和新密码");
            }
            
            // 验证旧密码
            if (!userService.login(username, oldPassword)) {
                return Result.error(400, "旧密码错误");
            }
            
            // 更新密码
            userService.updatePassword(user.getId(), newPassword);
            return Result.success("密码修改成功");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error(500, "修改密码失败：" + e.getMessage());
        }
    }
}