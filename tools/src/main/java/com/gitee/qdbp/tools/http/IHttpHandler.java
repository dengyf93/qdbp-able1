package com.gitee.qdbp.tools.http;

import java.util.Map;
import com.gitee.qdbp.able.result.ResponseMessage;
import org.apache.http.Header;
import org.apache.http.client.CookieStore;

/**
 * 参数处理和结果解析
 *
 * @author zhaohuihua
 * @version 160907
 */
public interface IHttpHandler {

    /** 获取Cookie存储器 **/
    CookieStore getCookieStore();

    /** 获取基础header参数 **/
    Header[] getBaseHeaders();

    /**
     * 填充基础参数, 如填充配置信息在的公共参数/计算摘要等操作
     * 
     * @param params 业务参数
     * @return 业务参数+基础参数
     */
    <P> Map<String, Object> fillBaseParams(HttpUrl hurl, Map<String, P> params);

    /**
     * 解析结果
     * 
     * @param hurl URL地址
     * @param string 响应报文
     * @return ResponseMessage
     * @throws RemoteServiceException 远程服务异常
     * @throws Exception 解析失败
     */
    ResponseMessage parseResult(HttpUrl hurl, String string) throws RemoteServiceException, Exception;
}
