package com.gitee.qdbp.able.exception;

import com.gitee.qdbp.able.result.IResultMessage;
import com.gitee.qdbp.able.result.ResultCode;

/**
 * 表单字段异常类
 *
 * @author zhaohuihua
 * @version 20230726
 */
public class FormFieldException extends NonFatalException {

    private static final long serialVersionUID = -219502305847916492L;

    private String fieldName;

    /** 默认构造函数 **/
    public FormFieldException() {
        super(ResultCode.PARAMETER_FORMAT_ERROR);
    }

    /** 构造函数 **/
    public FormFieldException(String fieldName) {
        super(ResultCode.PARAMETER_FORMAT_ERROR);
        this.fieldName = fieldName;
    }

    /**
     * 构造函数
     *
     * @param fieldName 字段名
     * @param result 错误返回码
     */
    public FormFieldException(String fieldName, IResultMessage result) {
        super(result);
        this.fieldName = fieldName;
    }

    /**
     * 构造函数
     *
     * @param fieldName 字段名
     * @param result 错误返回码
     * @param cause 引发异常的原因
     */
    public FormFieldException(String fieldName, IResultMessage result, Throwable cause) {
        super(result, cause);
        this.fieldName = fieldName;
    }

    /** 设置字段名 **/
    public FormFieldException setFieldName(String fieldName) {
        this.fieldName = fieldName;
        return this;
    }

    /** 字段名 **/
    public String getFieldName() {
        return fieldName;
    }

    @Override
    protected void appendKeywords(StringBuilder buffer) {
        buffer.append('[').append(fieldName).append(']');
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
    public FormFieldException setMessage(String message) {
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
    public FormFieldException setMessage(String pattern, Object... args) {
        super.setMessage(pattern, args);
        return this;
    }

    /**
     * 在消息前面追加异常消息
     *
     * @param message 异常消息
     */
    @Override
    public FormFieldException prependMessage(String message) {
        super.prependMessage(message);
        return this;
    }

    /**
     * 在消息后面追加异常消息
     *
     * @param message 异常消息
     */
    @Override
    public FormFieldException appendMessage(String message) {
        super.appendMessage(message);
        return this;
    }

    /**
     * 设置错误详情
     *
     * @param details 错误详情
     */
    @Override
    public FormFieldException setDetails(String details) {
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
    public FormFieldException setDetails(String pattern, Object... args) {
        super.setDetails(pattern, args);
        return this;
    }

    /** 在错误详情前面追加提示信息 **/
    @Override
    public FormFieldException prependDetails(String details) {
        super.prependDetails(details);
        return this;
    }

    /** 在错误详情后面追加提示信息 **/
    @Override
    public FormFieldException appendDetails(String details) {
        super.appendDetails(details);
        return this;
    }
}
