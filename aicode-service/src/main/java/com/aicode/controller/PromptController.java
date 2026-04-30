package com.aicode.controller;

import com.aicode.common.Result;
import com.aicode.entity.Prompt;
import com.aicode.service.PromptService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Prompt 模板管理接口
 */
@RestController
@RequestMapping("/api/prompt")
@Slf4j
public class PromptController {

    @Autowired
    private PromptService promptService;

    /**
     * 创建 Prompt 模板
     * POST /api/prompt
     */
    @PostMapping
    public Result<String> create(@RequestBody Prompt prompt) {
        if (prompt.getName() == null || prompt.getName().isBlank()) {
            return Result.error(400, "模板名称不能为空");
        }
        if (prompt.getContent() == null || prompt.getContent().isBlank()) {
            return Result.error(400, "模板内容不能为空");
        }
        promptService.save(prompt);
        return Result.success("创建成功");
    }

    /**
     * 查询 Prompt 列表（可按类型过滤）
     * GET /api/prompt/list?type=GENERATE
     */
    @GetMapping("/list")
    public Result<List<Prompt>> list(@RequestParam(required = false) String type) {
        if (type != null && !type.isBlank()) {
            return Result.success(promptService.listByType(type));
        }
        return Result.success(promptService.list());
    }

    /**
     * 根据 ID 查询 Prompt
     * GET /api/prompt/{id}
     */
    @GetMapping("/{id}")
    public Result<Prompt> getById(@PathVariable Long id) {
        Prompt prompt = promptService.getById(id);
        if (prompt == null) {
            return Result.error(404, "模板不存在");
        }
        return Result.success(prompt);
    }

    /**
     * 更新 Prompt 模板
     * PUT /api/prompt/{id}
     */
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @RequestBody Prompt prompt) {
        if (promptService.getById(id) == null) {
            return Result.error(404, "模板不存在");
        }
        prompt.setId(id);
        promptService.updateById(prompt);
        return Result.success("更新成功");
    }

    /**
     * 删除 Prompt 模板
     * DELETE /api/prompt/{id}
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        if (promptService.getById(id) == null) {
            return Result.error(404, "模板不存在");
        }
        promptService.removeById(id);
        return Result.success("删除成功");
    }
}
