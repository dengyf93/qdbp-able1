package com.gitee.qdbp.able.exception;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.UndeclaredThrowableException;
import com.gitee.qdbp.able.result.IResultException;
import com.gitee.qdbp.able.result.IResultMessage;
import com.gitee.qdbp.able.result.ResultCode;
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
    /** 异常消息 **/
    private String message;
    /** 错误详情 **/
    private String details;

    /** 默认构造函数 **/
    public ServiceException() {
        this(ResultCode.SERVER_INNER_ERROR);
    }

    /**
     * 构造函数
     *
     * @param result 错误返回码
     */
    public ServiceException(IResultMessage result) {
        super(getRealMessage(result));
        this.code = result.getCode();
        this.message = getRealMessage(result);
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
        this(result);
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
        this.message = getRealMessage(result);
        if (result instanceof IResultException) {
            this.details = ((IResultException) result).getDetails();
        } else if (cause instanceof IResultException) {
            this.details = ((IResultException) cause).getDetails();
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
        this(result, cause);
        this.details = details;
    }

    /** 判断是不是特定的异常 **/
    public boolean is(IResultMessage rm) {
        return rm.getCode().equals(this.getCode());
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

    /** 提供给子类追加需要输出在异常信息中的关键字 **/
    protected void appendKeywords(StringBuilder buffer) {
    }

    /**
     * 获取简化的错误消息 (不会包含错误详情)
     *
     * @return 错误消息
     */
    @Override
    public String getSimpleMessage() {
        return message;
    }

    @Override
    public String getMessage() {
        StringBuilder buffer = new StringBuilder();
        appendKeywords(buffer);
        buffer.append(getSimpleMessage());
        appendDetails(buffer, details);
        return buffer.toString();
    }

    /**
     * 设置消息
     *
     * @param message 消息
     */
    protected ServiceException setMessage(String message) {
        this.message = message;
        return this;
    }

    /**
     * 重新设置错误消息
     * @param pattern 错误消息
     * @param args 替换参数
     * @return 对象自身
     */
    public ServiceException setMessage(String pattern, Object... args) {
        if (pattern == null || pattern.length() == 0 || args == null || args.length == 0) {
            this.message = pattern;
        } else {
            String fmt = StringTools.replace(pattern, "{}", "%s");
            this.message = String.format(fmt, args);
        }
        return this;
    }

    /**
     * 在消息前面追加异常消息
     *
     * @param message 异常消息
     */
    public ServiceException prependMessage(String message) {
        if (message != null && message.length() > 0) {
            this.message = (this.message == null) ? message : (message + " " + this.message);
        }
        return this;
    }

    /**
     * 在消息后面追加异常消息
     *
     * @param message 异常消息
     */
    public ServiceException appendMessage(String message) {
        if (message != null && message.length() > 0) {
            this.message = (this.message == null) ? message : (this.message + " " + message);
        }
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
        } else {
            String fmt = StringTools.replace(pattern, "{}", "%s");
            this.details = String.format(fmt, args);
        }
        return this;
    }

    /** 在错误详情前面追加提示信息 **/
    public ServiceException prependDetails(String details) {
        if (details != null && details.length() > 0) {
            this.details = (this.details == null) ? details : (details + " " + this.details);
        }
        return this;
    }

    /** 在错误详情后面追加提示信息 **/
    public ServiceException appendDetails(String details) {
        if (details != null && details.length() > 0) {
            this.details = (this.details == null) ? details : (this.details + " " + details);
        }
        return this;
    }

    @Override
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        buffer.append(getClass().getSimpleName());
        buffer.append('[').append(code).append(']');
        appendKeywords(buffer);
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
