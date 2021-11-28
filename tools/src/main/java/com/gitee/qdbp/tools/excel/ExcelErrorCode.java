package com.gitee.qdbp.tools.excel;

import com.gitee.qdbp.able.i18n.LocaleTools;
import com.gitee.qdbp.able.result.IResultMessage;

/**
 * 文件类结果返回码枚举类
 *
 * @author zhaohuihua
 * @version 150915
 */
public enum ExcelErrorCode implements IResultMessage {

    /** 数据格式错误 **/
    EXCEL_DATA_FORMAT_ERROR,

    /** Sheet不存在 **/
    EXCEL_SHEET_NOT_FOUND,

    /**
     * 文件不存在
     * @deprecated move to FileErrorCode.FILE_NOT_FOUND
     */
    @Deprecated
    FILE_NOT_FOUND,

    /**
     * 文件读取失败
     * @deprecated move to FileErrorCode.FILE_READ_ERROR
     */
    @Deprecated
    FILE_READ_ERROR,

    /**
     * 文件写入失败
     * @deprecated move to FileErrorCode.FILE_WRITE_ERROR
     */
    @Deprecated
    FILE_WRITE_ERROR,

    /**
     * 文件格式错误
     * @deprecated move to FileErrorCode.FILE_FORMAT_ERROR
     */
    @Deprecated
    FILE_FORMAT_ERROR,

    /**
     * 文件模板格式错误
     * @deprecated move to FileErrorCode.FILE_TEMPLATE_ERROR
     */
    @Deprecated
    FILE_TEMPLATE_ERROR;

    /** {@inheritDoc} **/
    @Override
    public String getCode() {
        return this.name();
    }

    /** {@inheritDoc} **/
    @Override
    public String getMessage() {
        return LocaleTools.getMessage(this);
    }
}
