package com.research.common.constants;

public enum ErrorCode {

    SUCCESS(200, "操作成功"),
    
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "没有权限"),
    NOT_FOUND(404, "资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    
    INTERNAL_ERROR(500, "系统内部错误"),
    BUSINESS_ERROR(501, "业务异常"),
    
    USER_NOT_FOUND(1001, "用户不存在"),
    USER_ALREADY_EXISTS(1002, "用户已存在"),
    PASSWORD_ERROR(1003, "密码错误"),
    USER_DISABLED(1004, "用户已被禁用"),
    
    PROJECT_NOT_FOUND(2001, "项目不存在"),
    PROJECT_ALREADY_EXISTS(2002, "项目已存在"),
    PROJECT_STATUS_ERROR(2003, "项目状态错误"),
    
    APPROVAL_NOT_FOUND(3001, "审批不存在"),
    APPROVAL_STATUS_ERROR(3002, "审批状态错误"),
    
    EXPENSE_NOT_FOUND(4001, "支出不存在"),
    EXPENSE_AMOUNT_ERROR(4002, "支出金额错误"),
    BUDGET_NOT_ENOUGH(4003, "预算不足"),
    
    ACHIEVEMENT_NOT_FOUND(5001, "成果不存在");

    private final Integer code;
    private final String message;

    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
