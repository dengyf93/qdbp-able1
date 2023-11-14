package com.gitee.qdbp.able.beans;

import java.io.Serializable;
import com.gitee.qdbp.tools.utils.ConvertTools;

/**
 * 带有过期时间的数据
 *
 * @author zhaohuihua
 * @version 180223
 */
public class VolatileData<T> implements Copyable, Serializable {

    /** serialVersionUID **/
    private static final long serialVersionUID = 1L;

    // 过期时间, null表示永不过期
    private Long expireTime = null;
    private T value;

    public VolatileData() {
    }

    public VolatileData(T value) {
        this.value = value;
    }

    public VolatileData<T> setValue(T value) {
        this.value = value;
        return this;
    }

    public T getValue() {
        return this.value;
    }

    /** 设置过期时间(相对时间) **/
    public VolatileData<T> expire(Long expire) {
        if (expire != null) {
            this.expireTime = System.currentTimeMillis() + expire;
        }
        return this;
    }

    /** 设置过期时间(绝对时间) **/
    public VolatileData<T> setExpireTime(Long expireTime) {
        this.expireTime = expireTime;
        return this;
    }

    /** 获取过期时间(绝对时间) **/
    public Long getExpireTime() {
        return expireTime;
    }

    /** 移除过期时间 **/
    public VolatileData<T> persist() {
        this.expireTime = null;
        return this;
    }

    /** 判断是否已过期 **/
    public boolean expired() {
        return this.expireTime != null && this.expireTime < System.currentTimeMillis();
    }

    @Override
    public VolatileData<T> copy() {
        VolatileData<T> newer = new VolatileData<>();
        newer.value = ConvertTools.tryCopyObject(this.value);
        newer.expireTime = this.expireTime;
        return newer;
    }
}
