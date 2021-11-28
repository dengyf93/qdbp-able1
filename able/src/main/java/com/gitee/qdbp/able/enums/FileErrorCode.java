package com.gitee.qdbp.able.enums;

import com.gitee.qdbp.able.i18n.LocaleTools;
import com.gitee.qdbp.able.result.IResultMessage;

/**
 * 文件错误枚举
 *
 * @author zhaohuihua
 * @version 20211127
 */
public enum FileErrorCode implements IResultMessage {

    /** 文件不存在 **/
    FILE_NOT_FOUND,
    /** 文件读取失败 **/
    FILE_READ_ERROR,
    /** 文件写入失败 **/
    FILE_WRITE_ERROR,
    /** 文件格式错误 **/
    FILE_FORMAT_ERROR,
    /** 文件模板格式错误 **/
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
