package com.aicode.service;

import com.aicode.common.Result;
import com.aicode.dto.UserLoginDTO;
import com.aicode.dto.UserRegisterDTO;
import com.aicode.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    /**
     * 用户注册
     */
    Result<String> register(UserRegisterDTO dto);

    /**
     * 用户登录，返回 JWT Token
     */
    Result<String> login(UserLoginDTO dto);
}
