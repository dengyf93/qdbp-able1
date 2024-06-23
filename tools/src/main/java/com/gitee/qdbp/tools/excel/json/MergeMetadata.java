package com.gitee.qdbp.tools.excel.json;

import com.gitee.qdbp.tools.excel.XMetadata;

/**
 * 基础合并参数
 *
 * @author zhaohuihua
 * @version 181101
 */
public class MergeMetadata extends XMetadata {

    /** serialVersionUID **/
    private static final long serialVersionUID = 1L;

    /** Excel文件路径 **/
    private String fileName;
    /** ID字段名 **/
    private String idField;

    /** Excel文件路径 **/
    public String getFileName() {
        return fileName;
    }

    /** Excel文件路径 **/
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    /** ID字段名 **/
    public String getIdField() {
        return idField;
    }

    /** ID字段名 **/
    public void setIdField(String idField) {
        this.idField = idField;
    }

    /**
     * 将当前对象字段复制给目标对象
     *
     * @param instance 目标对象
     */
    public void copyTo(XMetadata instance) {
        super.copyTo(instance);
        if (instance instanceof MergeMetadata) {
            MergeMetadata real = (MergeMetadata) instance;
            real.setFileName(this.getFileName()); // Excel文件路径
            real.setIdField(this.getIdField()); // ID字段名
        }
    }

    /**
     * 将当前对象字段复制为新对象
     *
     * @return 新对象
     */
    @Override
    public MergeMetadata copy() {
        MergeMetadata instance = new MergeMetadata();
        this.copyTo(instance);
        return instance;
    }

}
