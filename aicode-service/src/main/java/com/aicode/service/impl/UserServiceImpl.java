package com.aicode.service.impl;

import com.aicode.common.Result;
import com.aicode.dto.UserLoginDTO;
import com.aicode.dto.UserRegisterDTO;
import com.aicode.entity.User;
import com.aicode.mapper.UserMapper;
import com.aicode.service.UserService;
import com.aicode.utils.JwtUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

/**
 * 用户服务实现
 */
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    private JwtUtils jwtUtils;

    @Override
    public Result<String> register(UserRegisterDTO dto) {
        // 检查用户名是否已存在
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        if (this.count(wrapper) > 0) {
            return Result.error(400, "用户名已存在");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        // MD5 加密存储密码
        user.setPassword(DigestUtils.md5DigestAsHex(dto.getPassword().getBytes()));
        user.setEmail(dto.getEmail());
        user.setRole("USER");

        this.save(user);
        log.info("用户注册成功: {}", dto.getUsername());
        return Result.success("注册成功");
    }

    @Override
    public Result<String> login(UserLoginDTO dto) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getUsername, dto.getUsername());
        User user = this.getOne(wrapper);

        if (user == null) {
            return Result.error(400, "用户名不存在");
        }

        String encPassword = DigestUtils.md5DigestAsHex(dto.getPassword().getBytes());
        if (!encPassword.equals(user.getPassword())) {
            return Result.error(400, "密码错误");
        }

        String token = jwtUtils.generateToken(user.getId(), user.getUsername());
        log.info("用户登录成功: {}", dto.getUsername());
        return Result.success("登录成功", token);
    }
}
