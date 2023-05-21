package com.gitee.qdbp.tools.excel;

import java.io.Serializable;
import java.util.List;
import com.gitee.qdbp.able.result.IBatchResult;
import com.gitee.qdbp.tools.excel.model.FailedInfo;

/**
 * 导入结果
 *
 * @author zhaohuihua
 * @version 160302
 */
public class ImportResult<T> implements IBatchResult<FailedInfo>, Serializable {

    /** 版本序列号 **/
    private static final long serialVersionUID = 1L;

    /** 导入成功的内容(成功列表) **/
    private final List<T> contents;
    /** 导入实际结果 **/
    private final SheetParseResult callback;

    protected ImportResult(List<T> contents, SheetParseResult callback) {
        this.contents = contents;
        this.callback = callback;
    }

    /** 获取记录总数 **/
    @Override
    public Integer getTotal() {
        return callback.getTotal();
    }

    /** 导入成功的内容(成功列表) **/
    public List<T> getContents() {
        return contents;
    }

    /** 失败列表 **/
    @Override
    public List<FailedInfo> getFailed() {
        return callback.getFailed();
    }

}
