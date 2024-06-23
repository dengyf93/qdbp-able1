package com.gitee.qdbp.tools.excel.model;

import java.util.List;
import com.gitee.qdbp.tools.excel.rule.CellRule;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 列信息
 *
 * @author zhaohuihua
 * @version 190317
 */
public class ColumnInfo extends FieldInfo {

    /** serialVersionUID **/
    private static final long serialVersionUID = 1L;

    /** 标题文本 **/
    private String title;
    /** 转换规则 **/
    private List<CellRule> rules;

    public ColumnInfo() {
    }

    /**
     * 构造函数
     *
     * @param column 列序号, 从1开始
     * @param field 字段名
     * @param title 表头
     * @param required 是否必填
     */
    public ColumnInfo(Integer column, String field, String title, boolean required) {
        super(column, field, required);
        this.title = title;
    }

    /** 获取标题文本 **/
    public String getTitle() {
        return title;
    }

    /** 设置标题文本 **/
    public void setTitle(String title) {
        this.title = title;
    }

    /** 获取转换规则 **/
    public List<CellRule> getRules() {
        return rules;
    }

    /** 设置转换规则 **/
    public void setRules(List<CellRule> rules) {
        this.rules = rules;
    }

    /**
     * 将当前对象字段复制给目标对象
     *
     * @param instance 目标对象
     */
    public void copyTo(FieldInfo instance) {
        super.copyTo(instance);
        if (instance instanceof ColumnInfo) {
            ColumnInfo real = (ColumnInfo) instance;
            real.setTitle(this.getTitle()); // 标题文本
            real.setRules(this.getRules()); // 转换规则
        }
    }

    /**
     * 将当前对象字段复制为新对象
     *
     * @return 新对象
     */
    @Override
    public ColumnInfo copy() {
        ColumnInfo instance = new ColumnInfo();
        this.copyTo(instance);
        return instance;
    }

    @Override
    public String toString() {
        StringBuilder buffer = new StringBuilder();
        if (VerifyTools.isNotBlank(this.getTitle())) {
            buffer.append(this.getTitle()).append(':');
        }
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
