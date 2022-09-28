package com.gitee.qdbp.tools.http;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.util.TypeUtils;
import com.gitee.qdbp.able.beans.KeyString;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.result.ResponseMessage;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.tools.utils.VerifyTools;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.HttpMessage;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.ParseException;
import org.apache.http.StatusLine;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * HTTP请求工具类<pre>
    // 以form方式提交参数: x=11&y=22&z=33
    HttpTools.form.post("http://127.0.0.1/api/xxx", map);
    // 以json方式提交参数: {x:11,y:22,z:33}
    HttpTools.json.post("http://127.0.0.1/api/xxx", map);

    // 设置Header示例
    SimpleHttpHandler httpHandler = new SimpleHttpHandler();
    httpHandler.addHeader("token", "xxx-token");
    httpHandler.setKeepCookie(true);
    HttpTools http = new HttpJsonImpl(httpHandler);
    System.out.println(http.post("http://www.xxx.com/api/xxx"));

    // 自定义超时时间示例
    RequestConfig config = RequestConfig.custom() // 自定义配置
            .setConnectionRequestTimeout(1000) // 从连接池获取连接的超时时间
            .setConnectTimeout(2 * 1000) // 客户端和服务器建立连接的超时时间
            .setSocketTimeout(10 * 1000) // 客户端从服务器读取数据的超时时间
            .build();
    HttpTools http = new HttpFormImpl(config);
 * </pre>
 * 
 * @author zhaohuihua
 */
public class HttpTools {

    private static final Logger log = LoggerFactory.getLogger(HttpTools.class);

    /** 以form方式提交参数: x=11&y=22&z=33, request的ContentType=application/x-www-form-urlencoded **/
    public static final HttpTools form = new HttpTools(new ParamSetterForForm(StandardCharsets.UTF_8));
    /** 以json方式提交参数: {x:11,y:22,z:33}, request的ContentType=application/json, 服务端以@RequestBody接收 **/
    public static final HttpTools json = new HttpTools(new ParamSetterForJson());

    protected final RequestConfig requestConfig;
    protected final IHttpHandler httpHandler;
    protected final IParamSetter paramSetter;
    protected final Charset responseCharset;

    protected static RequestConfig newRequestConfig() {
        return RequestConfig.custom() // 自定义配置
                .setConnectionRequestTimeout(1000) // 从连接池获取连接的超时时间
                .setConnectTimeout(2 * 1000) // 客户端和服务器建立连接的超时时间
                .setSocketTimeout(10 * 1000) // 客户端从服务器读取数据的超时时间
                .build();
    }

    public HttpTools() {
        this(new BaseHttpHandler(), null, newRequestConfig());
    }

    protected HttpTools(IParamSetter paramSetter) {
        this(new BaseHttpHandler(), paramSetter, newRequestConfig());
    }

    public HttpTools(IHttpHandler httpHandler) {
        this(httpHandler, null, newRequestConfig());
    }

    public HttpTools(RequestConfig requestConfig) {
        this(new BaseHttpHandler(), null, requestConfig);
    }

    public HttpTools(IHttpHandler httpHandler, IParamSetter paramSetter, RequestConfig requestConfig) {
        this(StandardCharsets.UTF_8, httpHandler, paramSetter, requestConfig);
    }

    public HttpTools(Charset responseCharset, IHttpHandler httpHandler, IParamSetter paramSetter, RequestConfig requestConfig) {
        this.responseCharset = responseCharset;
        this.httpHandler = httpHandler;
        this.paramSetter = paramSetter;
        this.requestConfig = requestConfig;
    }

    /**
     * 执行远程请求
     *
     * @param hurl 请求地址和请求方法
     * @return 响应结果
     * @throws HttpException 处理失败
     */
    public ResponseMessage execute(HttpUrl hurl) throws HttpException {
        return execute(hurl, null);
    }

    /**
     * 执行远程请求
     *
     * @param hurl 请求地址和请求方法
     * @param params 请求参数
     * @return 响应结果
     * @throws HttpException 处理失败
     */
    public <P> ResponseMessage execute(HttpUrl hurl, Map<String, P> params) throws HttpException {

        Map<String, Object> map = fillBaseParams(hurl, params);
        String string;
        if (hurl.getMethod() == HttpMethod.POST) {
            string = post(hurl.getUrl(), map);
        } else {
            string = get(hurl.getUrl(), map);
        }

        if (VerifyTools.isBlank(string)) {
            ResultCode rc = ResultCode.REMOTE_SERVICE_ERROR;
            throw new RemoteServiceException(rc.getCode(), rc.getMessage());
        }

        ResponseMessage result;
        try {
            result = parseResult(hurl, string);
        } catch (RemoteServiceException e) {
            throw e;
        } catch (Exception e) {
            throw new ResultParseException("Http request success, but JSON.parseObject error. " + hurl, e);
        }

        return result;
    }

    /**
     * 执行远程请求并返回指定对象
     *
     * @param hurl 请求地址和请求方法
     * @param type 结果类型
     * @return 响应结果对象
     * @throws HttpException 处理失败
     */
    public <T> T query(HttpUrl hurl, Class<T> type) throws HttpException {
        return query(hurl, null, type);
    }

    /**
     * 执行远程请求并返回指定对象
     *
     * @param hurl 请求地址和请求方法
     * @param params 请求参数
     * @param type 结果类型
     * @return 响应结果对象
     * @throws HttpException 处理失败
     */
    public <T, P> T query(HttpUrl hurl, Map<String, P> params, Class<T> type) throws HttpException {
        ResponseMessage result = this.execute(hurl, params);

        Object body = result.getBody();

        if (VerifyTools.isBlank(body)) {
            return null;
        }

        try {
            return TypeUtils.castToJavaBean(body, type);
        } catch (Exception e) {
            throw new ResultParseException("Http request success, but TypeUtils.castToJavaBean error. " + hurl, e);
        }
    }

    /**
     * 执行远程请求并返回对象列表
     *
     * @param hurl 请求地址和请求方法
     * @param type 结果类型
     * @return 对象列表
     * @throws HttpException 处理失败
     */
    public <T> List<T> list(HttpUrl hurl, Class<T> type) throws HttpException {
        return list(hurl, null, type);
    }

    /**
     * 执行远程请求并返回对象列表
     *
     * @param hurl 请求地址和请求方法
     * @param params 请求参数
     * @param type 结果类型
     * @return 对象列表
     * @throws HttpException 处理失败
     */
    public <T> List<T> list(HttpUrl hurl, Map<String, Object> params, Class<T> type) throws HttpException {
        ResponseMessage result = this.execute(hurl, params);

        Object body = result.getBody();

        if (VerifyTools.isBlank(body)) {
            return null;
        }

        if (body instanceof String) {
            try {
                return JSON.parseArray((String) body, type);
            } catch (Exception e) {
                throw new ResultParseException("Http request success, but JSON.parseArray error. " + hurl, e);
            }
        }

        List<Object> objects = new ArrayList<>();
        if (body.getClass().isArray()) {
            Object[] array = (Object[]) body;
            objects.addAll(Arrays.asList(array));
        } else if (body instanceof List) {
            objects.addAll((List<?>) body);
        } else if (body instanceof Iterable) {
            Iterable<?> iterable = (Iterable<?>) body;
            for (Object item : iterable) {
                objects.add(item);
            }
        } else {
            throw new ResultParseException("Object can't convert to List. " + hurl);
        }

        List<T> results = new ArrayList<>();
        for (Object item : objects) {
            try {
                results.add(TypeUtils.castToJavaBean(item, type));
            } catch (Exception e) {
                throw new ResultParseException("Http request success, but TypeUtils.castToJavaBean error. " + hurl, e);
            }
        }

        return results;
    }

    protected ResponseMessage parseResult(HttpUrl hurl, String string) throws Exception {
        return httpHandler.parseResult(hurl, string);
    }

    /**
     * 填充基础参数, 如填充配置信息在的公共参数/计算摘要等操作
     * 
     * @param hurl 请求地址
     * @param params 业务参数
     * @return 业务参数+基础参数
     */
    protected <P> Map<String, Object> fillBaseParams(HttpUrl hurl, Map<String, P> params) {
        return httpHandler.fillBaseParams(hurl, params);
    }

    /**
     * 发送GET请求<br>
     * 注意, 这里的请求参数和响应报文都没有经过HttpHandler处理!
     *
     * @param url 请求地址
     * @return 响应字符串
     * @throws ServiceException 失败失败
     */
    public String get(String url) throws HttpException {
        return get(url, null);
    }

    /**
     * 发送POST请求<br>
     * 注意, 这里的请求参数和响应报文都没有经过HttpHandler处理!
     *
     * @param url 请求地址
     * @return 响应字符串
     * @throws ServiceException 失败失败
     */
    public String post(String url) throws HttpException {
        return post(url, null);
    }

    /**
     * 发送GET请求<br>
     * 注意, 这里的请求参数和响应报文都没有经过HttpHandler处理!
     *
     * @param url 请求地址
     * @param params 请求参数
     * @return 响应字符串
     * @throws ServiceException 失败失败
     */
    public <P> String get(String url, Map<String, P> params) throws HttpException {

        List<KeyString> logs = new ArrayList<>();
        URI uri;
        try {
            URIBuilder builder = new URIBuilder(url);
            if (params != null && !params.isEmpty()) {
                setGetParams(builder, params, logs);
            }
            uri = builder.build();
        } catch (URISyntaxException e) {
            throw new HttpException("Http request parameter error, GET " + url, e);
        }

        // 创建HttpClientBuilder
        HttpClientBuilder builder = HttpClientBuilder.create();
        if (httpHandler.getCookieStore() != null) {
            builder.setDefaultCookieStore(httpHandler.getCookieStore());
        }
        // HttpClient
        try (CloseableHttpClient client = builder.build()) {
            HttpGet get = new HttpGet(uri);
            if (requestConfig != null) {
                get.setConfig(requestConfig);
            }

            onBeforeExecute(get); // 发送请求前设置header参数等操作
            try (CloseableHttpResponse response = client.execute(get)) {
                onAfterExecute(get, response); // 发送请求后的操作
                String string = responseToString(response);

                StatusLine status = response.getStatusLine();
                int code = status.getStatusCode();

                if (code != HttpStatus.SC_OK) {
                    if (log.isWarnEnabled()) {
                        String fmt = "Http response status code is {}.\n\t{}\n\t{}\n\t{}";
                        log.warn(fmt, code, url, toParamString(logs), string);
                    }
                    throw new RemoteExecuteException("Http response status code is " + code + ", GET " + url);
                } else if (log.isTraceEnabled()) {
                    String fmt = "Http response status code is {}.\n\t{}\n\t{}\n\t{}";
                    log.trace(fmt, code, url, toParamString(logs), string);
                }
                return string;
            }
        } catch (IOException e) {
            throw new RemoteExecuteException("Http request error, GET " + url, e);
        }
    }

    /**
     * 发送POST请求<br>
     * 注意, 这里的请求参数和响应报文都没有经过HttpHandler处理!
     *
     * @param url 请求地址
     * @param params 请求参数
     * @return 响应字符串
     * @throws ServiceException 失败失败
     */
    public <P> String post(String url, Map<String, P> params) throws HttpException {
        // 创建HttpClientBuilder
        HttpClientBuilder builder = HttpClientBuilder.create();
        if (httpHandler.getCookieStore() != null) {
            builder.setDefaultCookieStore(httpHandler.getCookieStore());
        }
        // HttpClient
        try (CloseableHttpClient client = builder.build()) {
            HttpPost post = new HttpPost(url);
            if (requestConfig != null) {
                post.setConfig(requestConfig);
            }
            List<KeyString> logs = new ArrayList<>();
            if (params != null && !params.isEmpty()) {
                setPostParams(post, params, logs);
            }

            onBeforeExecute(post); // 发送请求前设置header参数等操作
            return onPostHandle(client, post, url, logs);
        } catch (IOException e) {
            throw new RemoteExecuteException("Http request error, POST " + url, e);
        }
    }

    /**
     * 文件上传<br>
     * 注意, 这里的请求参数和响应报文都没有经过HttpHandler处理!
     *
     * @param url 请求地址
     * @param params 请求参数
     * @return 响应字符串
     * @throws ServiceException 处理失败
     */
    public <P> String upload(String url, Map<String, P> params) throws HttpException {
        // 创建HttpClientBuilder
        HttpClientBuilder builder = HttpClientBuilder.create();
        if (httpHandler.getCookieStore() != null) {
            builder.setDefaultCookieStore(httpHandler.getCookieStore());
        }
        // HttpClient
        try (CloseableHttpClient client = builder.build()) {
            HttpPost post = new HttpPost(url);
            if (requestConfig != null) {
                post.setConfig(requestConfig);
            }
            List<KeyString> logs = new ArrayList<>();
            if (params != null && !params.isEmpty()) {
                setUploadParams(post, params, logs);
            }

            onBeforeExecute(post); // 发送请求前设置header参数等操作
            return onPostHandle(client, post, url, logs);
        } catch (IOException e) {
            throw new RemoteExecuteException("Http upload error, POST " + url, e);
        }
    }

    private String onPostHandle(CloseableHttpClient client, HttpPost post, String url, List<KeyString> logs) throws IOException, RemoteExecuteException {
        try (CloseableHttpResponse response = client.execute(post)) {
            onAfterExecute(post, response); // 发送请求后的操作
            String string = responseToString(response);

            StatusLine status = response.getStatusLine();
            int code = status.getStatusCode();

            if (code != HttpStatus.SC_OK) {
                if (log.isWarnEnabled()) {
                    String fmt = "Http response status code is {}.\n\t{}\n\t{}\n\t{}";
                    log.warn(fmt, code, url, toParamString(logs), string);
                }
                throw new RemoteExecuteException("Http response status code is " + code + ", POST " + url);
            } else if (log.isTraceEnabled()) {
                String fmt = "Http response status code is {}.\n\t{}\n\t{}\n\t{}";
                log.trace(fmt, code, url, toParamString(logs), string);
            }
            return string;
        }
    }

    /**
     * 文件上传
     *
     * @param hurl 请求地址和请求方法
     * @param params 请求参数
     * @return 响应结果
     * @throws HttpException 处理失败
     */
    public <P> ResponseMessage upload(HttpUrl hurl, Map<String, P> params) throws HttpException {

        if (hurl.getMethod() != HttpMethod.POST) {
            throw new IllegalArgumentException("File upload request method must be POST. " + hurl);
        }

        Map<String, Object> map = fillBaseParams(hurl, params);
        String string = upload(hurl.getUrl(), map);

        if (VerifyTools.isBlank(string)) {
            ResultCode rc = ResultCode.REMOTE_SERVICE_ERROR;
            throw new RemoteServiceException(rc.getCode(), rc.getMessage());
        }

        ResponseMessage result;
        try {
            result = parseResult(hurl, string);
        } catch (Exception e) {
            throw new ResultParseException("Http request success, but JSON.parseObject error. " + hurl, e);
        }

        return result;
    }

    /**
     * 设置GET参数
     *
     * @param builder URIBuilder
     * @param params 参数
     * @param logs 日志收集容器
     */
    protected <P> void setGetParams(URIBuilder builder, Map<String, P> params, List<KeyString> logs) {
        paramSetter.setGetParams(builder, params, logs);
    }

    /**
     * 设置POST参数
     *
     * @param method HttpPost
     * @param params 参数
     * @param logs 日志收集容器
     */
    protected <P> void setPostParams(HttpPost method, Map<String, P> params, List<KeyString> logs) {
        paramSetter.setPostParams(method, params, logs);
    }

    /**
     * 设置文件上传参数<br>
     * 这种方式提交的参数, Filter无法获取到, 只有通过Controller才能获取到, 因为是以二进制流的方式提交的
     *
     * @param method HttpPost
     * @param params 参数
     * @param logs 日志收集容器
     */
    protected <P> void setUploadParams(HttpPost method, Map<String, P> params, List<KeyString> logs) {
        paramSetter.setUploadParams(method, params, logs);
    }

    protected String toParamString(List<KeyString> logs) {
        if (VerifyTools.isBlank(logs)) {
            return null;
        }
        if (logs.size() == 1 && logs.get(0).getKey() == null) {
            Object value = logs.get(0).getValue();
            return value == null ? null : value.toString();
        }

        StringBuilder buffer = new StringBuilder();
        for (KeyString i : logs) {
            if (buffer.length() > 0) {
                buffer.append("&");
            }
            buffer.append(i.getKey()).append("=").append(i.getValue());
        }
        return buffer.toString();
    }

    /** 发送请求前设置header参数等操作 **/
    protected void onBeforeExecute(HttpMessage hm) {
        Header[] baseHeaders = httpHandler.getBaseHeaders();
        if (VerifyTools.isNotBlank(baseHeaders)) {
            hm.setHeaders(baseHeaders);
        }
    }

    /** 发送请求后的操作 **/
    protected void onAfterExecute(HttpMessage hm, HttpResponse resp) {
    }

    /** 获取响应文本 **/
    protected String responseToString(HttpResponse resp) throws ParseException, IOException {
        HttpEntity entity = resp.getEntity();
        return EntityUtils.toString(entity, responseCharset);
    }


    /**
     * 以application/json的方式提交请求参数
     *
     * @author zhaohuihua
     * @version 160224
     */
    public static class HttpJsonImpl extends HttpTools {

        public HttpJsonImpl() {
            this(StandardCharsets.UTF_8, new BaseHttpHandler(), newRequestConfig());
        }

        public HttpJsonImpl(IHttpHandler httpHandler) {
            this(StandardCharsets.UTF_8, httpHandler, newRequestConfig());
        }

        public HttpJsonImpl(RequestConfig requestConfig) {
            this(StandardCharsets.UTF_8, new BaseHttpHandler(), requestConfig);
        }

        public HttpJsonImpl(IHttpHandler httpHandler, RequestConfig requestConfig) {
            this(StandardCharsets.UTF_8, httpHandler, requestConfig);
        }

        public HttpJsonImpl(Charset responseCharset, IHttpHandler httpHandler, RequestConfig requestConfig) {
            super(responseCharset, httpHandler, new ParamSetterForJson(), requestConfig);
        }
    }

    /**
     * 以application/x-www-form-urlencoded的方式提交请求参数
     *
     * @author zhaohuihua
     * @version 160224
     */
    public static class HttpFormImpl extends HttpTools {

        public HttpFormImpl() {
            this(StandardCharsets.UTF_8, StandardCharsets.UTF_8, new BaseHttpHandler(), newRequestConfig());
        }

        public HttpFormImpl(IHttpHandler httpHandler) {
            this(StandardCharsets.UTF_8, StandardCharsets.UTF_8, httpHandler, newRequestConfig());
        }

        public HttpFormImpl(RequestConfig requestConfig) {
            this(StandardCharsets.UTF_8, StandardCharsets.UTF_8, new BaseHttpHandler(), requestConfig);
        }

        public HttpFormImpl(IHttpHandler httpHandler, RequestConfig requestConfig) {
            this(StandardCharsets.UTF_8, StandardCharsets.UTF_8, httpHandler, requestConfig);
        }

        public HttpFormImpl(Charset requestCharset, Charset responseCharset, IHttpHandler httpHandler, RequestConfig requestConfig) {
            super(responseCharset, httpHandler, new ParamSetterForForm(requestCharset), requestConfig);
        }
    }
}
