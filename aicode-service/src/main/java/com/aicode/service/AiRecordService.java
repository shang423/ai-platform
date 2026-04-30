package com.aicode.service;

import com.aicode.entity.AiRecord;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * AI 记录服务接口
 */
public interface AiRecordService extends IService<AiRecord> {

    /**
     * 查询用户的 AI 调用历史
     */
    List<AiRecord> listByUserId(Long userId);
}
