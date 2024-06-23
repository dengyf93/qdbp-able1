package com.gitee.qdbp.tools.excel.model;

import java.io.Serializable;
import com.gitee.qdbp.able.beans.Copyable;
import com.gitee.qdbp.tools.utils.ClassTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 字段信息
 *
 * @author zhaohuihua
 * @version 160302
 */
public class FieldInfo implements Copyable, Serializable {

    /** 版本序列号 **/
    private static final long serialVersionUID = 1L;

    /** 字段名 **/
    private String field;

    /** 是不是必填字段 **/
    private boolean required;

    /** 列序号, 从1开始 **/
    private Integer column;

    protected FieldInfo() {
    }

    /**
     * 构造函数
     *
     * @param column 列序号, 从1开始
     * @param field 字段名
     * @param required 是否必填
     */
    public FieldInfo(Integer column, String field, boolean required) {
        this.column = column;
        this.field = field;
        this.required = required;
    }

    /** 设置字段名 **/
    public void setField(String field) {
        this.field = field;
    }

    /** 获取字段名 **/
    public String getField() {
        return field;
    }

    /** 设置是不是必填字段 **/
    public void setRequired(boolean required) {
        this.required = required;
    }

    /** 是不是必填字段 **/
    public boolean isRequired() {
        return required;
    }

    /** 设置列序号, 从1开始 **/
    public void setColumn(Integer column) {
        this.column = column;
    }

    /** 获取列序号, 从1开始 **/
    public Integer getColumn() {
        return column;
    }

    /**
     * 将当前对象字段复制给目标对象
     *
     * @param instance 目标对象
     */
    public void copyTo(FieldInfo instance) {
        instance.setField(this.getField()); // 字段名
        instance.setColumn(this.getColumn()); // 列序号
        instance.setRequired(this.isRequired()); // 是否必填
    }

    /**
     * 将当前对象字段复制为新对象
     *
     * @return 新对象
     */
    @Override
    public FieldInfo copy() {
        FieldInfo instance = new FieldInfo();
        this.copyTo(instance);
        return instance;
    }

    /**
     * 将当前对象转换为子类对象
     *
     * @param clazz 目标类型
     * @return 目标对象
     */
    public <T extends FieldInfo> T to(Class<T> clazz) {
        T instance = ClassTools.newInstance(clazz);
        this.copyTo(instance);
        return instance;
    }

    public String toString() {
        if (field == null) {
            return "null";
        } else {
            StringBuilder buffer = new StringBuilder();
            if (VerifyTools.isBlank(this.getField())) {
                buffer.append("{UNKNOWN}");
            } else {
                buffer.append(this.getField());
            }
            if (this.getColumn() != null) {
                buffer.append('[').append(this.getColumn()).append("]");
            }
            if (this.isRequired()) {
                buffer.append("(*)");
            }
            return buffer.toString();
        }
    }
}
