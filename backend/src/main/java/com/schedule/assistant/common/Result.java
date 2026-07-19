// ==================== 文件路径：backend/src/main/java/com/schedule/assistant/common/Result.java ====================
package com.schedule.assistant.common;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.LocalDateTime;

/**
 * 统一响应结果封装
 * <p>
 * 所有 API 返回值统一使用该类包装，保证前后端交互格式一致。
 *
 * @param <T> 响应数据类型
 */
@JsonInclude(JsonInclude.Include.NON_NULL)  // 序列化时忽略 null 字段，减少传输体积
public class Result<T> {

    /** 状态码 */
    private Integer code;

    /** 提示消息 */
    private String message;

    /** 响应数据 */
    private T data;

    /** 时间戳（自动初始化） */
    private LocalDateTime timestamp;

    // ==================== 构造函数私有化，禁止外部直接 new ====================
    private Result() {
        this.timestamp = LocalDateTime.now();
    }

    // ==================== 静态工厂方法 ====================

    /**
     * 成功响应（仅返回数据）
     *
     * @param data 响应数据
     * @param <T>  数据类型
     * @return Result 实例
     */
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.code = 200;
        result.message = "success";
        result.data = data;
        return result;
    }

    /**
     * 成功响应（自定义消息 + 数据）
     *
     * @param message 自定义成功消息
     * @param data    响应数据
     * @param <T>     数据类型
     * @return Result 实例
     */
    public static <T> Result<T> success(String message, T data) {
        Result<T> result = new Result<>();
        result.code = 200;
        result.message = message;
        result.data = data;
        return result;
    }

    /**
     * 失败响应（自定义状态码和消息）
     *
     * @param code    错误码
     * @param message 错误描述
     * @param <T>     数据类型
     * @return Result 实例
     */
    public static <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<>();
        result.code = code;
        result.message = message;
        result.data = null;
        return result;
    }

    /**
     * 失败响应（默认 500 状态码）
     *
     * @param message 错误描述
     * @param <T>     数据类型
     * @return Result 实例
     */
    public static <T> Result<T> error(String message) {
        return error(500, message);
    }

    // ==================== Getter / Setter ====================

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
