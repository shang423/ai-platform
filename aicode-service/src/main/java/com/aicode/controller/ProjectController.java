package com.aicode.controller;

import com.aicode.common.Result;
import com.aicode.dto.ProjectDTO;
import com.aicode.entity.Project;
import com.aicode.service.ProjectService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 项目管理接口
 */
@RestController
@RequestMapping("/api/project")
@Slf4j
public class ProjectController {

    @Autowired
    private ProjectService projectService;

    /**
     * 创建项目
     * POST /api/project
     */
    @PostMapping
    public Result<String> create(@Valid @RequestBody ProjectDTO dto, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");

        Project project = new Project();
        project.setUserId(userId);
        project.setName(dto.getName());
        project.setDescription(dto.getDescription());
        project.setTechStack(dto.getTechStack());
        project.setStatus("ACTIVE");

        projectService.save(project);
        return Result.success("项目创建成功");
    }

    /**
     * 获取当前用户的项目列表
     * GET /api/project/list
     */
    @GetMapping("/list")
    public Result<List<Project>> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        return Result.success(projectService.listByUserId(userId));
    }

    /**
     * 根据 ID 获取项目详情
     * GET /api/project/{id}
     */
    @GetMapping("/{id}")
    public Result<Project> getById(@PathVariable Long id) {
        Project project = projectService.getById(id);
        if (project == null) {
            return Result.error(404, "项目不存在");
        }
        return Result.success(project);
    }

    /**
     * 更新项目信息
     * PUT /api/project/{id}
     */
    @PutMapping("/{id}")
    public Result<String> update(@PathVariable Long id, @Valid @RequestBody ProjectDTO dto) {
        Project project = projectService.getById(id);
        if (project == null) {
            return Result.error(404, "项目不存在");
        }
        project.setName(dto.getName());
        project.setDescription(dto.getDescription());
        project.setTechStack(dto.getTechStack());
        if (dto.getStatus() != null) {
            project.setStatus(dto.getStatus());
        }
        projectService.updateById(project);
        return Result.success("项目更新成功");
    }

    /**
     * 删除项目（逻辑删除）
     * DELETE /api/project/{id}
     */
    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        if (projectService.getById(id) == null) {
            return Result.error(404, "项目不存在");
        }
        projectService.removeById(id);
        return Result.success("项目删除成功");
    }
}
