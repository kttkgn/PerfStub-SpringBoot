package org.tested.common.enums.error;


import lombok.Getter;

/**
 * 业务错误枚举（用户模块）
 * 规范：错误码 + 错误提示，便于前端统一处理
 */
@Getter
public enum BusinessErrorEnum {
    // ========== 通用错误 ==========
    PARAM_ILLEGAL("USER001", "参数不合法"),
    USER_ID_ILLEGAL("USER002", "用户ID不合法"),
    USER_NOT_EXIST("USER003", "用户ID[%s]不存在"),
    // ========== 新增错误 ==========
    USERNAME_NOT_NULL("USER004", "用户名不能为空"),
    USERNAME_EXIST("USER005", "用户名[%s]已存在"),
    USER_ADD_FAILED("USER006", "用户新增失败"),
    // ========== 删除错误 ==========
    USER_DELETE_FAILED("USER007", "用户删除失败"),
    // ========== 更新错误 ==========
    USER_UPDATE_CONFLICT("USER008", "用户更新失败（并发冲突，请重试）"),

    ;

    /**
     * 错误码
     */
    private final String code;
    /**
     * 错误提示（支持占位符）
     */
    private final String message;

    BusinessErrorEnum(String code, String message) {
        this.code = code;
        this.message = message;
    }

    /**
     * 格式化错误提示（填充占位符）
     */
    public String formatMessage(Object... args) {
        return String.format(this.message, args);
    }
}