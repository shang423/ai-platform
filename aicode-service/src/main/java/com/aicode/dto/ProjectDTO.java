package com.aicode.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 项目请求 DTO
 */
@Data
public class ProjectDTO {

    @NotBlank(message = "项目名称不能为空")
    private String name;

    private String description;

    private String techStack;

    private String status;
}
