package com.aicode.service;

import com.aicode.dto.CodeGenerateDTO;
import com.aicode.dto.CodeReviewDTO;

/**
 * AI 大模型服务接口
 */
public interface AiService {

    /**
     * AI 代码生成
     */
    String generateCode(CodeGenerateDTO dto);

    /**
     * AI 代码评审
     */
    String reviewCode(CodeReviewDTO dto);

    /**
     * 自动生成接口文档
     */
    String generateDoc(String controllerCode);

    /**
     * 项目结构分析
     */
    String analyzeStructure(String projectCode);

    /**
     * 通用对话（支持自定义 System Prompt）
     */
    String chat(String systemPrompt, String userMessage);
}
