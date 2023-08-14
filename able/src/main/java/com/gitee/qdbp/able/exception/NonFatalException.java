package com.gitee.qdbp.able.exception;

import com.gitee.qdbp.able.result.IResultMessage;
import com.gitee.qdbp.able.result.ResultCode;

/**
 * 非致命异常 (业务提示级别的异常)
 *
 * @author zhaohuihua
 * @version 20230726
 */
public class NonFatalException extends ServiceException {

    private static final long serialVersionUID = -5189857843104774374L;

    /** 默认构造函数 **/
    public NonFatalException() {
        super(ResultCode.PARAMETER_FORMAT_ERROR);
    }

    /**
     * 构造函数
     *
     * @param result 错误返回码
     */
    public NonFatalException(IResultMessage result) {
        super(result);
    }

    /**
     * 构造函数
     *
     * @param result 错误返回码
     * @param cause 引发异常的原因
     */
    public NonFatalException(IResultMessage result, Throwable cause) {
        super(result, cause);
    }

    /**
     * 设置错误返回码
     *
     * @param code 错误返回码
     */
    @Override
    public ServiceException setCode(String code) {
        super.setCode(code);
        return this;
    }

    /**
     * 设置消息
     *
     * @param message 消息
     */
    @Override
    public NonFatalException setMessage(String message) {
        super.setMessage(message);
        return this;
    }

    /**
     * 重新设置错误消息
     * @param pattern 错误消息
     * @param args 替换参数
     * @return 对象自身
     */
    @Override
    public NonFatalException setMessage(String pattern, Object... args) {
        super.setMessage(pattern, args);
        return this;
    }

    /**
     * 在消息前面追加异常消息
     *
     * @param message 异常消息
     */
    @Override
    public NonFatalException prependMessage(String message) {
        super.prependMessage(message);
        return this;
    }

    /**
     * 在消息后面追加异常消息
     *
     * @param message 异常消息
     */
    @Override
    public NonFatalException appendMessage(String message) {
        super.appendMessage(message);
        return this;
    }

    /**
     * 设置错误详情
     *
     * @param details 错误详情
     */
    @Override
    public NonFatalException setDetails(String details) {
        super.setDetails(details);
        return this;
    }

    /**
     * 设置错误详情
     *
     * @param pattern 错误消息
     * @param args 替换参数
     * @return 对象自身
     */
    @Override
    public NonFatalException setDetails(String pattern, Object... args) {
        super.setDetails(pattern, args);
        return this;
    }

    /** 在错误详情前面追加提示信息 **/
    @Override
    public NonFatalException prependDetails(String details) {
        super.prependDetails(details);
        return this;
    }

    /** 在错误详情后面追加提示信息 **/
    @Override
    public NonFatalException appendDetails(String details) {
        super.appendDetails(details);
        return this;
    }
}
