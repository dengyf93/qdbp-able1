package com.gitee.qdbp.tools.http;

import java.util.List;
import java.util.Map;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import com.gitee.qdbp.able.beans.KeyString;
import com.gitee.qdbp.tools.utils.JsonTools;

/**
 * 以application/json的方式提交请求参数
 *
 * @author zhaohuihua
 * @version 160224
 */
public class ParamSetterForJson implements IParamSetter {

    @Override
    public <P> void setGetParams(URIBuilder builder, Map<String, P> params, List<KeyString> logs) {
        throw new RuntimeException("GET request method is not supported!");
    }

    @Override
    public <P> void setUploadParams(HttpPost method, Map<String, P> params, List<KeyString> logs) {
        throw new RuntimeException("UPLOAD request method is not supported!");
    }

    @Override
    public <P> void setPostParams(HttpPost method, Map<String, P> params, List<KeyString> logs) {
        String json = JsonTools.toJsonString(params);
        if (logs != null) {
            logs.add(new KeyString(null, json));
        }
        StringEntity entity = new StringEntity(json, ContentType.APPLICATION_JSON);
        method.setEntity(entity);
    }
}
