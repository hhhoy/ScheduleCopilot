// ==================== 文件路径：backend/src/main/java/com/schedule/assistant/exception/GlobalExceptionHandler.java ====================
package com.schedule.assistant.exception;

import com.schedule.assistant.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * <p>
 * 捕获 Controller 层抛出的各类异常，统一返回 {@link Result} 格式响应。
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 处理参数校验失败异常（@Valid / @Validated 绑定失败时抛出）
     * <p>
     * 收集所有字段校验失败信息，返回 HTTP 400。
     */
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<Void> handleBindException(BindException e) {
        // 收集所有校验失败字段的错误消息，拼接为一条描述
        String errorMsg = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        log.warn("参数校验失败: {}", errorMsg);
        return Result.error(400, errorMsg);
    }

    /**
     * 处理自定义业务异常
     * <p>
     * 由业务代码主动抛出，根据异常中的 code 返回对应状态。
     */
    @ExceptionHandler(BusinessException.class)
    public Result<Void> handleBusinessException(BusinessException e) {
        log.warn("业务异常: code={}, message={}", e.getCode(), e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    /**
     * 处理未捕获的系统异常（兜底处理）
     * <p>
     * 返回 HTTP 500，不对外暴露堆栈细节，仅记录日志便于排查。
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常: ", e);
        return Result.error("System busy, please try again later");
    }
}
