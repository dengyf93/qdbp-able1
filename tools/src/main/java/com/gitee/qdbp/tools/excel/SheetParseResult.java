package com.gitee.qdbp.tools.excel;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import com.gitee.qdbp.able.result.IBatchResult;
import com.gitee.qdbp.able.result.IResultMessage;
import com.gitee.qdbp.tools.excel.model.FailedInfo;

/**
 * 解析结果
 *
 * @author zhaohuihua
 * @version 160302
 */
public class SheetParseResult implements IBatchResult<FailedInfo>, Serializable {

    /** 版本序列号 **/
    private static final long serialVersionUID = 1L;

    /** 记录总数 **/
    private Integer total = 0;
    /** 失败列表 **/
    private final List<FailedInfo> failed = new ArrayList<>();

    /** 整行失败 **/
    protected void addFailed(String sheetName, int row, IResultMessage result) {
        failed.add(new FailedInfo(sheetName, row, result));
    }

    /** 具体某一列失败(注意:字段名和字段值都填在field这里, value的值不用于前端显示) **/
    protected void addFailed(String sheetName, int row, String field, Object value, IResultMessage result) {
        failed.add(new FailedInfo(sheetName, row, field, value, result));
    }

    /** 失败列表 **/
    @Override
    public List<FailedInfo> getFailed() {
        return failed;
    }

    /** 增加记录总数 **/
    protected void addTotal(int number) {
        total += number;
    }

    /** 设置记录总数 **/
    protected void setTotal(int total) {
        this.total = total;
    }

    /** 获取记录总数 **/
    @Override
    public Integer getTotal() {
        return total;
    }

}
