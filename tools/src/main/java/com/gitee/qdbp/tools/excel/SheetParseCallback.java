package com.gitee.qdbp.tools.excel;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.Cell;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.result.IResultException;
import com.gitee.qdbp.able.result.IResultMessage;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.tools.excel.model.CellInfo;
import com.gitee.qdbp.tools.excel.model.FieldInfo;
import com.gitee.qdbp.tools.excel.model.RowInfo;
import com.gitee.qdbp.tools.excel.rule.CellRule;
import com.gitee.qdbp.tools.excel.rule.IgnoreIllegalValue;
import com.gitee.qdbp.tools.excel.utils.ExcelTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 解析回调函数
 *
 * @author zhaohuihua
 * @version 160302
 */
public abstract class SheetParseCallback extends SheetParseResult implements Serializable {

    /** 版本序列号 **/
    private static final long serialVersionUID = 1L;

    /** 日志对象 **/
    private final Logger log = LoggerFactory.getLogger(this.getClass());

    /** 整行失败 **/
    @Override
    public void addFailed(String sheetName, int row, IResultMessage result) {
        super.addFailed(sheetName, row, result);
    }

    /** 具体某一列失败(注意:字段名和字段值都填在field这里, value的值不用于前端显示) **/
    @Override
    public void addFailed(String sheetName, int row, String field, Object value, IResultMessage result) {
        super.addFailed(sheetName, row, field, value, result);
    }

    /** 增加记录总数 **/
    @Override
    public void addTotal(int number) {
        super.addTotal(number);
    }

    /** 设置记录总数 **/
    @Override
    public void setTotal(int total) {
        super.setTotal(total);
    }

    /** 具体的业务处理逻辑, 一般是插入数据库之类的持久化操作 **/
    public abstract void callback(Map<String, Object> map, RowInfo row) throws ServiceException;

    /** 读取单元格内容 **/
    public Object getCellValue(Cell cell, FieldInfo fieldInfo) {
        return ExcelTools.getCellValue(cell);
    }

    /** 单元格字段转换, data.put(cellInfo.getField(), cellInfo.getValue()); **/
    public void convert(CellInfo cellInfo, Map<String, Object> data) throws ServiceException {

        List<CellRule> rules = cellInfo.getRules();
        if (rules == null || rules.isEmpty()) {
            // 没有预置的转换规则
            data.put(cellInfo.getField(), convert(cellInfo.getField(), cellInfo.getValue(), data));
        } else {
            // 特殊处理: 判断有没有IgnoreIllegalValue规则
            boolean ignoreIllegalValue = false;
            List<CellRule> actions = new ArrayList<>();
            for (CellRule rule : rules) {
                if (rule instanceof IgnoreIllegalValue) {
                    ignoreIllegalValue = true;
                } else {
                    actions.add(rule);
                }
            }
            // 调用转换规则
            for (CellRule rule : actions) {
                try {
                    Map<String, Object> values = rule.imports(cellInfo);
                    data.put(cellInfo.getField(), cellInfo.getValue());
                    if (VerifyTools.isNotBlank(values)) {
                        data.putAll(values);
                    }
                } catch (Exception e) {
                    if (!ignoreIllegalValue) {
                        String details = ExcelTools.newConvertErrorMessage(cellInfo, rule);
                        if (e instanceof IResultException) {
                            throw new ServiceException((IResultException) e).setDetails(details);
                        } else {
                            throw new ServiceException(ResultCode.PARAMETER_VALUE_ERROR).setDetails(details);
                        }
                    } else {
                        cellInfo.setValue(null);
                        if (log.isWarnEnabled()) {
                            String msg = ExcelTools.newConvertErrorMessage(cellInfo, rule);
                            log.warn(msg + ", " + e.getMessage());
                        }
                    }
                }
            }
        }

    }

    /** 单元格字段转换, 如果转换失败则直接抛异常 **/
    protected Object convert(String key, Object value, Map<String, Object> map) throws ServiceException {
        return value;
    }
}
