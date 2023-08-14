package com.gitee.qdbp.tools.excel.exception;

import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.result.IResultMessage;
import com.gitee.qdbp.tools.utils.StringTools;

/**
 * 结果集不匹配
 *
 * @author zhaohuihua
 * @version 190324
 */
public class ResultSetMismatchException extends ServiceException {

    /** serialVersionUID **/
    private static final long serialVersionUID = 1L;

    /**
     * 构造函数
     * 
     * @param message 异常消息
     */
    public ResultSetMismatchException(String message) {
        super(ErrorCode.RESULT_SET_MISMATCH);
        super.setMessage(message);
    }

    private enum ErrorCode implements IResultMessage {

        RESULT_SET_MISMATCH;

        @Override
        public String getCode() {
            return this.name();
        }

        @Override
        public String getMessage() {
            return StringTools.replace(this.name(), "_", " ", ".", "");
        }
    }
}
