package com.gitee.qdbp.able.exception;

import com.gitee.qdbp.able.result.ResultCode;

/**
 * 资源未找到
 *
 * @author zhaohuihua
 * @version 170624
 */
public class ResourceNotFoundException extends ServiceException {

    /** 版本序列号 **/
    private static final long serialVersionUID = 1L;

    public ResourceNotFoundException() {
        super();
    }

    public ResourceNotFoundException(String message) {
        super(ResultCode.RESOURCE_NOT_FOUND);
        this.setMessage(message);
    }

    public ResourceNotFoundException(Throwable cause) {
        super(ResultCode.RESOURCE_NOT_FOUND, cause);
    }

    public ResourceNotFoundException(String message, Throwable cause) {
        super(ResultCode.RESOURCE_NOT_FOUND, cause);
        this.setMessage(message);
    }

}
