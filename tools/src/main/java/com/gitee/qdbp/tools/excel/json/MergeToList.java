package com.gitee.qdbp.tools.excel.json;

import com.gitee.qdbp.tools.excel.XMetadata;

/**
 * 一对多合并, 将子数据列表以fieldName指定的字段名合并至主数据
 *
 * @author zhaohuihua
 * @version 181101
 */
public class MergeToList extends MergeMetadata {

    /** serialVersionUID **/
    private static final long serialVersionUID = 1L;

    /** 自身名称 **/
    private String selfName;

    /** 自身名称 **/
    public String getSelfName() {
        return selfName;
    }

    /** 自身名称 **/
    public void setSelfName(String selfName) {
        this.selfName = selfName;
    }

    /**
     * 将当前对象字段复制给目标对象
     *
     * @param instance 目标对象
     */
    public void copyTo(XMetadata instance) {
        super.copyTo(instance);
        if (instance instanceof MergeToList) {
            MergeToList real = (MergeToList) instance;
            real.setSelfName(this.getSelfName());
        }
    }

    /**
     * 将当前对象字段复制为新对象
     *
     * @return 新对象
     */
    @Override
    public MergeToList copy() {
        MergeToList instance = new MergeToList();
        this.copyTo(instance);
        return instance;
    }

}
