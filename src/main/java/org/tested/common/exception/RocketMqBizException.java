package org.tested.common.exception;

import lombok.Getter;

/**
 * RocketMQ 业务异常
 * @author tested
 * @date 2025-11-27
 */
@Getter
public class RocketMqBizException extends RuntimeException {

    private final String errorCode;

    public RocketMqBizException(String message) {
        super(message);
        this.errorCode = "MQ-500";
    }

    public RocketMqBizException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "MQ-500";
    }

    public RocketMqBizException(String errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }

    public RocketMqBizException(String errorCode, String message, Throwable cause) {
        super(message, cause);
        this.errorCode = errorCode;
    }
}