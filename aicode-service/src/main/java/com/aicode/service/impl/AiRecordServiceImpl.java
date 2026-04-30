package com.aicode.service.impl;

import com.aicode.entity.AiRecord;
import com.aicode.mapper.AiRecordMapper;
import com.aicode.service.AiRecordService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * AI 记录服务实现
 */
@Service
public class AiRecordServiceImpl extends ServiceImpl<AiRecordMapper, AiRecord> implements AiRecordService {

    @Override
    public List<AiRecord> listByUserId(Long userId) {
        LambdaQueryWrapper<AiRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AiRecord::getUserId, userId)
               .orderByDesc(AiRecord::getCreateTime);
        return this.list(wrapper);
    }
}
