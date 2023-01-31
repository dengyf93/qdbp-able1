package com.gitee.qdbp.tools.http;

import java.io.File;
import java.io.InputStream;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.gitee.qdbp.able.beans.KeyString;
import com.gitee.qdbp.tools.utils.JsonTools;
import org.apache.http.HttpEntity;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.mime.HttpMultipartMode;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.message.BasicNameValuePair;

/**
 * 以application/x-www-form-urlencoded的方式提交请求参数
 *
 * @author zhaohuihua
 * @version 160224
 */
public class ParamSetterForForm implements IParamSetter {

    protected Charset charset;
    protected ContentType contentType;

    public ParamSetterForForm(Charset charset) {
        this.charset = charset;
        this.contentType = ContentType.create("text/plain", charset);
    }

    @Override
    public <P> void setGetParams(URIBuilder builder, Map<String, P> params, List<KeyString> logs) {
        builder.setCharset(charset);
        Set<Map.Entry<String, P>> sets = params.entrySet();
        for (Map.Entry<String, P> entry : sets) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if (key == null || value == null) {
                continue;
            }
            if (value instanceof Object[]) {
                Object[] objects = (Object[]) value;
                for (Object object : objects) {
                    builder.addParameter(key, toParamString(key, object, null));
                }
            } else if (value instanceof Iterable) {
                Iterable<?> iterator = (Iterable<?>) value;
                for (Object object : iterator) {
                    builder.addParameter(key, toParamString(key, object, null));
                }
            } else {
                builder.addParameter(key, toParamString(key, value, null));
            }
        }
    }

    @Override
    public <P> void setPostParams(HttpPost method, Map<String, P> params, List<KeyString> logs) {
        Set<Map.Entry<String, P>> sets = params.entrySet();
        List<NameValuePair> pairs = new ArrayList<>();
        for (Map.Entry<String, P> entry : sets) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if (key == null || value == null) {
                continue;
            }
            if (value instanceof Object[]) {
                Object[] objects = (Object[]) value;
                for (Object object : objects) {
                    pairs.add(new BasicNameValuePair(key, toParamString(key, object, logs)));
                }
            } else if (value instanceof Iterable) {
                Iterable<?> iterator = (Iterable<?>) value;
                for (Object object : iterator) {
                    pairs.add(new BasicNameValuePair(key, toParamString(key, object, logs)));
                }
            } else {
                pairs.add(new BasicNameValuePair(key, toParamString(key, value, logs)));
            }
        }
        HttpEntity entity = new UrlEncodedFormEntity(pairs, charset);
        method.setEntity(entity);
    }

    @Override
    public <P> void setUploadParams(HttpPost method, Map<String, P> params, List<KeyString> logs) {
        Set<Map.Entry<String, P>> sets = params.entrySet();
        MultipartEntityBuilder builder = MultipartEntityBuilder.create();
        builder.setMode(HttpMultipartMode.BROWSER_COMPATIBLE);
        for (Map.Entry<String, P> entry : sets) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if (key == null || value == null) {
                continue;
            }
            if (value instanceof Iterable) {
                Iterable<?> iterator = (Iterable<?>) value;
                for (Object object : iterator) {
                    addParam(builder, key, object, logs);
                }
            } else if (value instanceof Object[]) {
                Object[] values = (Object[]) value;
                for (Object object : values) {
                    addParam(builder, key, object, logs);
                }
            } else {
                addParam(builder, key, value, logs);
            }
        }
        method.setEntity(builder.build());
    }

    protected void addParam(MultipartEntityBuilder builder, String key, Object value, List<KeyString> logs) {
        String string;
        if (value instanceof InputStream) {
            builder.addBinaryBody(key, (InputStream) value);
            string = value.getClass().getSimpleName();
        } else if (value instanceof File) {
            builder.addBinaryBody(key, (File) value);
            string = "File[" + ((File) value).getAbsolutePath() + "]";
        } else if (value instanceof CharSequence) {
            string = value.toString();
            builder.addTextBody(key, string, contentType);
        } else {
            string = JsonTools.toJsonString(value);
            builder.addTextBody(key, string, contentType);
        }
        if (logs != null) {
            logs.add(new KeyString(key, string));
        }
    }

    protected String toParamString(String key, Object value, List<KeyString> logs) {
        String string;
        if (value instanceof File) {
            string = ((File) value).getAbsolutePath();
        } else if (value instanceof CharSequence) {
            string = value.toString();
        } else {
            string = JsonTools.toJsonString(value);
        }
        if (logs != null) {
            logs.add(new KeyString(key, string));
        }
        return string;
    }
}
