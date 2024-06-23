package com.gitee.qdbp.tools.excel.utils;

import java.net.URL;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.matches.ExpectNullStringMatcher;
import com.gitee.qdbp.able.matches.StringMatcher;
import com.gitee.qdbp.able.matches.StringMatcherParsers;
import com.gitee.qdbp.tools.excel.ImportCallback;
import com.gitee.qdbp.tools.excel.XExcelParser;
import com.gitee.qdbp.tools.excel.XMetadata;
import com.gitee.qdbp.tools.excel.condition.CellValueCondition;
import com.gitee.qdbp.tools.excel.condition.CellValueCondition.Item;
import com.gitee.qdbp.tools.excel.condition.IndexListCondition;
import com.gitee.qdbp.tools.excel.condition.IndexRangeCondition;
import com.gitee.qdbp.tools.excel.condition.MatchesRowCondition;
import com.gitee.qdbp.tools.excel.condition.NameListCondition;
import com.gitee.qdbp.tools.excel.condition.Required;
import com.gitee.qdbp.tools.excel.model.ColumnInfo;
import com.gitee.qdbp.tools.excel.model.CopyConcat;
import com.gitee.qdbp.tools.excel.model.FieldInfo;
import com.gitee.qdbp.tools.excel.model.RowInfo;
import com.gitee.qdbp.tools.excel.rule.CellRule;
import com.gitee.qdbp.tools.excel.rule.RuleFactory;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.JsonTools;
import com.gitee.qdbp.tools.utils.PropertyTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 元数据解析工具类
 *
 * @author zhaohuihua
 * @version 180920
 */
public class MetadataTools {

    /** 静态工具类私有构造方法 **/
    private MetadataTools() {
    }

    private static final Logger log = LoggerFactory.getLogger(MetadataTools.class);

    /**
     * 解析XMetadata<br>
     *
     * @param url 配置文件路径
     * @return XMetadata
     * @see #parseProperties(Properties)
     */
    public static XMetadata parseProperties(URL url) {
        return parseProperties(PropertyTools.load(url, "UTF-8"));
    }

    /**
     * 解析XMetadata<br>
     * MetadataTools.parseProperties(PropertyTools.load(filePath)); <pre>
     * ## SheetIndex从1开始, 行号从1开始, 列号从A开始
     *
     * ## 字段对应关系, field.names/field.rows必填其一
     * ## 字段列表
     * # field.names = *id|*name|positive|height||birthday|gender|subsidy
     * ## 字段行
     * field.rows = 5
     * ## 多个字段的分隔符或拼接方式
     * ## OVERRIDE表示覆盖(不拼接,后出现覆盖先出现);NULL表示无分隔符拼接;\n表示换行符拼接;其他就是分隔符
     * field.separator =
     *
     * ## 跳过的行数(不配置时默认取字段行或标题行的下一行)
     * # skip.rows = 2
     * ## 标题行号,从1开始
     * header.rows = 2-4
     * ## 多个标题的分隔符或拼接方式
     * ## OVERRIDE表示覆盖(不拼接,后出现覆盖先出现);NULL表示无分隔符拼接;\n表示换行符拼接;其他就是分隔符
     * header.separator =
     * ## 页脚行号,从1开始,只对导出生效
     * ## 导入时每个excel的页脚位置有可能不一样, 所以导入不能指定页脚行, 只能在导入之前把页脚删掉
     * ## 如果页脚有公式, 那么数据行必须至少2行, 公式的范围必须包含这两行数据, 如SUM($E$5:E6), 而不能是SUM($E$5:E5), 否则公式不会计算
     * footer.rows = 7-9
     * ## 包含指定关键字时跳过此行
     * ## A列为空, 或B列包含小计且H列包含元, 或B列包含总计且H列包含元
     * # skip.row.whenContains = { A:"NULL" }, { B:"小计", H:"元" }, { B:"总计", H:"元" }
     * # skip.row.whenEquals = { A:"NULL" }, { B:"小计", H:"元" }, { B:"总计", H:"元" }
     *
     * ## 是否自动跳过顶部的描述行 (跳过规则为空行和skipRowWhen)
     * ## 跳过了几行, fieldRows/headerRows/footerRows中的数字就会加几
     * skip.row.autoTopRows = false
     *
     * ## 加载哪些Sheet, sheet.index/sheet.name必填其一
     * ## 配置规则: * 表示全部
     * ## 配置规则: 1|2|5-8|12
     * ## 配置规则: !1 表示排除第1个
     * ## 配置规则: !1|3|5 表示排除第1/3/5个
     * # sheet.index = !1
     * ## 配置规则: * 表示全部
     * ## 配置规则: 开发|测试
     * ## 配置规则: !说明|描述 表示排除
     * sheet.name = !说明
     * ## 页签名称填充至哪个字段
     * sheet.name.fillTo = dept
     * ## 行序号填充至哪个字段
     * row.index.fillTo = index
     *
     * ## 是否校验必填项
     * valid.required = true
     *
     * ## 字段转换规则(支持多个转换规则)
     * rules.rate = { clear:"[^\\.\\d]" }, { number:"int" }, { ignoreIllegalValue:true }, { rate:100 }
     * rules.tags = { split:"|" }
     * rules.positive = { map:{ true:"已转正|是|Y", false:"未转正|否|N" } }
     * rules.gender = { map:{ UNKNOWN:"未知|0", MALE:"男|1", FEMALE:"女|2" } }
     * rules.birthday = { date:"yyyy/MM/dd" }
     *
     * ## 将多个字段复制合并到一个字段
     * copy.concat = { keywords:"userName,nickName,deptName" }
     * </pre>
     *
     * @param properties 配置内容
     * @return XMetadata
     */
    public static XMetadata parseProperties(Properties properties) {

        // 解析fieldNames和fieldRows
        String sFieldNames = PropertyTools.getStringUseDefKeys(properties, "field.names", "columns"); // 兼容旧版本
        List<FieldInfo> fieldNames = null;
        IndexRangeCondition fieldRows = null;
        if (VerifyTools.isNotBlank(sFieldNames)) {
            fieldNames = MetadataTools.parseFieldInfoByText(sFieldNames);
        } else {
            String sFieldRows = PropertyTools.getString(properties, "field.rows", false);
            if (VerifyTools.isNotBlank(sFieldRows)) {
                fieldRows = parseIndexRange(sFieldRows);
            } else {
                throw new IllegalStateException("excel setting columns or columnRows is required.");
            }
        }

        // 解析headerRows
        IndexRangeCondition headerRows = null;
        String sHeaderRows = PropertyTools.getStringUseDefKeys(properties, "header.rows", "header.row"); // 兼容旧版本
        if (VerifyTools.isNotBlank(sHeaderRows)) {
            headerRows = parseIndexRange(sHeaderRows);
        }
        // 解析skipRows
        Integer skipRows = PropertyTools.getInteger(properties, "skip.rows", false);
        if (skipRows == null) {
            if (fieldRows != null && headerRows != null) {
                skipRows = Math.max(fieldRows.getMax(), headerRows.getMax()) + 1;
            } else if (fieldRows != null) {
                skipRows = fieldRows.getMax() + 1;
            } else if (headerRows != null) {
                skipRows = headerRows.getMax() + 1;
            }
        }

        // 解析footerRows
        // 导入时每个excel的页脚位置有可能不一样, 所以导入不能指定页脚行, 只能在导入之前把页脚删掉
        // 如果页脚有公式, 那么数据行必须至少2行, 公式的范围必须包含这两行数据,
        // 如SUM($E$5:E6), 而不能是SUM($E$5:E5), 否则导出数据行之后公式不正确
        IndexRangeCondition footerRows = null;
        String sFooterRow = PropertyTools.getString(properties, "footer.rows", false);
        if (VerifyTools.isBlank(sFooterRow == null)) {
            sFooterRow = PropertyTools.getString(properties, "footer.row", false);
        }
        if (VerifyTools.isNotBlank(sFooterRow)) {
            footerRows = new IndexRangeCondition(sFooterRow, 1); // 配置项从1开始, 程序从0开始
        }

        // 解析sheetIndexs和sheetNames
        IndexListCondition sheetIndexs = null;
        NameListCondition sheetNames = null;
        String sSheetIndex = PropertyTools.getString(properties, "sheet.index", false);
        String sSheetName = PropertyTools.getString(properties, "sheet.name", false);
        if (VerifyTools.isNotBlank(sSheetIndex)) {
            sheetIndexs = new IndexListCondition(sSheetIndex, 1); // 配置项从1开始
        }
        if (VerifyTools.isNotBlank(sSheetName)) {
            sheetNames = new NameListCondition(sSheetName);
            // 有SheetName规则而没有SheetIndex规则时, SheetIndex全部通过
            if (VerifyTools.isBlank(sSheetIndex)) {
                sheetIndexs = new IndexListCondition();
            }
        }

        // 解析跳过行规则
        // ## 包含指定关键字时跳过此行
        // ## A列为空, 或B列包含小计且H列包含元, 或B列包含总计且H列包含元
        // # skip.row.when.contains = { A:"NULL" }, { B:"小计", H:"元" }, { B:"总计", H:"元" }
        List<MatchesRowCondition> skipRowWhen = new ArrayList<>();
        String sSkipRowWhenContains = PropertyTools.getStringUseDefKeys(properties, "skip.row.whenContains", "skip.row.when.contains");
        if (VerifyTools.isNotBlank(sSkipRowWhenContains)) {
            skipRowWhen.addAll(parseCellValueCondition(sSkipRowWhenContains, "contains"));
        }
        // # skip.row.when.equals = { A:"NULL" }, { B:"小计", H:"元" }, { B:"总计", H:"元" }
        String sSkipRowWhenEquals = PropertyTools.getStringUseDefKeys(properties, "skip.row.whenEquals", "skip.row.when.equals");
        if (VerifyTools.isNotBlank(sSkipRowWhenEquals)) {
            skipRowWhen.addAll(parseCellValueCondition(sSkipRowWhenContains, "equals"));
        }

        // 解析转换规则
        Map<String, List<CellRule>> rules = new HashMap<>();
        for (Entry<Object, Object> entry : properties.entrySet()) {
            if (entry.getKey() instanceof String && entry.getValue() instanceof String) {
                String key = (String) entry.getKey();
                String value = (String) entry.getValue();
                if (VerifyTools.isAnyBlank(key, value)) {
                    continue;
                }
                if (key.startsWith("rule.")) { // 兼容旧版本
                    // rule.map.positive = { true:"已转正|是|Y", false:"未转正|否|N" }
                    // rule.map.gender = { UNKNOWN:"未知|0", MALE:"男|1", FEMALE:"女|2" }
                    // rule.date.birthday = yyyy/MM/dd
                    String[] array = StringTools.split(key, '.');
                    if (array.length < 3) {
                        continue;
                    }
                    String field = array[2];
                    String type = array[1];
                    if (rules.containsKey(field)) {
                        continue; // 已有新版本, 忽略旧版本
                    }
                    String jsonString;
                    if (value.startsWith("{") || value.startsWith("[")) {
                        jsonString = "{" + type + ":" + value + "}";
                    } else {
                        jsonString = "{" + type + ":\"" + value + "\"}";
                    }
                    List<CellRule> rule = parseCellRules(jsonString);
                    if (rule != null && !rule.isEmpty()) {
                        rules.put(field, rule);
                    }
                } else if (key.startsWith("rules.")) { // 新版本
                    // rules.positive = { map:{ true:"已转正|是|Y", false:"未转正|否|N" } }
                    // rules.gender = { map:{ UNKNOWN:"未知|0", MALE:"男|1", FEMALE:"女|2" } }
                    // rules.birthday = { date:"yyyy/MM/dd" }
                    String field = key.substring("rules.".length());
                    List<CellRule> rule = parseCellRules(value);
                    if (rule != null && !rule.isEmpty()) {
                        rules.put(field, rule);
                    }
                }
            }
        }

        // Sheet名称填充至哪个字段
        String sheetNameFillTo = PropertyTools.getStringUseDefKeys(properties, "sheet.name.fillTo", "sheet.name.fill.to");
        // 行序号填充至哪个字段
        String rowIndexFillTo = PropertyTools.getStringUseDefKeys(properties, "row.index.fillTo", "row.index.fill.to");
        // 是否校验必填项
        boolean validRequired = PropertyTools.getBooleanUseDefValue(properties, "valid.required", true);

        // 是否自动跳过顶部的描述行
        boolean skipTopRows = PropertyTools.getBooleanUseDefValue(properties, "skip.row.autoTopRows", false);

        // 多个字段的分隔符或拼接方式
        String fieldSeparator = PropertyTools.getString(properties, "field.separator", false);
        // 多个表头的分隔符或拼接方式
        String headerSeparator = PropertyTools.getString(properties, "header.separator", false);

        // 解析字段复制合并参数
        String sCopyConcat = PropertyTools.getString(properties, "copy.concat", false);
        List<CopyConcat> copyConcatFields = sCopyConcat == null ? null : parseCopyConcatFields(sCopyConcat);

        XMetadata metadata = new XMetadata();
        metadata.setFieldInfos(fieldNames); // 字段信息列表
        metadata.setFieldRows(fieldRows); // 字段名所在的行
        metadata.setFieldSeparator(fieldSeparator); // 多个字段的分隔符或拼接方式
        metadata.setSkipRows(skipRows == null ? 0 : skipRows); // 跳过几行
        metadata.setAutoSkipTopRows(skipTopRows); // 是否自动跳过顶部的描述行
        metadata.setHeaderRows(headerRows); // 表头所在的行号
        metadata.setHeaderSeparator(headerSeparator); // 多个表头的分隔符或拼接方式
        metadata.setFooterRows(footerRows); // 页脚所在的行号
        metadata.setSheetNameFillTo(sheetNameFillTo); // Sheet名称填充至哪个字段
        metadata.setRowIndexFillTo(rowIndexFillTo); // 行序号填充至哪个字段
        metadata.setSheetIndexs(sheetIndexs); // Sheet序号配置
        metadata.setSheetNames(sheetNames); // Sheet名称配置
        metadata.setValidRequired(validRequired);
        if (!skipRowWhen.isEmpty()) {
            metadata.setSkipRowWhen(skipRowWhen); // 跳过行规则
        }
        if (!rules.isEmpty()) {
            metadata.setRules(rules); // 字段与转换规则的映射表
        }
        if (copyConcatFields != null && !copyConcatFields.isEmpty()) {
            metadata.setCopyConcatFields(copyConcatFields); // 字段复制合并参数
        }
        return metadata;
    }

    /**
     * 解析单元格规则
     *
     * @param jsonString JSON字符串
     * @return 单元格规则
     */
    // rules.height = { clear:"[^\\.\\d]" }, { number:"int" }
    // rules.positive = { map:{ true:"已转正|是|Y", false:"未转正|否|N" } }
    // rules.gender = { map:{ UNKNOWN:"未知|0", MALE:"男|1", FEMALE:"女|2" } }
    // rules.birthday = { date:"yyyy/MM/dd" }
    public static List<CellRule> parseCellRules(String jsonString) {
        if (VerifyTools.isBlank(jsonString)) {
            return null;
        }
        if (!jsonString.startsWith("[")) {
            jsonString = "[" + jsonString + "]";
        }
        // 转换为JSON数组
        List<Map<String, Object>> array;
        try {
            array = JsonTools.parseAsMaps(jsonString);
        } catch (Exception e) {
            log.warn("CellRuleError, json string format error: " + jsonString, e);
            return null;
        }
        // 逐一解析
        List<CellRule> rules = new ArrayList<>();
        for (Map<String, Object> json : array) {
            for (Entry<String, Object> entry : json.entrySet()) {
                String key = entry.getKey();
                if (VerifyTools.isBlank(key)) {
                    continue;
                }
                Object value = entry.getValue();
                try {
                    CellRule rule = RuleFactory.global.build(key, value);
                    if (rule != null) {
                        rules.add(rule);
                    }
                } catch (Exception e) {
                    log.warn("CellRuleError, type={}, options={}", key, value, e);
                }
            }
        }
        return rules.isEmpty() ? null : rules;
    }

    /**
     * 解析单元格值的判断条件 (默认使用相等模式)
     *
     * @param jsonString JSON字符串: { A:"NULL" }, { B:"小计", H:"元" }, { B:"总计", H:"元" }
     * @return 条件对象
     */
    public static List<MatchesRowCondition> parseCellEqualsCondition(String jsonString) {
        return parseCellValueCondition(jsonString, "equals");
    }

    /**
     * 解析单元格值的判断条件 (默认使用包含模式)
     *
     * @param jsonString JSON字符串: { A:"NULL" }, { B:"小计", H:"元" }, { B:"总计", H:"元" }
     * @return 条件对象
     */
    public static List<MatchesRowCondition> parseCellContainsCondition(String jsonString) {
        return parseCellValueCondition(jsonString, "contains");
    }

    /**
     * 解析单元格值的判断条件 (默认使用相等模式)
     *
     * @param maps JSON对象: { A:"NULL" }, { B:"小计", H:"元" }, { B:"总计", H:"元" }
     * @return 条件对象
     */
    public static List<MatchesRowCondition> parseCellEqualsCondition(List<Map<String, Object>> maps) {
        return parseCellValueCondition(maps, "equals");
    }

    /**
     * 解析单元格值的判断条件 (默认使用包含模式)
     *
     * @param maps JSON对象: { A:"NULL" }, { B:"小计", H:"元" }, { B:"总计", H:"元" }
     * @return 条件对象
     */
    public static List<MatchesRowCondition> parseCellContainsCondition(List<Map<String, Object>> maps) {
        return parseCellValueCondition(maps, "contains");
    }

    /**
     * 解析单元格值的判断条件
     *
     * @param jsonString JSON字符串: { A:"NULL" }, { B:"小计", H:"元" }, { B:"总计", H:"元" }
     * @return 条件对象
     */
    public static List<MatchesRowCondition> parseCellValueCondition(String jsonString, String defaultMode) {
        if (VerifyTools.isBlank(jsonString)) {
            return new ArrayList<>();
        }
        if (!jsonString.startsWith("[")) {
            jsonString = "[" + jsonString + "]";
        }
        // 转换为JSON数组
        List<Map<String, Object>> maps;
        try {
            maps = JsonTools.parseAsMaps(jsonString);
        } catch (Exception e) {
            log.warn("ContainsTextConditionError, json array string format error: " + jsonString, e);
            return new ArrayList<>();
        }
        return parseCellValueCondition(maps, defaultMode);
    }

    /**
     * 解析单元格值的判断条件
     *
     * @param maps JSON对象: { A:"NULL" }, { B:"小计", H:"元" }, { B:"总计", H:"元" }
     * @return 条件对象
     */
    public static List<MatchesRowCondition> parseCellValueCondition(List<Map<String, Object>> maps, String defaultMode) {
        List<MatchesRowCondition> conditions = new ArrayList<>();
        if (VerifyTools.isBlank(maps)) {
            return conditions;
        }
        // 逐一解析
        for (Map<String, Object> json : maps) {
            if (json.isEmpty()) {
                continue;
            }
            List<Item> items = new ArrayList<>();
            List<String> keys = new ArrayList<>(json.keySet());
            Collections.sort(keys);
            for (String key : keys) {
                int index;
                if (StringTools.isDigit(key)) { // 数字
                    index = ConvertTools.toInteger(key);
                } else { // A,B,AA,AB之类的列名
                    index = ExcelTools.columnNameToIndex(key);
                }
                Object value = json.get(key);
                String text = value == null ? null : value.toString();
                StringMatcher matcher;
                if (VerifyTools.isBlank(text) || "NULL".equalsIgnoreCase(text)) {
                    matcher = ExpectNullStringMatcher.INSTANCE;
                } else {
                    matcher = StringMatcherParsers.base().parseOrMatchers(text, defaultMode);
                }
                items.add(new Item(index - 1, matcher));
            }
            if (!items.isEmpty()) {
                conditions.add(new CellValueCondition(items));
            }
        }

        return conditions;
    }

    // { keywords:"userName,nickName,deptName" }
    public static List<CopyConcat> parseCopyConcatFields(String jsonString) {
        if (VerifyTools.isBlank(jsonString)) {
            return null;
        }
        if (!jsonString.startsWith("[")) {
            jsonString = "[" + jsonString + "]";
        }
        // 转换为JSON数组
        List<Map<String, Object>> array;
        try {
            array = JsonTools.parseAsMaps(jsonString);
        } catch (Exception e) {
            log.warn("CopyConcatFieldsError, json string format error: " + jsonString, e);
            return null;
        }
        // 逐一解析
        List<CopyConcat> copyConcatFields = new ArrayList<>();
        for (Map<String, Object> json : array) {
            if (json.isEmpty()) {
                continue;
            }
            for (Entry<String, Object> entry : json.entrySet()) {
                String key = entry.getKey();
                Object value = entry.getValue();
                if (VerifyTools.isAnyBlank(key, value)) {
                    continue;
                }
                CopyConcat copyConcatField = new CopyConcat();
                copyConcatField.setTargetField(key);
                if (value instanceof CharSequence) {
                    String[] temp = StringTools.split(value.toString(), true, ',', '|');
                    copyConcatField.addSourceFields(temp);
                } else if (value.getClass().isArray()) {
                    Object[] temp = (Object[]) value;
                    for (Object o : temp) {
                        copyConcatField.addSourceFields(o.toString());
                    }
                } else if (value instanceof Collection) {
                    Object[] temp = ((Collection<?>) value).toArray();
                    for (Object o : temp) {
                        copyConcatField.addSourceFields(o.toString());
                    }
                } else {
                    continue;
                }
                copyConcatFields.add(copyConcatField);
            }
        }
        return copyConcatFields;
    }

    /**
     * 解析字段列表配置<br>
     * 星号开头或(*)结尾的字段为必填字段: [*name] or [name(*)]
     *
     * @param text 配置内容
     * @return 字段配置对象
     */
    public static List<FieldInfo> parseFieldInfoByText(String text) {
        if (VerifyTools.isBlank(text)) {
            return null;
        }
        List<FieldInfo> columns = new ArrayList<>();
        String[] array = StringTools.split(text, '|');
        for (int i = 0; i < array.length; i++) {
            String item = array[i];
            if (VerifyTools.isBlank(item)) {
                columns.add(null);
            } else {
                Required required = Required.of(item);
                columns.add(new FieldInfo(i + 1, required.getName(), required.isRequired()));
            }
        }
        return columns;
    }

    /**
     * 解析字段列表配置<br>
     * 星号开头或(*)结尾的字段为必填字段: [*name] or [name(*)]
     *
     * @param sheet Sheet
     * @param fieldRows 字段数据所在的行
     * @return 字段配置对象
     * @deprecated {@linkplain #parseFieldInfoByRows(Sheet, IndexRangeCondition, String)}
     */
    @Deprecated
    public static List<FieldInfo> parseFieldInfoByRows(Sheet sheet, IndexRangeCondition fieldRows) {
        return parseFieldInfoByRows(sheet, fieldRows, null);
    }

    /**
     * 解析字段列表配置<br>
     * 星号开头或(*)结尾的字段为必填字段: [*name] or [name(*)]
     *
     * @param sheet Sheet
     * @param fieldRows 字段数据所在的行
     * @param fieldSeparator 多个字段的分隔符或拼接方式:<br>
     *        OVERRIDE表示覆盖(不拼接,后出现覆盖先出现);NULL表示无分隔符拼接;\n表示换行符拼接;其他就是分隔符
     * @return 字段配置对象
     */
    public static List<FieldInfo> parseFieldInfoByRows(Sheet sheet, IndexRangeCondition fieldRows,
            String fieldSeparator) {
        if (sheet == null || fieldRows == null) {
            return new ArrayList<>();
        }

        // 表头映射
        Map<Integer, List<String>> fieldMaps = new HashMap<>();
        // 必填映射
        Map<Integer, ?> requiredMaps = new HashMap<>();
        int maxColumnIndex = 0;
        for (int r = fieldRows.getMin(); r <= fieldRows.getMax(); r++) {
            Row row = sheet.getRow(r);
            if (row == null) {
                continue;
            }
            int size = ExcelTools.getTotalColumnsOfRow(row);
            for (int i = 0; i < size; i++) {
                if (maxColumnIndex < i) {
                    maxColumnIndex = i;
                }
                Object value = ExcelTools.findCellValueOnSameRow(row, i);
                String string = value == null ? null : value.toString();
                if (VerifyTools.isBlank(string)) {
                    continue;
                }
                Required result = Required.of(string);
                // 记录必填
                if (result.isRequired()) {
                    requiredMaps.put(i, null);
                }
                // 记录表头
                if (VerifyTools.isNoneBlank(result.getName())) {
                    if (fieldMaps.containsKey(i)) {
                        fieldMaps.get(i).add(result.getName());
                    } else {
                        List<String> names = ConvertTools.toList(result.getName());
                        fieldMaps.put(i, names);
                    }
                }
            }
        }
        List<FieldInfo> fieldInfos = new ArrayList<>();
        for (int i = 0; i <= maxColumnIndex; i++) {
            int columnIndex = i + 1;
            boolean required = requiredMaps.containsKey(i);
            String fieldName;
            if (fieldMaps.containsKey(i)) {
                fieldName = concatStrings(fieldMaps.get(i), fieldSeparator);
            } else {
                fieldName = ExcelTools.columnIndexToName(columnIndex);
            }

            FieldInfo fieldInfo = new FieldInfo(columnIndex, fieldName, required);
            fieldInfos.add(fieldInfo);
        }
        return fieldInfos;
    }

    /**
     * 解析表头数据<br>
     * 星号开头或(*)结尾的字段为必填字段: [* 姓名] or [姓名 (*)]
     *
     * @param sheet Sheet
     * @param headerRows 表头数据所在的行
     * @param fieldInfos 字段数据
     * @return 表头数据
     * @deprecated {@linkplain #parseHeaders(Sheet, IndexRangeCondition, String, List)}
     */
    @Deprecated
    public static List<ColumnInfo> parseHeaders(Sheet sheet, IndexRangeCondition headerRows,
            List<FieldInfo> fieldInfos) {
        return parseHeaders(sheet, headerRows, null, fieldInfos);
    }

    /**
     * 解析表头数据<br>
     * 星号开头或(*)结尾的字段为必填字段: [* 姓名] or [姓名 (*)]
     *
     * @param sheet Sheet
     * @param headerRows 表头数据所在的行
     * @param headerSeparator 多个表头的分隔符或拼接方式:<br>
     *        OVERRIDE表示覆盖(不拼接,后出现覆盖先出现);NULL表示无分隔符拼接;\n表示换行符拼接;其他就是分隔符
     * @param fieldInfos 字段数据
     * @return 表头数据
     */
    public static List<ColumnInfo> parseHeaders(Sheet sheet, IndexRangeCondition headerRows, String headerSeparator,
            List<FieldInfo> fieldInfos) {
        // 生成单元格信息
        List<ColumnInfo> columns = new ArrayList<>();
        if (fieldInfos == null) {
            return columns;
        }
        // 读取标题文本
        for (FieldInfo fieldInfo : fieldInfos) {
            if (fieldInfo == null) {
                columns.add(null);
            } else {
                ColumnInfo columnInfo = parseHeader(sheet, headerRows, headerSeparator, fieldInfo);
                columns.add(columnInfo);
            }
        }
        return columns;
    }

    private static ColumnInfo parseHeader(Sheet sheet, IndexRangeCondition headerRows, String headerSeparator,
            FieldInfo fieldInfo) {
        int column = fieldInfo.getColumn();
        String fieldName = fieldInfo.getField();
        List<String> headerNames = new ArrayList<>();
        boolean required = fieldInfo.isRequired();
        if (headerRows != null) {
            // 如果有多行表头, 后一行覆盖前一行
            for (int r = headerRows.getMin(); r <= headerRows.getMax(); r++) {
                Row header = sheet.getRow(r);
                if (header == null) {
                    continue;
                }
                Object value = ExcelTools.findCellValueOnSameRow(header, column - 1);
                String string = value == null ? null : value.toString();
                if (VerifyTools.isBlank(string)) {
                    continue;
                }
                Required result = Required.of(string);
                required = required || result.isRequired();
                if (VerifyTools.isNoneBlank(result.getName())) {
                    headerNames.add(result.getName());
                }
            }
        }
        String headerName = concatStrings(headerNames, headerSeparator);
        if (headerName == null) {
            headerName = ExcelTools.columnIndexToName(column);
        }
        return new ColumnInfo(column, fieldName, headerName, required);
    }

    /** 拼接字符串数组 **/
    private static String concatStrings(List<String> strings, String separator) {
        if (VerifyTools.isBlank(strings)) {
            return null;
        }
        if (VerifyTools.isBlank(separator) || "OVERRIDE".equalsIgnoreCase(separator)) {
            return strings.get(strings.size() - 1);
        } else if ("NULL".equalsIgnoreCase(separator)) {
            return ConvertTools.joinToString(strings, "");
        } else if ("\\n".equals(separator)) {
            return ConvertTools.joinToString(strings, '\n');
        } else {
            return ConvertTools.joinToString(strings, separator);
        }
    }

    /**
     * 从excel中读取转换规则<br>
     * 4列, 顺序为: 名称|KEY|类型|规则, 例如:<br>
     * <pre>
     * 名称    KEY     类型    规则
     * 整数    int     number  int
     * 长整数  long    number  long
     * 浮点数  double  number  double
     * 布尔值  boolean map     true:是|Y|1, false:否|N|0
     * 日期    date    date    yyyy-MM-dd
     * 时间    time    date    HH:mm:ss
     * 时分    hhmm    date    HH:mm
     * 性别    gender  map     0:未知, 1:男, 2:女
     * </pre>
     *
     * @param wb Excel文件对象
     * @param sheetName Sheet名称
     * @return 转换规则
     */
    public static Map<String, CellRule> parseRules(Workbook wb, String sheetName) {
        String columnFields = "name|*key|*type|*options";
        return parseRules(wb, sheetName, columnFields, 1);
    }

    /**
     * 从excel中读取转换规则
     *
     * @param wb Excel文件对象
     * @param sheetName Sheet名称
     * @param columnFields 列字段顺序, 其中key|type|options三列必不可少
     * @param skipRows 跳过多少行
     * @return 转换规则
     */
    public static Map<String, CellRule> parseRules(Workbook wb, String sheetName, String columnFields, int skipRows) {
        VerifyTools.requireNotBlank(sheetName, "sheetName");
        if (wb.getSheet(sheetName) == null) {
            log.warn("Failed to parse convert rule, sheet not found. sheet={}", sheetName);
            return null;
        }

        CellRuleCallback cb = new CellRuleCallback();
        XMetadata metadata = newRuleMetadata(sheetName, columnFields, skipRows);
        XExcelParser parser = new XExcelParser(metadata);
        parser.parse(wb, cb);
        return cb.rules;
    }

    private static XMetadata newRuleMetadata(String sheetName, String columnFields, int skipRows) {
        VerifyTools.requireNotBlank(sheetName, "sheetName");
        XMetadata instance = new XMetadata();
        instance.setSkipRows(skipRows);
        instance.setFieldInfos(parseFieldInfoByText(columnFields));
        instance.setSheetNames(new NameListCondition(sheetName));
        return instance;
    }

    /**
     * 解析序号范围
     *
     * @param text 序号文本, 如: 1|2|5-8|12
     * @return 序号范围对象
     */
    public static IndexRangeCondition parseIndexRange(String text) {
        // 配置项从1开始, 程序从0开始
        return new IndexRangeCondition(text, 1);
    }

    private static class CellRuleCallback extends ImportCallback {

        /** serialVersionUID **/
        private static final long serialVersionUID = 1L;

        private final Map<String, CellRule> rules = new HashMap<>();

        @Override
        public void callback(Map<String, Object> map, RowInfo row) throws ServiceException {
            String[] fieldNames = StringTools.split("key|type|options");
            for (String fieldName : fieldNames) {
                if (VerifyTools.isBlank(map.get(fieldName))) {
                    String m = "Failed to parse convert rule, {} is required. sheet={}, row={}, data={}";
                    log.warn(m, fieldName, row.getSheetName(), row.getRow(), JsonTools.toLogString(map));
                    return;
                }
            }

            Object key = map.get("key");
            Object type = map.get("type");
            Object options = map.get("options");
            CellRule rule = RuleFactory.global.build(type.toString(), options);
            rules.put(key.toString(), rule);
        }

    }
}
