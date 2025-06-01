package com.gitee.qdbp.able.map.build;

import java.util.ArrayList;
import java.util.List;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldInfo;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldRule;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldRuleParser;
import com.gitee.qdbp.tools.parse.StringAccess;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 字段信息解析器
 * 
 * @author zhaohuihua
 * @version 20250510
 */
class FieldRuleDefaultParser implements FieldRuleParser {

    /** 默认实例 **/
    public static final FieldRuleParser defaults = new FieldRuleDefaultParser();

    /**
     * 解析字段信息
     *
     * @param configField 配置字段, 模板中冒号左侧的字段名, 用于出错时描述来源
     * @param configValue 配置内容, 模板中冒号右侧的查找目标及转换规则配置<br>
     * 如: ${cashBalance} 或 $.cashBalance 或 ${../cashBalance}<br>
     * 或: ${cashBalance} -> @nvl(0) -> @divide(10000,2) -> @append(万元)<br>
     * 或: ${cashBalance} -> @append({ separator:' ', field:'termUnit -> @dict(TERM_UNIT)' })<br>
     * @return 字段对象
     */
    @Override
    public FieldData parseFieldInfo(String configField, String configValue) {
        String separator = "->";
        if (!configValue.contains(separator) || configValue.startsWith(separator)) {
            // 没有转换规则, 直接返回configValue
            return new FieldData(configField, configValue);
        }
        StringAccess sa = new StringAccess(configValue.trim());
        char[] stopChars = new char[] {' ', '\t', '\r', '\n', separator.charAt(0)};
        String fieldName = sa.skipWhitespace().readUniterm(stopChars);
        if (!sa.isLastReadSuccess()) {
            // 读取失败(括号未闭合等原因)
            String msg = "convert rule format error, unclosed parentheses or other errors: configKey={}, rules={}";
            throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR).setDetails(msg, configField, configValue);
        }
        if (!sa.skipWhitespace().isReadable()) {
            // 读取完字段名就结束了, 说明没有转换规则
            return new FieldData(configField, configValue);
        }

        List<FieldRule> converters = new ArrayList<>();
        while (sa.skipWhitespace().isReadable()) {
            if (!separator.equals(sa.readChars(2))) {
                String msg = "convert rule format error, expected '{}' but not found: configKey={}, rules={}, index={}";
                // 读取失败(期望分隔符而未找到)
                throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR)
                        .setDetails(msg, separator, configField, configValue, sa.readerIndex());
            }
            String ruleString = sa.skipWhitespace().readUniterm(stopChars);
            if (!sa.isLastReadSuccess()) {
                // 读取失败(括号未闭合等原因)
                String msg = "convert rule format error, unclosed parentheses or other errors: configKey={}, rules={}, index={}";
                throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR)
                        .setDetails(msg, configField, configValue, sa.readerIndex());
            }
            try {
                converters.add(parseConvertRule(ruleString));
            } catch (ServiceException e) {
                String fmt = "convert rule format error: configKey=%s, rules=%s, index=%s";
                e.prependDetails(String.format(fmt, configField, ruleString, sa.readerIndex()));
                throw e;
            }
        }
        return new FieldData(configField, fieldName, converters);
    }

    /**
     * 解析转换规则
     *
     * @param rule 转换规则文本
     * @return 转换规则对象
     */
    protected ConvertRule parseConvertRule(String rule) {
        // @vnl({field:'../../realName'})
        // @date(yyyyMMdd)
        StringAccess sa = new StringAccess(rule.trim());
        if (sa.peekChar() != '@') {
            throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR)
                    .setDetails("{} convert rule format error, the correct format is @type(params)", rule);
        }
        sa.skipChar().skipSpaceChars();
        String word = sa.readWord();
        sa.skipSpaceChars();
        if (!sa.isReadable()) {
            // 没有参数
            return new ConvertRule(rule, word, null);
        }
        if (sa.peekChar() != '(') {
            throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR)
                    .setDetails("{} convert rule format error, missing parentheses after {}", rule, word);
        }
        List<String> params = sa.readMethodParams();
        if (!sa.isLastReadSuccess()) {
            throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR)
                    .setDetails("{} convert rule format error, invalid parameters inside {}", rule, word);
        }
        if (sa.skipWhitespace().isReadable()) {
            throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR)
                    .setDetails("{} convert rule format error, invalid characters following {}()", rule, word);
        }
        return new ConvertRule(rule, word, params);
    }

    /** 字段信息 **/
    // cashBalance: ${cashBalance}    -> @nvl(0) -> @divide(10000,2) -> @append(万元)
    protected static class FieldData implements FieldInfo {
        /** 配置字段 (模板中冒号左侧的字段名) **/
        protected final String configField;
        /** 查找目标字段 (模板中冒号右侧的字段名) **/
        protected final String targetField;
        /** 转换规则 **/
        protected final List<FieldRule> converters;

        protected FieldData(String configField, String targetField) {
            this(configField, targetField, null);
        }

        protected FieldData(String configField, String targetField, List<FieldRule> converters) {
            this.configField = configField;
            this.targetField = targetField;
            this.converters = converters;
        }

        @Override
        public String getConfigField() {
            return configField;
        }

        @Override
        public String getTargetField() {
            return targetField;
        }

        @Override
        public List<FieldRule> getConverters() {
            return converters;
        }

        /** 判断是否存在指定类型的转换规则 **/
        @Override
        public boolean containsType(String ruleType) {
            if (VerifyTools.isBlank(converters)) {
                return false;
            }
            for (FieldRule converter : converters) {
                if (converter.getRuleType().equals(ruleType)) {
                    return true;
                }
            }
            return false;
        }

        @Override
        public String toString() {
            StringBuilder buffer = new StringBuilder();
            buffer.append(configField).append(':');
            if (VerifyTools.isNotBlank(targetField)) {
                buffer.append(' ').append(targetField);
            }
            if (VerifyTools.isNotBlank(converters)) {
                for (FieldRule converter : converters) {
                    buffer.append(" --> ").append(converter);
                }
            }
            return buffer.toString();
        }
    }

    /** 转换规则 **/
    protected static class ConvertRule implements FieldRule {
        private final String original;
        private final String ruleType;
        private final List<String> params;

        private ConvertRule(String original, String ruleType, List<String> params) {
            this.original = original;
            this.ruleType = ruleType;
            this.params = params;
        }

        @Override
        public String toString() {
            return original;
        }

        @Override
        public String getRuleType() {
            return ruleType;
        }

        @Override
        public List<String> getParams() {
            return params;
        }

        @Override
        public ConvertRule mockAs(String ruleType, List<String> params) {
            return new ConvertRule(original, ruleType, params);
        }
    }

}
