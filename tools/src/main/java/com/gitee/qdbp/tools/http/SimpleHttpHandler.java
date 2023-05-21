package com.gitee.qdbp.tools.http;

import org.apache.http.HeaderIterator;
import org.apache.http.client.CookieStore;

public class SimpleHttpHandler extends BaseHttpHandler {

    /** 设置Cookie存储器 **/
    @Override
    public void setCookieStore(CookieStore cookieStore) {
        super.setCookieStore(cookieStore);
    }

    /** 设置是否保持Cookie **/
    public void setKeepCookie(boolean keep) {
        super.setKeepCookie(keep);
    }

    /** 追加header参数 **/
    @Override
    public void addHeader(String name, String value) {
        super.addHeader(name, value);
    }

    /** 删除header参数 **/
    @Override
    public void removeHeader(String name) {
        super.removeHeader(name);
    }

    /** 删除header参数 **/
    @Override
    public void removeHeaders(String... names) {
        super.removeHeaders(names);
    }

    /** 遍历header参数 **/
    @Override
    public HeaderIterator headerIterator() {
        return super.headerIterator();
    }

}
