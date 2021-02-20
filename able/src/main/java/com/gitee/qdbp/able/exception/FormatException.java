package com.gitee.qdbp.able.exception;


/**
 * 格式错误异常类
 * 
 * @author zhaohuihua
 * @version 20210220
 * @since 3.2.11
 */
public class FormatException extends EditableException {

    /** 版本序列号 **/
    private static final long serialVersionUID = 7269605602712999273L;

    /** 构造函数 **/
    public FormatException() {
        super();
    }

    /**
     * 构造函数
     * 
     * @param message 异常信息
     */
    public FormatException(String message) {
        super(message);
    }

    /**
     * 构造函数
     * 
     * @param cause 引发原因
     */
    public FormatException(Throwable cause) {
        super(cause);
    }

    /**
     * 构造函数
     * 
     * @param message 异常信息
     * @param cause 引发原因
     */
    public FormatException(String message, Throwable cause) {
        super(message, cause);
    }
}