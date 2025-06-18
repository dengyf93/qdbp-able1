package com.gitee.qdbp.able.beans;

import java.io.Serializable;

/**
 * 可修改状态
 *
 * @author zhaohuihua
 * @version 20211219
 */
public class ModifyStatus implements Serializable {

    private static final long serialVersionUID = 8126580713634741331L;

    /** 是否可修改 **/
    private boolean modifiable = true;

    /** 构造函数 **/
    public ModifyStatus() {
    }

    /** 构造函数 **/
    public ModifyStatus(boolean modifiable) {
        this.modifiable = modifiable;
    }

    /** 作为全局配置对象使用时, 可调用该方法锁定为不可修改状态 **/
    public void lockToUnmodifiable() {
        this.modifiable = false;
    }

    /** 设置是否可修改 **/
    public void setModifiable(boolean modifiable) {
        this.modifiable = modifiable;
    }

    /** 判断是否可修改 **/
    public boolean isModifiable() {
        return modifiable;
    }

    /** 检查是否可修改 **/
    public void checkModifiable() {
        if (!modifiable) {
            throw new UnsupportedOperationException("unmodifiable");
        }
    }
}
