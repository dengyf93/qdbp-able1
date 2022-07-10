package com.gitee.qdbp.able.result;

/**
 * 操作异常
 *
 * @author zhaohuihua
 * @version 20220710
 */
public interface IResultException extends IResultMessage {

    /** 简单错误提示 **/
    String getSimpleMessage();

    /** 详细描述 **/
    String getDetails();
}
