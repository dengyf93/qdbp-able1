package com.gitee.qdbp.able.matches;

import java.util.HashMap;
import java.util.Map;
import com.gitee.qdbp.able.beans.SubString;
import com.gitee.qdbp.able.model.reusable.ExtraBase;
import com.gitee.qdbp.able.model.reusable.ExtraData;

/**
 * 带分组的子字符串对象
 *
 * @author zhaohuihua
 * @version 20220129
 */
public class GroupSubString extends HashMap<String, SubString> implements ExtraBase {

    /** serialVersionUID **/
    private static final long serialVersionUID = 1L;

    private ExtraData extraData;

    /** 匹配项内容[即group(0)] **/
    private String matchContent;
    /** 匹配项在原文本的开始位置 **/
    private int matchStartIndex;
    /** 匹配项在原文本的结束位置 **/
    private int matchEndIndex;

    /** 匹配项内容[即group(0)] **/
    public String getMatchContent() {
        return matchContent;
    }

    /** 匹配项内容[即group(0)] **/
    public void setMatchContent(String matchContent) {
        this.matchContent = matchContent;
    }

    /** 匹配项在原文本的开始位置 **/
    public int getMatchStartIndex() {
        return matchStartIndex;
    }

    /** 匹配项在原文本的开始位置 **/
    public void setMatchStartIndex(int matchStartIndex) {
        this.matchStartIndex = matchStartIndex;
    }

    /** 匹配项在原文本的结束位置 **/
    public int getMatchEndIndex() {
        return matchEndIndex;
    }

    /** 匹配项在原文本的结束位置 **/
    public void setMatchEndIndex(int matchEndIndex) {
        this.matchEndIndex = matchEndIndex;
    }

    public SubString get(Integer key) {
        return super.get(String.valueOf(key));
    }

    /** 获取附加数据 **/
    @Override
    public Map<String, Object> getExtra() {
        return extraData == null ? null : extraData.getExtra();
    }

    /** 设置附加数据 **/
    @Override
    public void setExtra(Map<String, Object> extra) {
        this.extraData = new ExtraData(extra);
    }

    /** 是否存在指定的附加数据 **/
    @Override
    public boolean containsExtra(String key) {
        return extraData != null && extraData.containsExtra(key);
    }

    /** 获取指定的附加数据 **/
    @Override
    public Object getExtra(String key) {
        return extraData == null ? null : extraData.getExtra(key);
    }

    /** 获取指定类型的附加数据 **/
    @Override
    public <T> T getExtra(String key, Class<T> clazz) {
        return extraData == null ? null : extraData.getExtra(key, clazz);
    }

    /** 设置指定的附加数据 **/
    @Override
    public void putExtra(String key, Object value) {
        if (this.extraData == null) {
            this.extraData = new ExtraData();
        }
        this.extraData.putExtra(key, value);
    }

    /** 设置附加信息 **/
    @Override
    public void putExtra(Map<String, ?> extra) {
        if (extra == null || extra.isEmpty()) {
            return;
        }
        if (this.extraData == null) {
            this.extraData = new ExtraData();
        }
        this.extraData.putExtra(extra);
    }

}
