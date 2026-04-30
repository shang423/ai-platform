package com.aicode.controller;

import com.aicode.common.Result;
import com.aicode.dto.CodeGenerateDTO;
import com.aicode.dto.CodeReviewDTO;
import com.aicode.entity.AiRecord;
import com.aicode.service.AiRecordService;
import com.aicode.service.AiService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * AI 功能接口（代码生成 / 代码评审 / 文档生成 / 结构分析）
 */
@RestController
@RequestMapping("/api/ai")
@Slf4j
public class AiController {

    @Autowired
    private AiService aiService;

    @Autowired
    private AiRecordService aiRecordService;

    /**
     * AI 代码生成
     * POST /api/ai/generate
     */
    @PostMapping("/generate")
    public Result<String> generate(@Valid @RequestBody CodeGenerateDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        log.info("用户 {} 请求代码生成: {}", userId, dto.getRequirement());

        String result = aiService.generateCode(dto);
        saveRecord(userId, dto.getRequirement(), result, "GENERATE");
        return Result.success(result);
    }

    /**
     * AI 代码评审
     * POST /api/ai/review
     */
    @PostMapping("/review")
    public Result<String> review(@Valid @RequestBody CodeReviewDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        log.info("用户 {} 请求代码评审", userId);

        String result = aiService.reviewCode(dto);
        saveRecord(userId, dto.getCode(), result, "REVIEW");
        return Result.success(result);
    }

    /**
     * 自动生成接口文档
     * POST /api/ai/doc
     * 请求体: {"code": "Controller代码内容"}
     */
    @PostMapping("/doc")
    public Result<String> generateDoc(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String code = params.get("code");
        if (code == null || code.isBlank()) {
            return Result.error(400, "代码内容不能为空");
        }

        log.info("用户 {} 请求接口文档生成", userId);
        String result = aiService.generateDoc(code);
        saveRecord(userId, code, result, "DOC");
        return Result.success(result);
    }

    /**
     * 项目结构分析
     * POST /api/ai/analyze
     * 请求体: {"code": "项目代码或描述"}
     */
    @PostMapping("/analyze")
    public Result<String> analyze(@RequestBody Map<String, String> params, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        String code = params.get("code");
        if (code == null || code.isBlank()) {
            return Result.error(400, "分析内容不能为空");
        }

        log.info("用户 {} 请求项目结构分析", userId);
        String result = aiService.analyzeStructure(code);
        saveRecord(userId, code, result, "ANALYZE");
        return Result.success(result);
    }

    /**
     * 获取当前用户的 AI 调用历史记录
     * GET /api/ai/records
     */
    @GetMapping("/records")
    public Result<List<AiRecord>> records(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(aiRecordService.listByUserId(userId));
    }

    /**
     * 保存 AI 调用记录
     */
    private void saveRecord(Long userId, String input, String output, String type) {
        AiRecord record = new AiRecord();
        record.setUserId(userId);
        record.setInputText(input);
        record.setOutputText(output);
        record.setType(type);
        aiRecordService.save(record);
    }
}
