package com.gitee.qdbp.tools.excel.utils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Row.MissingCellPolicy;
import org.apache.poi.ss.usermodel.Sheet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.tools.excel.SheetFillCallback;
import com.gitee.qdbp.tools.excel.SheetParseCallback;
import com.gitee.qdbp.tools.excel.XMetadata;
import com.gitee.qdbp.tools.excel.condition.IndexRangeCondition;
import com.gitee.qdbp.tools.excel.model.CellInfo;
import com.gitee.qdbp.tools.excel.model.ColumnInfo;
import com.gitee.qdbp.tools.excel.model.FieldInfo;
import com.gitee.qdbp.tools.excel.model.RowInfo;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * Excel处理类
 *
 * @author zhaohuihua
 * @version 170929
 */
public class ExcelHelper {

    /** 静态工具类私有构造方法 **/
    private ExcelHelper() {
    }

    private static final Logger log = LoggerFactory.getLogger(ExcelHelper.class);

    public static void parse(Sheet sheet, XMetadata metadata, SheetParseCallback cb) {

        // 是否自动跳过顶部的描述行
        // 跳过规则为空行和skipRowWhen
        if (metadata.isAutoSkipTopRows()) {
            metadata = doAutoSkipTopRows(sheet, metadata);
        }

        String sheetName = sheet.getSheetName();
        List<FieldInfo> fieldInfos = metadata.getFieldInfos();
        if (fieldInfos == null && metadata.getFieldRows() != null) {
            fieldInfos = MetadataTools.parseFieldInfoByRows(
                    sheet, metadata.getFieldRows(), metadata.getFieldSeparator());
            if (fieldInfos.isEmpty()) {
                log.warn("Sheet[{}], Field list is empty, fieldRows={}", sheetName, metadata.getFieldRows());
            }
        }

        // 读取标题信息, 生成列数据
        List<ColumnInfo> columnInfos = MetadataTools.parseHeaders(
                sheet, metadata.getHeaderRows(), metadata.getHeaderSeparator(), fieldInfos);

        int skipRows = metadata.getSkipRows();
        int totalSize = ExcelTools.getTotalRowsOfSheet(sheet);
        for (int i = skipRows; i <= totalSize; i++) {
            if (metadata.isHeaderRow(i) || metadata.isFieldRow(i)) {
                // 是表头则跳过
                // 导入时每个excel的页脚位置有可能不一样, 所以导入不能指定页脚行, 只能设置skip.row.when
                continue;
            }
            Row row = sheet.getRow(i);
            if (row == null) {
                continue;
            }
            if (metadata.isSkipRow(row)) {
                log.trace("Sheet[{}], skip row, row={}", sheetName, i + 1);
                continue;
            }
            try {
                parse(sheetName, row, i + 1, columnInfos, metadata, cb);
            } catch (ServiceException e) {
                cb.addFailed(sheetName, i + 1, e.getDetails(), null, e);
                log.error("Sheet[{}], excel parse error, {}", sheetName, e.getMessage());
            } catch (NumberFormatException e) {
                cb.addFailed(sheetName, i + 1, ResultCode.PARAMETER_FORMAT_ERROR);
            } catch (IllegalArgumentException e) {
                cb.addFailed(sheetName, i + 1, ResultCode.PARAMETER_FORMAT_ERROR);
            } catch (Throwable e) {
                cb.addFailed(sheetName, i + 1, ResultCode.SERVER_INNER_ERROR);
                log.error("Sheet[{}], excel parse error.", sheetName, e);
            }
        }
    }

    /** 1.先读取整行数据, 2.将数据值填入cellInfo.value, 3.调用规则将值转换后填入data **/
    private static void parse(String sheetName, Row row, int rowIndex, List<ColumnInfo> columnInfos, XMetadata metadata,
            SheetParseCallback cb) throws ServiceException {
        // 读取Excel整行数据
        Map<String, Object> map = new HashMap<>();
        int size = Math.max(columnInfos.size(), ExcelTools.getTotalColumnsOfRow(row));
        for (int ci = 0; ci < size; ci++) {
            FieldInfo fieldInfo = ci < columnInfos.size() ? columnInfos.get(ci) : null;
            if (fieldInfo == null) {
                fieldInfo = createHeadlessColumnInfo(columnInfos, ci);
            }
            Cell cell = row.getCell(ci);

            Object value = cb.getCellValue(cell, fieldInfo);

            if (VerifyTools.isNotBlank(value)) {
                map.put(fieldInfo.getField(), value);
            }
        }

        // 如果整行为空, 直接返回
        if (map.isEmpty()) {
            return;
        }

        cb.addTotal(1); // 总行数加1

        // 生成单元格信息
        Map<String, Object> data = new HashMap<>();
        // Sheet名称填充至指定字段
        if (VerifyTools.isNotBlank(metadata.getSheetNameFillTo())) {
            if (!isIgnoreSheetName(sheetName)) {
                data.put(metadata.getSheetNameFillTo(), sheetName);
            }
        }
        // 行序号填充至哪个字段
        if (VerifyTools.isNotBlank(metadata.getRowIndexFillTo())) {
            data.put(metadata.getRowIndexFillTo(), rowIndex);
        }
        // 生成CellInfo列表
        List<CellInfo> cellInfos = newCellInfos(columnInfos, metadata);
        for (CellInfo info : cellInfos) {
            if (info == null) {
                continue;
            }
            Object original = map.get(info.getField());
            // 填充行号和value
            fillCellInfo(cellInfos, rowIndex, map);
            try {
                // 调用转换规则
                cb.convert(info, data);
            } catch (ServiceException e) {
                String title = info.getTitle();
                // 拼接单元格的值, 如[D3]100Kg
                StringBuilder text = new StringBuilder();
                if (info.getColumn() != null) {
                    String columnIndex = ExcelTools.columnIndexToName(info.getColumn());
                    text.append('[').append(columnIndex).append(info.getRow()).append(']');
                }
                if (VerifyTools.isNotBlank(original)) {
                    // 不知道怎么取Excel单元格的原始文本, 因此日期,时间就不好提示了
                    if (original instanceof String || original instanceof Boolean || original instanceof Number) {
                        text.append(StringTools.ellipsis(original.toString(), 30));
                    }
                }
                cb.addFailed(sheetName, rowIndex, title, text.toString(), e);
                return;
            }
            { // 检查必填字段
                Object value = info.getValue();
                if (metadata.isValidRequired() && info.isRequired() && VerifyTools.isBlank(value)) {
                    String title = info.getTitle();
                    StringBuilder text = new StringBuilder();
                    if (info.getColumn() != null) {
                        String columnIndex = ExcelTools.columnIndexToName(info.getColumn());
                        text.append('[').append(columnIndex).append(info.getRow()).append(']');
                    }
                    cb.addFailed(sheetName, rowIndex, title, text.toString(), ResultCode.PARAMETER_IS_REQUIRED);
                    return;
                }
            }
        }

        // 字段复制合并
        if (VerifyTools.isNotBlank(metadata.getCopyConcatFields())) {
            ExcelTools.copyConcat(data, metadata.getCopyConcatFields());
        }

        // 回调具体的业务处理方法
        RowInfo rowInfo = new RowInfo(sheetName, rowIndex);
        rowInfo.setCells(cellInfos);
        rowInfo.setMetadata(metadata);
        cb.callback(data, rowInfo);
    }

    /** 创建无标题的列对象 **/
    private static ColumnInfo createHeadlessColumnInfo(List<ColumnInfo> columnInfos, int ci) {
        int columnIndex = ci + 1;
        String columnName = ExcelTools.columnIndexToName(columnIndex);
        ColumnInfo columnInfo = new ColumnInfo(columnIndex, columnName, null, false);
        if (ci < columnInfos.size()) {
            columnInfos.set(ci, columnInfo);
        } else {
            for (int cj = columnInfos.size(); cj < ci; cj++) {
                columnInfos.add(null);
            }
            columnInfos.add(columnInfo);
        }
        return columnInfo;
    }

    /** 自动跳过顶部的描述行 (跳过规则为空行和skipRowWhen) **/
    private static XMetadata doAutoSkipTopRows(Sheet sheet, XMetadata metadata) {
        int skipRows = metadata.getSkipRows();
        int totalSize = ExcelTools.getTotalRowsOfSheet(sheet);
        // 跳过最前面几行
        int skipped = 0;
        for (int i = skipRows; i <= totalSize; i++) {
            Row row = sheet.getRow(i);
            if (row == null || ExcelTools.isEmptyRow(row)) {
                skipped++;
                continue;
            }
            if (metadata.isSkipRow(row)) {
                skipped++;
                log.trace("Sheet[{}], skip row, row={}", sheet.getSheetName(), i + 1);
                continue;
            }
            break;
        }
        if (skipped <= 0) {
            return metadata;
        }
        // 跳过了几行, fieldRows/headerRows/footerRows中的数字就要加几
        // skipped是基于sheet的, 而不是全局的, 因此需要复制副本
        XMetadata newer = metadata.copy();
        newer.setSkipRows(skipRows + skipped);
        if (newer.getFieldRows() != null) {
            newer.getFieldRows().increment(skipped);
        }
        if (newer.getHeaderRows() != null) {
            newer.getHeaderRows().increment(skipped);
        }
        if (newer.getFooterRows() != null) {
            newer.getFooterRows().increment(skipped);
        }
        return newer;
    }

    private static boolean isIgnoreSheetName(String string) {
        if (string.startsWith("Sheet") || string.startsWith("sheet")) {
            String suffix = string.substring(5).trim();
            if (suffix.length() == 0 || StringTools.isDigit(suffix)) {
                return true;
            }
        }
        return false;
    }

    public static void fill(List<?> list, Sheet sheet, XMetadata metadata, SheetFillCallback cb) {

        String sheetName = sheet.getSheetName();
        List<FieldInfo> fieldInfos = metadata.getFieldInfos();
        if (fieldInfos == null && metadata.getFieldRows() != null) {
            fieldInfos = MetadataTools.parseFieldInfoByRows(
                    sheet, metadata.getFieldRows(), metadata.getFieldSeparator());
            if (fieldInfos.isEmpty()) {
                log.warn("Sheet[{}], Field list is empty, fieldRows={}", sheetName, metadata.getFieldRows());
            }
        }

        // 读取标题信息, 生成单元格数据
        List<ColumnInfo> columnInfos = MetadataTools.parseHeaders(
                sheet, metadata.getHeaderRows(), metadata.getHeaderSeparator(), fieldInfos);

        int begin = metadata.getSkipRows();
        // 从第一行复制样式
        Row first = sheet.getRow(begin);

        // 如果配置了页脚, 需要插入行将页脚移到数据行之后
        IndexRangeCondition footerRows = metadata.getFooterRows();
        if (footerRows != null) {
            if (footerRows.getMin() < begin + 1) {
                // 页脚不能小于开始行+1, 也就是说表头与页脚之间最少要有一行
                String m = "Sheet[{}], Footer must be greater than begin row + 1. FooterMinRow={}, BeginRow={}.";
                log.warn(m, sheetName, footerRows.getMin() + 1, begin + 1);
            } else {
                int footerMin = Math.max(footerRows.getMin(), begin + 1);
                // 计算需要插入多少行, = 需要多少行 - (footer至begin之间已有多少行)
                int insert = list.size() - (footerMin - begin);
                if (insert > 0) {
                    // shiftRows会自动处理公式中引用的单元格
                    // 将页脚往下移
                    sheet.shiftRows(begin + 1, footerRows.getMax(), insert, true, false);
                }
            }
        }
        // 生成单元格信息, 重复利用, 每次循环更新rowIndex和value
        List<CellInfo> cellInfos = newCellInfos(columnInfos, metadata);
        for (int i = 0; i < list.size(); i++) {
            int rowIndex = i + begin + 1;
            Row row = getOrCreateRow(sheet, i + begin);

            Map<String, Object> map = cb.toMap(list.get(i));
            // 填充rowIndex和value
            fillCellInfo(cellInfos, rowIndex, map);

            RowInfo rowInfo;
            { // RowInfo
                rowInfo = new RowInfo(sheet.getSheetName(), rowIndex);
                rowInfo.setCells(cellInfos);
                rowInfo.setMetadata(metadata);
            }

            if (!cb.onRowStart(row, rowInfo, map)) {
                continue;
            }

            // 从第一行复制样式, i > 0 是因为第一行不用复制
            if (i > 0 && first != null) {
                ExcelTools.copyRow(first, row, true);
            }

            Map<String, Object> data = new HashMap<>();
            for (CellInfo info : cellInfos) {
                if (info == null || info.getColumn() == null) {
                    continue;
                }
                Cell cell = row.getCell(info.getColumn() - 1, MissingCellPolicy.CREATE_NULL_AS_BLANK);
                // 设置值
                setValue(cell, info, data, cb);
            }

            if (!cb.onRowFinished(row, rowInfo, data)) {
                break;
            }
        }

    }

    private static Row getOrCreateRow(Sheet sheet, int index) {
        Row row = sheet.getRow(index);
        return row != null ? row : sheet.createRow(index);
    }

    private static void setValue(Cell cell, CellInfo cellInfo, Map<String, Object> data, SheetFillCallback cb) {

        try {
            // 调用转换规则
            cb.convert(cellInfo, data);
        } catch (ServiceException ignore) {
            // 转换失败则输出原内容
        }

        String field = cellInfo.getField();
        Object value = data.get(field);
        cb.setCellValue(cell, value, data);
    }

    private static List<CellInfo> newCellInfos(List<ColumnInfo> columnInfos, XMetadata metadata) {
        List<CellInfo> cellInfos = new ArrayList<>();
        for (ColumnInfo columnInfo : columnInfos) {
            if (columnInfo == null) {
                cellInfos.add(null);
            } else {
                CellInfo info = columnInfo.to(CellInfo.class);
                info.setCells(cellInfos);
                info.setMetadata(metadata);
                info.setRules(metadata.getRule(columnInfo.getField()));
                cellInfos.add(info);
            }
        }
        return cellInfos;
    }

    private static void fillCellInfo(List<CellInfo> cellInfos, int rowIndex, Map<String, Object> map) {
        for (CellInfo cellInfo : cellInfos) {
            if (cellInfo != null) {
                cellInfo.setRow(rowIndex);
                cellInfo.setValue(map.get(cellInfo.getField()));
            }
        }
    }
}
