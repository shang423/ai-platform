-- ================================================
-- AI Code Platform 数据库初始化脚本
-- 数据库: aicode
-- ================================================

CREATE DATABASE IF NOT EXISTS aicode DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE aicode;

-- ------------------------------------------------
-- 用户表
-- ------------------------------------------------
CREATE TABLE IF NOT EXISTS `user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `username`    VARCHAR(50)  NOT NULL                COMMENT '用户名',
    `password`    VARCHAR(100) NOT NULL                COMMENT '密码（MD5加密）',
    `email`       VARCHAR(100) DEFAULT NULL            COMMENT '邮箱',
    `role`        VARCHAR(20)  DEFAULT 'USER'          COMMENT '角色: USER / ADMIN',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ------------------------------------------------
-- 项目表
-- ------------------------------------------------
CREATE TABLE IF NOT EXISTS `project` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id`     BIGINT       NOT NULL                COMMENT '所属用户ID',
    `name`        VARCHAR(100) NOT NULL                COMMENT '项目名称',
    `description` TEXT         DEFAULT NULL            COMMENT '项目描述',
    `tech_stack`  VARCHAR(200) DEFAULT NULL            COMMENT '技术栈',
    `status`      VARCHAR(20)  DEFAULT 'ACTIVE'        COMMENT '状态: ACTIVE / ARCHIVED',
    `is_deleted`  TINYINT(1)   DEFAULT 0               COMMENT '逻辑删除: 0-正常 1-已删除',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='项目表';

-- ------------------------------------------------
-- AI 调用记录表
-- ------------------------------------------------
CREATE TABLE IF NOT EXISTS `ai_record` (
    `id`          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `user_id`     BIGINT      DEFAULT NULL            COMMENT '用户ID',
    `input_text`  LONGTEXT    DEFAULT NULL            COMMENT '输入内容',
    `output_text` LONGTEXT    DEFAULT NULL            COMMENT '输出内容',
    `type`        VARCHAR(50) DEFAULT NULL            COMMENT '类型: GENERATE / REVIEW / DOC / ANALYZE',
    `create_time` DATETIME    DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='AI调用记录表';

-- ------------------------------------------------
-- Prompt 模板表
-- ------------------------------------------------
CREATE TABLE IF NOT EXISTS `prompt` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `name`        VARCHAR(100) NOT NULL                COMMENT '模板名称',
    `content`     LONGTEXT     NOT NULL                COMMENT '模板内容',
    `type`        VARCHAR(50)  DEFAULT NULL            COMMENT '类型: GENERATE / REVIEW / DOC',
    `description` VARCHAR(200) DEFAULT NULL            COMMENT '描述',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Prompt模板表';

-- ------------------------------------------------
-- 初始化 Prompt 模板数据
-- ------------------------------------------------
INSERT INTO `prompt` (`name`, `content`, `type`, `description`) VALUES
('Java后端代码生成', '你是一位资深Java架构师，精通Spring Boot框架。请根据用户需求，生成完整、规范的Java代码，包含Controller、Service、Mapper、Entity各层。代码需符合阿里巴巴Java开发规范。', 'GENERATE', 'Java Spring Boot标准代码生成模板'),
('Vue前端代码生成', '你是一位资深前端工程师，精通Vue3和Element Plus。请根据用户需求，生成规范的Vue3组件代码，使用Composition API风格。', 'GENERATE', 'Vue3前端代码生成模板'),
('代码安全审查', '你是一位安全专家，请对提交的代码进行安全审查，重点检测SQL注入、XSS攻击、越权访问、敏感信息泄露等安全漏洞，并给出修复建议。', 'REVIEW', '代码安全审查专用模板'),
('代码质量审查', '你是一位代码质量专家，请对提交的代码进行全面审查，检测代码规范、性能瓶颈、重复代码、设计模式不当等问题，并给出优化建议。', 'REVIEW', '代码质量审查模板'),
('RESTful API文档生成', '你是一位API文档专家，请根据Controller代码，生成标准的RESTful API文档，包括接口说明、请求参数、响应格式和示例。用Markdown格式输出。', 'DOC', 'RESTful接口文档生成模板');

