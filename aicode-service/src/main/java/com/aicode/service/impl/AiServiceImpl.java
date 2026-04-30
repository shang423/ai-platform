package com.aicode.service.impl;

import com.aicode.config.AiConfig;
import com.aicode.dto.CodeGenerateDTO;
import com.aicode.dto.CodeReviewDTO;
import com.aicode.service.AiService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * AI 大模型服务实现（支持 OpenAI / 通义千问 / 智谱AI）
 */
@Service
@Slf4j
public class AiServiceImpl implements AiService {

    @Autowired
    private AiConfig aiConfig;

    @Autowired
    private RestTemplate restTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public String generateCode(CodeGenerateDTO dto) {
        String framework = dto.getFramework() != null ? dto.getFramework() : "通用";
        String style = dto.getStyle() != null ? dto.getStyle() : "标准规范";

        String systemPrompt = String.format(
                "你是一位资深%s架构师，精通%s框架。请根据用户需求，生成完整、规范的代码。\n" +
                "输出格式：\n" +
                "1. 完整代码（每个文件单独展示）\n" +
                "2. 代码说明（简要解释实现思路）\n" +
                "3. 文件结构建议",
                dto.getLanguage(), framework);

        String userMessage = String.format(
                "请生成以下需求的代码：\n" +
                "- 编程语言：%s\n" +
                "- 技术框架：%s\n" +
                "- 功能需求：%s\n" +
                "- 输出风格：%s",
                dto.getLanguage(), framework, dto.getRequirement(), style);

        return chat(systemPrompt, userMessage);
    }

    @Override
    public String reviewCode(CodeReviewDTO dto) {
        String language = dto.getLanguage() != null ? dto.getLanguage() : "未知";

        String systemPrompt =
                "你是一位专业的代码审查专家，具备丰富的代码质量分析经验。\n" +
                "请对提交的代码进行全面审查，检测以下内容：\n" +
                "1. 代码规范问题（命名不规范、重复代码等）\n" +
                "2. 安全风险（SQL注入、XSS风险、空指针风险等）\n" +
                "3. 性能问题（N+1查询、大对象创建、无效循环等）\n" +
                "4. 重构建议（输出优化方案和推荐代码）\n" +
                "请用中文输出结构化审查报告，格式清晰专业。";

        String userMessage = String.format(
                "请对以下%s代码进行审查：\n\n```\n%s\n```",
                language, dto.getCode());

        return chat(systemPrompt, userMessage);
    }

    @Override
    public String generateDoc(String controllerCode) {
        String systemPrompt =
                "你是一位API文档专家。请根据提供的Controller代码，自动生成接口文档。\n" +
                "文档格式（每个接口包含）：\n" +
                "- 接口地址\n" +
                "- 请求方法（GET/POST/PUT/DELETE）\n" +
                "- 请求参数说明\n" +
                "- 返回参数说明\n" +
                "- 请求/响应示例JSON\n" +
                "用Markdown格式输出，排版整洁清晰。";

        String userMessage = String.format(
                "请为以下Controller代码生成接口文档：\n\n```java\n%s\n```",
                controllerCode);

        return chat(systemPrompt, userMessage);
    }

    @Override
    public String analyzeStructure(String projectCode) {
        String systemPrompt =
                "你是一位资深Java架构师，擅长项目结构分析。\n" +
                "请分析提供的代码或项目描述，输出：\n" +
                "1. 包结构分析（各包的职责说明）\n" +
                "2. 模块划分与模块职责\n" +
                "3. 核心依赖关系\n" +
                "4. 架构评估与改进建议\n" +
                "用Markdown格式输出，可用树状图展示结构。";

        String userMessage = "请分析以下项目代码结构：\n\n" + projectCode;

        return chat(systemPrompt, userMessage);
    }

    @Override
    public String chat(String systemPrompt, String userMessage) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(aiConfig.getApiKey());

            // 构造请求体（OpenAI Chat Completions 标准格式）
            ObjectNode requestBody = objectMapper.createObjectNode();
            requestBody.put("model", aiConfig.getModel());
            requestBody.put("stream", false);

            ArrayNode messages = objectMapper.createArrayNode();

            ObjectNode systemMsg = objectMapper.createObjectNode();
            systemMsg.put("role", "system");
            systemMsg.put("content", systemPrompt);
            messages.add(systemMsg);

            ObjectNode userMsg = objectMapper.createObjectNode();
            userMsg.put("role", "user");
            userMsg.put("content", userMessage);
            messages.add(userMsg);

            requestBody.set("messages", messages);

            HttpEntity<String> entity = new HttpEntity<>(requestBody.toString(), headers);

            String url = aiConfig.getBaseUrl() + "/chat/completions";
            log.info("调用 AI API: provider={}, model={}", aiConfig.getProvider(), aiConfig.getModel());

            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);

            JsonNode root = objectMapper.readTree(response.getBody());
            return root.path("choices").get(0).path("message").path("content").asText();

        } catch (Exception e) {
            log.error("AI API 调用失败: {}", e.getMessage(), e);
            return "AI 服务暂时不可用，请稍后重试。\n错误信息：" + e.getMessage();
        }
    }
}
