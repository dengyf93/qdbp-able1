package com.gitee.qdbp.able.beans;

import java.io.Serializable;
import java.util.List;

/**
 * 带属性的字符串
 *
 * @author zhaohuihua
 * @version 20220804
 */
public class StringWithAttrs implements Serializable {

    private static final long serialVersionUID = 3186043836380668366L;

    /** 字符串内容 **/
    private String string;
    /** 属性列表 **/
    private List<KeyString> attrs;

    public StringWithAttrs() {
    }

    public StringWithAttrs(String string, List<KeyString> attrs) {
        this.string = string;
        this.attrs = attrs;
    }

    /** 字符串内容 **/
    public String getString() {
        return string;
    }

    /** 字符串内容 **/
    public void setString(String string) {
        this.string = string;
    }

    /** 属性列表 **/
    public List<KeyString> getAttrs() {
        return attrs;
    }

    /** 属性列表 **/
    public void setAttrs(List<KeyString> attrs) {
        this.attrs = attrs;
    }
}
