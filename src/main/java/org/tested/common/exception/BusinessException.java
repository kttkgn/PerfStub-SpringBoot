package org.tested.common.exception;


import lombok.Getter;
import org.tested.common.enums.error.BusinessErrorEnum;

/**
 * 自定义业务异常（支持错误码）
 */
@Getter
public class BusinessException extends RuntimeException {
    /**
     * 错误码
     */
    private final String code;

    /**
     * 仅传错误提示
     */
    public BusinessException(String message) {
        super(message);
        this.code = "DEFAULT";
    }

    /**
     * 传枚举（错误码+提示）
     */
    public BusinessException(BusinessErrorEnum errorEnum) {
        super(errorEnum.getMessage());
        this.code = errorEnum.getCode();
    }

    /**
     * 传枚举 + 格式化参数
     */
    public BusinessException(BusinessErrorEnum errorEnum, Object... args) {
        super(errorEnum.formatMessage(args));
        this.code = errorEnum.getCode();
    }
}