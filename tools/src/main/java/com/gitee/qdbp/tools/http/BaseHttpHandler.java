package com.gitee.qdbp.tools.http;

import java.util.HashMap;
import java.util.Map;
import org.apache.http.Header;
import org.apache.http.HeaderIterator;
import org.apache.http.client.CookieStore;
import org.apache.http.impl.client.BasicCookieStore;
import org.apache.http.message.BasicHeader;
import org.apache.http.message.HeaderGroup;
import com.gitee.qdbp.able.result.ResponseMessage;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.JsonTools;
import com.gitee.qdbp.tools.utils.MapTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

public class BaseHttpHandler implements IHttpHandler {

    private CookieStore cookieStore;
    private HeaderGroup headers;

    /** 获取Cookie存储器 **/
    public CookieStore getCookieStore() {
        return cookieStore;
    }

    /** 设置Cookie存储器 **/
    protected void setCookieStore(CookieStore cookieStore) {
        this.cookieStore = cookieStore;
    }

    /** 设置是否保持Cookie **/
    protected void setKeepCookie(boolean keep) {
        if (keep) {
            this.cookieStore = new BasicCookieStore();
        } else {
            this.cookieStore = null;
        }
    }

    /** 追加header参数 **/
    protected void addHeader(String name, String value) {
        if (VerifyTools.isAnyBlank(name, value)) {
            return;
        }
        if (this.headers == null) {
            this.headers = new HeaderGroup();
        }
        this.headers.addHeader(new BasicHeader(name, value));
    }

    /** 追加header参数 **/
    protected void addHeaders(Map<String, ?> headers) {
        for (Map.Entry<String, ?> entry : headers.entrySet()) {
            addHeader(entry.getKey(), ConvertTools.toString(entry.getValue()));
        }
    }

    /** 删除header参数 **/
    protected void removeHeader(String name) {
        if (VerifyTools.isBlank(name)) {
            return;
        }
        if (this.headers == null) {
            return;
        }
        for (HeaderIterator i = this.headers.iterator(); i.hasNext();) {
            Header header = i.nextHeader();
            if (name.equalsIgnoreCase(header.getName())) {
                i.remove();
            }
        }
    }

    /** 删除header参数 **/
    protected void removeHeaders(String... names) {
        if (VerifyTools.isBlank(names)) {
            return;
        }
        if (this.headers == null) {
            return;
        }
        Map<String, ?> maps = new HashMap<>();
        for (String name : names) {
            maps.put(name.toLowerCase(), null);
        }
        for (HeaderIterator i = this.headers.iterator(); i.hasNext();) {
            Header header = i.nextHeader();
            if (maps.containsKey(header.getName().toLowerCase())) {
                i.remove();
            }
        }
    }

    /** 遍历header参数 **/
    protected HeaderIterator headerIterator() {
        if (this.headers == null) {
            return new HeaderGroup().iterator();
        } else {
            return this.headers.iterator();
        }
    }

    /** 获取基础header参数 **/
    @Override
    public Header[] getBaseHeaders() {
        return this.headers == null ? null : this.headers.getAllHeaders();
    }

    /**
     * 填充基础参数, 如填充配置信息在的公共参数/计算摘要等操作
     * 
     * @param hurl 请求地址
     * @param params 业务参数
     * @return 业务参数+基础参数
     */
    public <T> Map<String, Object> fillBaseParams(HttpUrl hurl, Map<String, T> params) {
        Map<String, Object> map = new HashMap<>();
        if (VerifyTools.isNotBlank(params)) {
            map.putAll(params);
        }
        return map;
    }

    /**
     * 解析结果
     * 
     * @param hurl 请求地址
     * @param string 返回报文
     * @return ResponseMessage
     * @throws RemoteServiceException 远程服务异常
     * @throws Exception 解析异常
     */
    public ResponseMessage parseResult(HttpUrl hurl, String string) throws RemoteServiceException, Exception {
        Map<String, Object> json = JsonTools.parseAsMap(string);
        ResponseMessage result = new ResponseMessage();
        result.setCode(MapTools.getString(json, "code"));
        result.setMessage(MapTools.getString(json, "message"));
        result.setBody(json.get("body"));
        result.setExtra(MapTools.getSubMap(json, "extra"));

        if (ResultCode.SUCCESS.name().equals(result.getCode())) {
            return result;
        } else {
            throw new RemoteServiceException(result.getCode(), result.getMessage());
        }
    }
}
