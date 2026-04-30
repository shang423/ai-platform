package com.aicode.service.impl;

import com.aicode.entity.Prompt;
import com.aicode.mapper.PromptMapper;
import com.aicode.service.PromptService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Prompt 模板服务实现
 */
@Service
public class PromptServiceImpl extends ServiceImpl<PromptMapper, Prompt> implements PromptService {

    @Override
    public List<Prompt> listByType(String type) {
        LambdaQueryWrapper<Prompt> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Prompt::getType, type)
               .orderByDesc(Prompt::getCreateTime);
        return this.list(wrapper);
    }
}
