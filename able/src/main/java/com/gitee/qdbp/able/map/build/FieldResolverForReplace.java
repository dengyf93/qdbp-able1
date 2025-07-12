package com.gitee.qdbp.able.map.build;

import java.util.List;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.gitee.qdbp.able.annotations.Supports;
import com.gitee.qdbp.able.matches.StringReplacer;
import com.gitee.qdbp.tools.beans.MapPlus;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldContext;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldResolver;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldRule;
import com.gitee.qdbp.tools.parse.StringParser;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.StringTools;

/**
 * 字段值正则替换
 *
 * @author zhaohuihua
 * @version 20250510
 */
@Supports("replace")
public class FieldResolverForReplace implements FieldResolver {

    /** 日志对象 **/
    private static final Logger log = LoggerFactory.getLogger(FieldResolverForReplace.class);

    /** 默认实例 **/
    public static final FieldResolverForReplace defaults = new FieldResolverForReplace();

    /**
     * 字段值正则替换
     *
     * @param fieldValue 字段值
     * @param rule 转换规则
     * @param context 上下文对象
     * @return 解析后的字段值
     */
    // @replace(/^\d+[.、])\s*/ig, '') // 清除开头的数字序号
    // 支持JS格式的正则表达式, 两个斜杠之间是正则, i表示忽略大小写, g表示全局替换
    public Object resolveFieldValue(Object fieldValue, FieldRule rule, FieldContext context) {
        if (rule.getParams() == null || rule.getParams().size() != 2) {
            MapBuilder.FieldPair field = context.field();
            log.warn("{}: {} -> {} requires 2 params", field.getConfigField(), field.getTargetField(), rule);
            return fieldValue;
        }
        String string = ConvertTools.toString(fieldValue);
        StringReplacer replacer = parseStringReplacer(rule, context);
        return replacer.replace(string);
    }

    /** 解析并缓存正则表达式替换规则 **/
    protected StringReplacer parseStringReplacer(FieldRule rule, FieldContext context) {
        List<String> params = rule.getParams();
        String cacheKey = StringTools.concat(':', "StringReplacer", params.get(0), params.get(1));
        MapPlus variables = context.variables();
        if (variables.containsKey(cacheKey)) {
            // 缓存中已存在则直接返回
            return variables.getValue(cacheKey, StringReplacer.class);
        }
        // 解析规则参数
        String pattern = StringParser.unwrapQuotationMark(params.get(0));
        String replacement = StringParser.unwrapQuotationMark(params.get(1));
        if ("{null}".equals(replacement)) {
            replacement = "";
        } else if ("{space}".equals(replacement)) {
            replacement = " ";
        }
        // 缓存中没有则构造新的替换规则对象
        StringReplacer replacer = parseStringReplacer(pattern, replacement);
        variables.put(cacheKey, replacer);
        return replacer;
    }

    /** 解析正则表达式替换规则 **/
    protected StringReplacer parseStringReplacer(String pattern, String replacement) {
        if (!pattern.startsWith("/")) {
            Pattern regexp = Pattern.compile(pattern);
            return new RegexpReplacer(regexp, replacement, true);
        }
        int startIndex = 1;
        int endIndex = pattern.lastIndexOf('/');
        if (endIndex <= startIndex) {
            Pattern regexp = Pattern.compile(pattern);
            return new RegexpReplacer(regexp, replacement, true);
        }
        String suffix = pattern.substring(endIndex + 1).trim();
        String middle = pattern.substring(startIndex, endIndex);
        if (suffix.isEmpty() || StringTools.isNotExists("i", "g", "ig", "gi")) {
            Pattern regexp = Pattern.compile(pattern);
            return new RegexpReplacer(regexp, replacement, true);
        } else {
            int flags = suffix.contains("i") ? Pattern.CASE_INSENSITIVE : 0;
            Pattern regexp = Pattern.compile(middle, flags);
            boolean global = suffix.contains("g");
            return new RegexpReplacer(regexp, replacement, global);
        }
    }

    /**
     * 正则替换规则
     *
     * @author zhaohuihua
     * @version 20250412
     */
    private static class RegexpReplacer implements StringReplacer {
        private final Pattern pattern;
        private final String replacement;
        private final boolean global;

        protected RegexpReplacer(Pattern pattern, String replacement, boolean global) {
            this.pattern = pattern;
            this.replacement = replacement;
            this.global = global;
        }

        @Override
        public String replace(String string) {
            if (global) {
                return pattern.matcher(string).replaceAll(replacement);
            } else {
                return pattern.matcher(string).replaceFirst(replacement);
            }
        }
    }
}