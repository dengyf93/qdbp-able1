package com.gitee.qdbp.tools.excel;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import org.apache.poi.ss.usermodel.Row;
import com.gitee.qdbp.able.beans.Copyable;
import com.gitee.qdbp.tools.excel.condition.IndexListCondition;
import com.gitee.qdbp.tools.excel.condition.IndexRangeCondition;
import com.gitee.qdbp.tools.excel.condition.MatchesRowCondition;
import com.gitee.qdbp.tools.excel.condition.NameListCondition;
import com.gitee.qdbp.tools.excel.model.CopyConcat;
import com.gitee.qdbp.tools.excel.model.FieldInfo;
import com.gitee.qdbp.tools.excel.rule.CellRule;
import com.gitee.qdbp.tools.excel.utils.MetadataTools;
import com.gitee.qdbp.tools.utils.ClassTools;
import com.gitee.qdbp.tools.utils.Config;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * Excel配置数据<br>
 * 支持poi.3.15,3.16,3.17, 也支持4.x.x (4.0.0除外,取公式会报错)<br>
 * 有哪些配置项详见{@link MetadataTools#parseProperties(Properties)}<br>
 *
 * @author zhaohuihua
 * @version 160302
 */
public class XMetadata implements Copyable, Serializable {

    /** 版本序列号 **/
    private static final long serialVersionUID = 1L;

    // fieldInfos和fieldRows同时存在时以fieldInfos优先
    /** 字段信息列表 **/
    private List<FieldInfo> fieldInfos;
    /** 字段名所在的行 **/
    private IndexRangeCondition fieldRows;
    /** 多个字段的分隔符或拼接方式: OVERRIDE表示覆盖(不拼接,后出现覆盖先出现);NULL表示无分隔符拼接;\n表示换行符拼接;其他就是分隔符 **/
    private String fieldSeparator;
    /** 字段与转换规则的映射表(配置规则) **/
    private Map<String, List<CellRule>> rules;
    /** 跳过几行 **/
    private Integer skipRows;
    /** 包含指定关键字时跳过此行 **/
    // skip.row.when.1 = 1:NULL
    // skip.row.when.2 = 2:小计, 10:元
    // skip.row.when.3 = 2:总计, 10:元
    // 第1列为空, 或第2列包含小计且第10列包含元, 或第2列包含总计且第10列包含元
    private List<MatchesRowCondition> skipRowWhen;
    /** 是否自动跳过顶部的描述行 (跳过规则为空行和skipRowWhen; 跳过了几行, fieldRows/headerRows/footerRows中的数字就会加几) **/
    private boolean autoSkipTopRows;
    /** 表头所在的行号 **/
    private IndexRangeCondition headerRows;
    /** 多个表头的分隔符或拼接方式: OVERRIDE表示覆盖(不拼接,后出现覆盖先出现);NULL表示无分隔符拼接;\n表示换行符拼接;其他就是分隔符 **/
    private String headerSeparator;
    /** 页脚所在的行号 **/
    private IndexRangeCondition footerRows;
    /** Sheet名称填充至哪个字段 **/
    private String sheetNameFillTo;
    /** 行序号填充至哪个字段 **/
    private String rowIndexFillTo;
    /** 是否校验必填项 **/
    private boolean validRequired;
    /** Sheet序号配置, 默认读取第1个Sheet **/
    private IndexListCondition sheetIndexs = new IndexListCondition(0);
    /** Sheet名称配置, 默认全部匹配 **/
    private NameListCondition sheetNames = new NameListCondition();

    /** 字段复制合并参数 **/
    private List<CopyConcat> copyConcatFields;

    public XMetadata() {
        this.skipRows = 0;
        this.sheetIndexs = new IndexListCondition();
    }

    /**
     * 构造函数
     *
     * @param config 配置项
     * @deprecated 改为{@link MetadataTools#parseProperties(Properties)}
     */
    @Deprecated
    public XMetadata(Config config) {
        XMetadata metadata = MetadataTools.parseProperties(config.properties());
        this.setFieldInfos(metadata.getFieldInfos()); // 字段信息列表
        this.setFieldRows(metadata.getFieldRows()); // 字段名所在的行
        this.setRules(metadata.getRules()); // 字段与转换规则的映射表
        this.setSkipRows(metadata.getSkipRows()); // 跳过几行
        this.setAutoSkipTopRows(metadata.isAutoSkipTopRows()); // 是否自动跳过顶部的描述行
        this.setSkipRowWhen(metadata.getSkipRowWhen()); // 包含指定关键字时跳过此行
        this.setHeaderRows(metadata.getHeaderRows()); // 表头所在的行号
        this.setFooterRows(metadata.getFooterRows()); // 页脚所在的行号
        this.setSheetNameFillTo(metadata.getSheetNameFillTo()); // Sheet名称填充至哪个字段
        this.setRowIndexFillTo(metadata.getRowIndexFillTo()); // 行序号填充至哪个字段
        this.setValidRequired(metadata.isValidRequired()); // 是否校验必填项
        this.setSheetIndexs(metadata.getSheetIndexs()); // Sheet序号配置
        this.setSheetNames(metadata.getSheetNames()); // Sheet名称配置
    }

    /** 判断指定页签是否有效 **/
    public boolean isEnableSheet(int sheetIndex, String sheetName) {
        if (sheetIndexs == null && sheetNames == null) {
            return false;
        } else if (sheetIndexs == null) {
            return sheetNames.isEnable(sheetName);
        } else if (sheetNames == null) {
            return sheetIndexs.isEnable(sheetIndex);
        } else {
            return sheetIndexs.isEnable(sheetIndex) && sheetNames.isEnable(sheetName);
        }
    }

    /** 判断指定行是否为字段行 **/
    public boolean isFieldRow(int rowIndex) {
        return fieldRows != null && fieldRows.isEnable(rowIndex);
    }

    /** 判断指定行是否为页头 **/
    public boolean isHeaderRow(int rowIndex) {
        return headerRows != null && headerRows.isEnable(rowIndex);
    }

    /** 判断指定行是否为页脚 **/
    public boolean isFooterRow(int rowIndex) {
        return footerRows != null && footerRows.isEnable(rowIndex);
    }

    /** 判断指定行是否跳过 **/
    public boolean isSkipRow(Row row) {
        if (VerifyTools.isBlank(skipRowWhen)) {
            return false;
        }
        for (MatchesRowCondition condition : skipRowWhen) {
            if (condition.isMatches(row)) {
                return true;
            }
        }
        return false;
    }

    /** 字段信息列表 **/
    public List<FieldInfo> getFieldInfos() {
        return fieldInfos;
    }

    /** 字段信息列表 **/
    public void setFieldInfos(List<FieldInfo> fieldInfos) {
        this.fieldInfos = fieldInfos;
    }

    /** 增加字段名称信息 **/
    public void addColumn(FieldInfo fieldInfo) {
        if (this.fieldInfos == null) {
            this.fieldInfos = new ArrayList<>();
        }
        this.fieldInfos.add(fieldInfo);
    }

    /** 跳过几行 **/
    public Integer getSkipRows() {
        return skipRows == null ? 0 : skipRows;
    }

    /** 跳过几行 **/
    public void setSkipRows(Integer skipRows) {
        this.skipRows = skipRows;
    }

    /** 包含指定关键字时跳过此行 **/
    public List<MatchesRowCondition> getSkipRowWhen() {
        return skipRowWhen;
    }

    /** 包含指定关键字时跳过此行 **/
    public void setSkipRowWhen(List<MatchesRowCondition> skipRowWhen) {
        this.skipRowWhen = skipRowWhen;
    }

    /** 增加跳过某行的关键字 **/
    public void addSkipRowWhen(MatchesRowCondition condition) {
        if (this.skipRowWhen == null) {
            this.skipRowWhen = new ArrayList<>();
        }
        this.skipRowWhen.add(condition);
    }

    /** 字段名所在的行 **/
    public IndexRangeCondition getFieldRows() {
        return fieldRows;
    }

    /** 字段名所在的行 **/
    public void setFieldRows(IndexRangeCondition fieldRows) {
        this.fieldRows = fieldRows;
    }

    /** 多个字段的分隔符或拼接方式: OVERRIDE表示覆盖(不拼接,后出现覆盖先出现);NULL表示无分隔符拼接;\n表示换行符拼接;其他就是分隔符 **/
    public String getFieldSeparator() {
        return fieldSeparator;
    }

    /** 多个字段的分隔符或拼接方式: OVERRIDE表示覆盖(不拼接,后出现覆盖先出现);NULL表示无分隔符拼接;\n表示换行符拼接;其他就是分隔符 **/
    public void setFieldSeparator(String fieldSeparator) {
        this.fieldSeparator = fieldSeparator;
    }

    /** 表头所在的行号 **/
    public IndexRangeCondition getHeaderRows() {
        return headerRows;
    }

    /** 表头所在的行号 **/
    public void setHeaderRows(IndexRangeCondition headerRows) {
        this.headerRows = headerRows;
    }

    /** 页脚所在的行号 **/
    public IndexRangeCondition getFooterRows() {
        return footerRows;
    }

    /** 多个表头的分隔符或拼接方式: OVERRIDE表示覆盖(不拼接,后出现覆盖先出现);NULL表示无分隔符拼接;\n表示换行符拼接;其他就是分隔符 **/
    public String getHeaderSeparator() {
        return headerSeparator;
    }

    /** 多个表头的分隔符或拼接方式: OVERRIDE表示覆盖(不拼接,后出现覆盖先出现);NULL表示无分隔符拼接;\n表示换行符拼接;其他就是分隔符 **/
    public void setHeaderSeparator(String headerSeparator) {
        this.headerSeparator = headerSeparator;
    }

    /** 页脚所在的行号 **/
    public void setFooterRows(IndexRangeCondition footerRows) {
        this.footerRows = footerRows;
    }

    /** Sheet序号配置, 默认读取第1个Sheet **/
    public IndexListCondition getSheetIndexs() {
        return sheetIndexs;
    }

    /** Sheet序号配置, 默认读取第1个Sheet **/
    public void setSheetIndexs(IndexListCondition sheetIndexs) {
        this.sheetIndexs = sheetIndexs;
    }

    /** Sheet名称配置, 默认全部匹配 **/
    public NameListCondition getSheetNames() {
        return sheetNames;
    }

    /** Sheet名称配置, 默认全部匹配 **/
    public void setSheetNames(NameListCondition sheetNames) {
        this.sheetNames = sheetNames;
    }

    /** Sheet名称填充至哪个字段 **/
    public String getSheetNameFillTo() {
        return sheetNameFillTo;
    }

    /** Sheet名称填充至哪个字段 **/
    public void setSheetNameFillTo(String sheetNameFillTo) {
        this.sheetNameFillTo = sheetNameFillTo;
    }

    /** 行序号填充至哪个字段 **/
    public String getRowIndexFillTo() {
        return rowIndexFillTo;
    }

    /** 行序号填充至哪个字段 **/
    public void setRowIndexFillTo(String rowIndexFillTo) {
        this.rowIndexFillTo = rowIndexFillTo;
    }

    /** 是否校验必填项 **/
    public boolean isValidRequired() {
        return validRequired;
    }

    /** 是否校验必填项 **/
    public void setValidRequired(boolean validRequired) {
        this.validRequired = validRequired;
    }

    /** 是否自动跳过顶部的描述行 (跳过规则为空行和skipRowWhen; 跳过了几行, fieldRows/headerRows/footerRows中的数字就会加几) **/
    public boolean isAutoSkipTopRows() {
        return autoSkipTopRows;
    }

    /** 是否自动跳过顶部的描述行 (跳过规则为空行和skipRowWhen; 跳过了几行, fieldRows/headerRows/footerRows中的数字就会加几) **/
    public void setAutoSkipTopRows(boolean autoSkipTopRows) {
        this.autoSkipTopRows = autoSkipTopRows;
    }

    /** 字段与转换规则的映射表 **/
    public Map<String, List<CellRule>> getRules() {
        return rules;
    }

    /** 字段与转换规则的映射表 **/
    public void setRules(Map<String, List<CellRule>> rules) {
        this.rules = rules;
    }

    /** 增加转换规则 **/
    public void addRule(String column, CellRule rule) {
        addRule(column, Collections.singletonList(rule));
    }

    /** 增加转换规则 **/
    public void addRule(String column, List<CellRule> rules) {
        if (this.rules == null) {
            this.rules = new HashMap<>();
            this.rules.put(column, new ArrayList<>(rules));
        } else if (this.rules.containsKey(column)) {
            this.rules.get(column).addAll(rules);
        } else {
            this.rules.put(column, new ArrayList<>(rules));
        }
    }

    /** 获取指定列的转换规则 **/
    public List<CellRule> getRule(String column) {
        return this.rules == null ? null : this.rules.get(column);
    }

    /** 字段复制合并参数 **/
    public List<CopyConcat> getCopyConcatFields() {
        return copyConcatFields;
    }

    /** 字段复制合并参数 **/
    public void setCopyConcatFields(List<CopyConcat> copyConcatFields) {
        this.copyConcatFields = copyConcatFields;
    }

    /** 增加字段复制合并参数 **/
    public void addCopyConcatFields(CopyConcat... copyConcatFields) {
        if (copyConcatFields == null) {
            return;
        }
        if (this.copyConcatFields == null) {
            this.copyConcatFields = new ArrayList<>();
        }
        Collections.addAll(this.copyConcatFields, copyConcatFields);
    }

    /**
     * 将当前对象字段复制给目标对象
     *
     * @param instance 目标对象
     */
    public void copyTo(XMetadata instance) {
        instance.setFieldInfos(ConvertTools.tryCopyObject(this.getFieldInfos())); // 字段信息列表
        instance.setFieldRows(ConvertTools.tryCopyObject(this.getFieldRows())); // 字段名所在的行
        instance.setFieldSeparator(ConvertTools.tryCopyObject(this.getFieldSeparator())); // 多个字段的分隔符或拼接方式
        instance.setRules(ConvertTools.tryCopyObject(this.getRules())); // 字段与转换规则的映射表
        instance.setSkipRows(ConvertTools.tryCopyObject(this.getSkipRows())); // 跳过几行
        instance.setAutoSkipTopRows(ConvertTools.tryCopyObject(this.isAutoSkipTopRows())); // 是否自动跳过顶部的描述行
        instance.setSkipRowWhen(ConvertTools.tryCopyObject(this.getSkipRowWhen())); // 包含指定关键字时跳过此行
        instance.setHeaderRows(ConvertTools.tryCopyObject(this.getHeaderRows())); // 表头所在的行号
        instance.setHeaderSeparator(ConvertTools.tryCopyObject(this.getHeaderSeparator())); // 多个表头的分隔符或拼接方式
        instance.setFooterRows(ConvertTools.tryCopyObject(this.getFooterRows())); // 页脚所在的行号
        instance.setSheetNameFillTo(ConvertTools.tryCopyObject(this.getSheetNameFillTo())); // Sheet名称填充至哪个字段
        instance.setRowIndexFillTo(ConvertTools.tryCopyObject(this.getRowIndexFillTo())); // 行序号填充至哪个字段
        instance.setSheetIndexs(ConvertTools.tryCopyObject(this.getSheetIndexs())); // Sheet序号配置
        instance.setValidRequired(ConvertTools.tryCopyObject(this.isValidRequired())); // 是否校验必填项
        instance.setSheetNames(ConvertTools.tryCopyObject(this.getSheetNames())); // Sheet名称配置
        instance.setCopyConcatFields(ConvertTools.tryCopyObject(this.getCopyConcatFields())); // 字段复制合并参数
    }

    /**
     * 将当前对象字段复制为新对象
     *
     * @return 新对象
     */
    @Override
    public XMetadata copy() {
        XMetadata instance = new XMetadata();
        this.copyTo(instance);
        return instance;
    }

    /**
     * 将当前对象转换为子类对象
     *
     * @param clazz 目标类型
     * @return 目标对象
     */
    public <T extends XMetadata> T to(Class<T> clazz) {
        T instance = ClassTools.newInstance(clazz);
        this.copyTo(instance);
        return instance;
    }

    /**
     * 创建最简单的XMetadata
     *
     * @param skipRows 跳过几行, skip.rows = 5
     * @param fieldNames 字段名配置, field.names = *id|*name|positive|height||birthday|gender|subsidy
     * @return XMetadata
     */
    public static XMetadata of(int skipRows, String fieldNames) {
        XMetadata instance = new XMetadata();
        instance.setSkipRows(skipRows);
        instance.setFieldInfos(MetadataTools.parseFieldInfoByText(fieldNames));
        instance.setSheetNames(new NameListCondition());
        instance.setSheetNameFillTo("sheetName");
        instance.setRowIndexFillTo("rowIndex");
        return instance;
    }
}
