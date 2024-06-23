package com.gitee.qdbp.tools.excel.model;

import java.io.Serializable;
import java.util.List;
import com.gitee.qdbp.able.beans.Copyable;
import com.gitee.qdbp.tools.excel.XMetadata;
import com.gitee.qdbp.tools.utils.ClassTools;
import com.gitee.qdbp.tools.utils.ConvertTools;

/**
 * 行信息
 *
 * @author zhaohuihua
 * @version 160302
 */
public class RowInfo implements Copyable, Serializable {

    /** 版本序列号 **/
    private static final long serialVersionUID = 1L;

    /** Sheet页签的名称 **/
    private final String sheetName;

    /** 行序号, 从1开始 **/
    private final Integer row;

    /** 所有单元格信息 **/
    private List<CellInfo> cells;

    /** 配置元数据 **/
    private XMetadata metadata;

    public RowInfo(String sheetName, Integer row) {
        this.sheetName = sheetName;
        this.row = row;
    }

    /** 获取Sheet页签的名称 **/
    public String getSheetName() {
        return sheetName;
    }

    /** 获取行序号, 从1开始 **/
    public Integer getRow() {
        return row;
    }

    /** 获取所有单元格信息 **/
    public List<CellInfo> getCells() {
        return cells;
    }

    /** 设置所有单元格信息 **/
    public void setCells(List<CellInfo> cells) {
        this.cells = cells;
    }

    /** 获取配置元数据 **/
    public XMetadata getMetadata() {
        return metadata;
    }

    /** 设置配置元数据 **/
    public void setMetadata(XMetadata metadata) {
        this.metadata = metadata;
    }

    /**
     * 将当前对象字段复制给目标对象
     *
     * @param instance 目标对象
     */
    public void copyTo(RowInfo instance) {

        instance.setCells(ConvertTools.tryCopyObject(this.getCells())); // 所有单元格信息
        instance.setMetadata(ConvertTools.tryCopyObject(this.getMetadata())); // 配置元数据
    }

    /**
     * 将当前对象字段复制为新对象
     *
     * @return 新对象
     */
    @Override
    public RowInfo copy() {
        RowInfo instance = new RowInfo(sheetName, row);
        this.copyTo(instance);
        return instance;
    }

    /**
     * 将当前对象转换为子类对象
     *
     * @param clazz 目标类型
     * @return 目标对象
     */
    public <T extends RowInfo> T to(Class<T> clazz) {
        T instance = ClassTools.newInstance(clazz);
        this.copyTo(instance);
        return instance;
    }
}
