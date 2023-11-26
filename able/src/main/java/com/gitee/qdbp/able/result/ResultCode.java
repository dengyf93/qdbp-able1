package com.gitee.qdbp.able.result;

import com.gitee.qdbp.able.i18n.LocaleTools;

/**
 * 结果返回码枚举类
 *
 * @author zhaohuihua
 * @version 150915
 */
public enum ResultCode implements IResultMessage {

    /** 操作成功 **/
    SUCCESS,

    /** 必填参数不能为空 **/
    PARAMETER_IS_REQUIRED,

    /** 参数格式错误 **/
    PARAMETER_FORMAT_ERROR,

    /** 参数值错误 **/
    PARAMETER_VALUE_ERROR,

    /** 参数值超出允许范围(一般是指数字或日期) **/
    PARAMETER_OUT_RANGE,

    /** 服务器内部异常 **/
    SERVER_INNER_ERROR,

    /** 远程服务调用失败 **/
    REMOTE_SERVICE_ERROR,

    /** 远程服务对方返回失败 **/
    REMOTE_SERVICE_FAIL,

    /** 远程服务未找到 **/
    REMOTE_SERVICE_NOT_FOUND,

    /** 远程服务请求超时 **/
    REMOTE_SERVICE_TIMEOUT,

    /** 资源不存在 **/
    RESOURCE_NOT_FOUND,

    /** 数据库INSERT失败 **/
    DB_INSERT_ERROR,

    /** 数据库UPDATE失败 **/
    DB_UPDATE_ERROR,

    /** 数据库DELETE失败 **/
    DB_DELETE_ERROR,

    /** 数据库SELECT失败 **/
    DB_SELECT_ERROR,

    /** 违反唯一约束 **/
    DB_DUPLICATE_KEY,

    /** 记录不存在 **/
    RECORD_NOT_EXIST,

    /** 记录状态错误 **/
    RECORD_STATE_ERROR,

    /** 用户未登录 **/
    UNAUTHORIZED,

    /** 没有权限 **/
    FORBIDDEN,

    /** 访问被拒绝 **/
    ACCESS_DENIED,

    /** 操作已超时 **/
    OPERATE_TIMEOUT,

    /** 系统配置错误 **/
    SYSTEM_CONFIG_ERROR,

    /** 系统配置不存在 **/
    SYSTEM_CONFIG_NOT_FOUND,

    /** 数据转换失败 **/
    DATA_CONVERT_ERROR,

    /** 不支持该操作 **/
    UNSUPPORTED_OPERATION;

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
