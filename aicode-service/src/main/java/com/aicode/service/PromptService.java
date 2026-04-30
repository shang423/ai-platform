package com.aicode.service;

import com.aicode.entity.Prompt;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * Prompt 模板服务接口
 */
public interface PromptService extends IService<Prompt> {

    /**
     * 按类型查询 Prompt 列表
     */
    List<Prompt> listByType(String type);
}
