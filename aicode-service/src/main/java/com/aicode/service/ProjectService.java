package com.aicode.service;

import com.aicode.entity.Project;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 项目服务接口
 */
public interface ProjectService extends IService<Project> {

    /**
     * 查询用户的所有项目
     */
    List<Project> listByUserId(Long userId);
}
