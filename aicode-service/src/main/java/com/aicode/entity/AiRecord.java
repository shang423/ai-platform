package com.aicode.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * AI 调用记录实体
 */
@Data
@TableName("ai_record")
public class AiRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String inputText;

    private String outputText;

    /** 类型: GENERATE / REVIEW / DOC / ANALYZE */
    private String type;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
