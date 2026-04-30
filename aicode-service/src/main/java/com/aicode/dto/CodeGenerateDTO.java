package com.aicode.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 代码生成请求 DTO
 */
@Data
public class CodeGenerateDTO {

    /** 编程语言: Java / Python / JavaScript / Vue */
    @NotBlank(message = "编程语言不能为空")
    private String language;

    /** 技术框架: Spring Boot / MyBatis Plus / Vue3 等 */
    private String framework;

    /** 功能需求描述 */
    @NotBlank(message = "需求描述不能为空")
    private String requirement;

    /** 输出风格: 标准规范 / 简洁 / 详细注释 */
    private String style;

    /** 关联项目 ID（可选） */
    private Long projectId;
}
