package com.gitee.qdbp.tools.http;

import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.beans.KeyString;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.utils.URIBuilder;

/**
 * 参数处理接口
 *
 * @author zhaohuihua
 * @version 160907
 */
public interface IParamSetter {

    /**
     * 设置GET参数
     *
     * @param builder URIBuilder
     * @param params 参数
     * @param logs 日志收集容器
     */
    <P> void setGetParams(URIBuilder builder, Map<String, P> params, List<KeyString> logs);

    /**
     * 设置POST参数
     *
     * @param method HttpPost
     * @param params 参数
     * @param logs 日志收集容器
     */
    <P> void setPostParams(HttpPost method, Map<String, P> params, List<KeyString> logs);

    /**
     * 设置文件上传参数<br>
     * 这种方式提交的参数, Filter无法获取到, 只有通过Controller才能获取到, 因为是以二进制流的方式提交的
     *
     * @param method HttpPost
     * @param params 参数
     * @param logs 日志收集容器
     */
    <P> void setUploadParams(HttpPost method, Map<String, P> params, List<KeyString> logs);
}
