package com.gitee.qdbp.able.exception;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.UndeclaredThrowableException;
import com.gitee.qdbp.able.result.IResultException;
import com.gitee.qdbp.able.result.IResultMessage;
import com.gitee.qdbp.tools.utils.StringTools;

/**
 * 业务异常类
 *
 * @author zhaohuihua
 * @version 150915
 */
public class ServiceException extends RuntimeException implements IResultException {

    /** 版本序列号 **/
    private static final long serialVersionUID = 1L;

    /** 错误返回码 **/
    private String code;
    /** 错误详情 **/
    private String details;

    /** 默认构造函数 **/
    public ServiceException() {
    }

    /**
     * 构造函数
     *
     * @param result 错误返回码
     */
    public ServiceException(IResultMessage result) {
        super(getRealMessage(result));
        this.code = result.getCode();
        if (result instanceof IResultException) {
            this.details = ((IResultException) result).getDetails();
        }
    }

    /**
     * 构造函数
     *
     * @param result 错误返回码
     * @param details 错误详情
     * @deprecated 第2个参数含义容易误解为message, 改为throw new ServiceException(...).setDetails(...);
     */
    @Deprecated
    public ServiceException(IResultMessage result, String details) {
        super(getRealMessage(result));
        this.code = result.getCode();
        this.details = details;
    }

    /**
     * 构造函数
     *
     * @param result 错误返回码
     * @param cause 引发异常的原因
     */
    public ServiceException(IResultMessage result, Throwable cause) {
        super(getRealMessage(result), cause);
        this.code = result.getCode();
        if (result instanceof IResultException) {
            this.details = ((IResultException) result).getDetails();
        }
    }

    /**
     * 构造函数
     *
     * @param result 错误返回码
     * @param details 错误详情
     * @param cause 引发异常的原因
     * @deprecated 第2个参数含义容易误解为message, 改为throw new ServiceException(...).setDetails(...);
     */
    @Deprecated
    public ServiceException(IResultMessage result, String details, Throwable cause) {
        super(getRealMessage(result), cause);
        this.code = result.getCode();
        this.details = details;
    }

    /**
     * 获取错误返回码
     *
     * @return 错误返回码
     */
    @Override
    public String getCode() {
        return code;
    }

    /**
     * 设置错误返回码
     * 
     * @param code 错误返回码
     */
    public ServiceException setCode(String code) {
        this.code = code;
        return this;
    }

    /**
     * 获取错误详情
     *
     * @return 错误详情
     */
    @Override
    public String getDetails() {
        return details;
    }

    /**
     * 设置错误详情
     * 
     * @param details 错误详情
     */
    public ServiceException setDetails(String details) {
        this.details = details;
        return this;
    }

    /**
     * 设置错误详情
     *
     * @param pattern 错误消息
     * @param args 替换参数
     * @return 对象自身
     */
    public ServiceException setDetails(String pattern, Object... args) {
        if (pattern == null || pattern.length() == 0 || args == null || args.length == 0) {
            this.details = pattern;
            return this;
        } else {
            String fmt = StringTools.replace(pattern, "{}", "%s");
            this.details = String.format(fmt, args);
            return this;
        }
    }

    /**
     * 获取简化的错误消息 (不会包含错误详情)
     *
     * @return 错误消息
     */
    @Override
    public String getSimpleMessage() {
        return super.getMessage();
    }

    @Override
    public String getMessage() {
        StringBuilder buffer = new StringBuilder();
        buffer.append(getSimpleMessage());
        appendDetails(buffer, details);
        return buffer.toString();
    }

    @Override
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        buffer.append(getClass().getSimpleName());
        buffer.append('[').append(code).append(']');
        buffer.append(getSimpleMessage());
        appendDetails(buffer, details);
        return buffer.toString();
    }

    private void appendDetails(StringBuilder buffer, String details) {
        if (details != null && details.length() > 0) {
            int nlIndex = details.indexOf('\n');
            if (nlIndex < 0) {
                buffer.append('(').append(details).append(')');
            } else {
                buffer.append(' ').append(details);
            }
        }
    }

    private static String getRealMessage(IResultMessage result) {
        if (result instanceof IResultException) {
            return ((IResultException) result).getSimpleMessage();
        } else {
            return result.getMessage();
        }
    }

    /** 从exception.cause中查找ServiceException, 如果存在则抛出该异常 **/
    public static void throwWhenServiceException(Throwable e) throws ServiceException {
        ServiceException exception = findWhenServiceException(e);
        if (exception != null) {
            throw exception;
        }
    }

    /** 从exception.cause中查找ServiceException, 如果不存在则返回null **/
    public static ServiceException findWhenServiceException(Throwable e) throws ServiceException {
        Throwable unwrapped = e;
        while (unwrapped != null) {
            if (unwrapped instanceof InvocationTargetException) {
                unwrapped = ((InvocationTargetException) unwrapped).getTargetException();
            } else if (unwrapped instanceof UndeclaredThrowableException) {
                unwrapped = ((UndeclaredThrowableException) unwrapped).getUndeclaredThrowable();
            } else {
                break;
            }
        }

        Throwable cause = unwrapped;
        if (cause == e) {
            cause = e.getCause();
        }
        while (cause != null) {
            if (cause instanceof ServiceException) {
                return (ServiceException) cause;
            }
            cause = cause.getCause();
        }
        return null;
    }
}
