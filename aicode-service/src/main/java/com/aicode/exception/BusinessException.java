package com.aicode.exception;

import lombok.Getter;

/**
 * 业务异常（Service 层主动抛出，由全局异常处理器统一拦截）
 *
 * 使用示例：
 *   throw new BusinessException(400, "用户名已存在");
 *   throw BusinessException.notFound("项目");
 */
@Getter
public class BusinessException extends RuntimeException {

    private final Integer code;

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    // ---- 快捷工厂方法 ----

    public static BusinessException badRequest(String message) {
        return new BusinessException(400, message);
    }

    public static BusinessException unauthorized() {
        return new BusinessException(401, "未登录或Token已过期");
    }

    public static BusinessException forbidden() {
        return new BusinessException(403, "无权限执行此操作");
    }

    public static BusinessException notFound(String resource) {
        return new BusinessException(404, resource + "不存在");
    }

    public static BusinessException serverError(String message) {
        return new BusinessException(500, message);
    }
}
