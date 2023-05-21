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
    /** 文件查询失败 **/
    FILE_QUERY_ERROR,
    /** 文件写入失败 **/
    FILE_WRITE_ERROR,
    /** 文件保存失败 **/
    FILE_SAVE_ERROR,
    /** 文件导入失败 **/
    FILE_IMPORT_ERROR,
    /** 文件导出失败 **/
    FILE_EXPORT_ERROR,
    /** 文件上传失败 **/
    FILE_UPLOAD_ERROR,
    /** 文件下载失败 **/
    FILE_DOWNLOAD_ERROR,
    /** 文件重命名失败 **/
    FILE_RENAME_ERROR,
    /** 文件删除失败 **/
    FILE_DELETE_ERROR,
    /** 文件处理失败 **/
    FILE_HANDLE_ERROR,

    /** 文件模板格式错误 **/
    FILE_TEMPLATE_ERROR,
    /** 文件格式错误 **/
    FILE_FORMAT_ERROR,
    /** 文件路径错误 **/
    FILE_PATH_ERROR,
    /** 文件大小超出限制 **/
    FILE_SIZE_OVER_LIMIT,
    /** 缺少文件扩展名 **/
    FILE_EXTENSION_LOSE,
    /** 不支持的文件类型; **/
    FILE_EXTENSION_ERROR;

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
