package com.aicode.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 代码评审请求 DTO
 */
@Data
public class CodeReviewDTO {

    /** 待评审的代码 */
    @NotBlank(message = "代码内容不能为空")
    private String code;

    /** 编程语言（可选，帮助 AI 更准确分析） */
    private String language;

    /** 关联项目 ID（可选） */
    private Long projectId;
}
