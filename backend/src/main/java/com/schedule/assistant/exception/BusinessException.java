// ==================== 文件路径：backend/src/main/java/com/schedule/assistant/exception/BusinessException.java ====================
package com.schedule.assistant.exception;

import lombok.Getter;

/**
 * 自定义业务异常
 * <p>
 * 当业务逻辑校验不通过时抛出，由 {@link GlobalExceptionHandler} 统一捕获并返回友好提示。
 */
@Getter
public class BusinessException extends RuntimeException {

    /** 业务错误码 */
    private final Integer code;

    /**
     * 使用默认错误码 500 构造业务异常
     *
     * @param message 错误描述
     */
    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    /**
     * 指定错误码和描述构造业务异常
     *
     * @param code    业务错误码
     * @param message 错误描述
     */
    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }
}
