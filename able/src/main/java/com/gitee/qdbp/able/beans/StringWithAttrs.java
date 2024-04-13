package com.gitee.qdbp.able.beans;

import java.io.Serializable;
import java.util.ArrayList;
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
    private KeyStrings attrs;

    public StringWithAttrs() {
    }

    public StringWithAttrs(String string) {
        this(string, null);
    }

    public StringWithAttrs(String string, KeyStrings attrs) {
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
    public KeyStrings getAttrs() {
        return attrs;
    }

    /** 属性列表 **/
    public KeyStrings getAttrs(boolean force) {
        if (force && this.attrs == null) {
            this.attrs = new KeyStrings();
        }
        return this.attrs;
    }

    /** 属性列表 **/
    public void setAttrs(KeyStrings attrs) {
        this.attrs = attrs;
    }

    /** 根据字符串构造对象列表 **/
    public static List<StringWithAttrs> ofStrings(List<String> strings) {
        List<StringWithAttrs> list = new ArrayList<>();
        for (String string : strings) {
            list.add(new StringWithAttrs(string, null));
        }
        return list;
    }
}
