package com.gitee.qdbp.able.matches;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import com.gitee.qdbp.tools.utils.RuleTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 正则表达式替换
 *
 * @author zhaohuihua
 * @version 20200217
 */
public class RegexpStringReplacer implements StringReplacer {

    /** 匹配规则 **/
    private final Pattern pattern;
    /** 替换内容 **/
    private final String replacement;

    /**
     * 构造函数
     *
     * @param pattern 正则表达式
     * @param replacement 替换内容
     */
    public RegexpStringReplacer(String pattern, String replacement) {
        VerifyTools.requireNotBlank(pattern, "pattern");
        VerifyTools.requireNonNull(replacement, "replacement");
        this.pattern = Pattern.compile(pattern);
        this.replacement = replacement;
    }

    /**
     * 构造函数
     *
     * @param pattern 正则表达式
     * @param replacement 替换内容
     */
    public RegexpStringReplacer(Pattern pattern, String replacement) {
        VerifyTools.requireNonNull(pattern, "pattern");
        VerifyTools.requireNonNull(replacement, "replacement");
        this.pattern = pattern;
        this.replacement = replacement;
    }

    /**
     * 替换字符串
     * 
     * @param string 待替换的源字符串
     * @return 替换后的字符串
     */
    @Override
    public String replace(String string) {
        return pattern.matcher(string).replaceAll(replacement);
    }

    @Override
    public String toString() {
        return "regexp:" + pattern + " -- " + replacement;
    }

    /**
     * 解析文本替换规则<br>
     * // 年初现金替换为期初现金<br>
     * 年([初末])现金 -- 期$1现金<br>
     * // 分配股利、利润或偿付利息【所】支付的现金有时缺少“所”字<br>
     * (?<=所)支付的现金 -- 所支付的现金<br>
     *
     * @param pattern 规则内容
     * @return 规则对象
     */
    public static RegexpStringReplacer parseReplacer(String pattern) {
        return parseReplacer(pattern, " -- ");
    }

    /**
     * 解析文本替换规则<br>
     * // 年初现金替换为期初现金<br>
     * 年([初末])现金 -- 期$1现金<br>
     * // 分配股利、利润或偿付利息【所】支付的现金有时缺少“所”字<br>
     * (?<=所)支付的现金 -- 所支付的现金<br>
     *
     * @param pattern 规则内容
     * @param delimiter 分隔符
     * @return 规则对象
     */
    public static RegexpStringReplacer parseReplacer(String pattern, String delimiter) {
        int splitIndex = pattern.indexOf(delimiter);
        if (splitIndex < 0) {
            return null;
        }
        String source = StringTools.trimRight(pattern.substring(0, splitIndex));
        String target = StringTools.trimLeft(pattern.substring(splitIndex + delimiter.length()));
        if ("{null}".equals(target)) {
            target = "";
        }
        return new RegexpStringReplacer(source, target);
    }

    /**
     * 解析文本替换规则<br>
     * // 年初现金替换为期初现金<br>
     * 年([初末])现金 -- 期$1现金<br>
     * // 分配股利、利润或偿付利息【所】支付的现金有时缺少“所”字<br>
     * (?<=所)支付的现金 -- 所支付的现金<br>
     *
     * @param patterns 规则内容
     * @return 规则对象
     */
    public static WrapStringReplacer parseReplacers(List<String> patterns) {
        return parseReplacers(patterns, " -- ");
    }

    /**
     * 解析文本替换规则<br>
     * // 年初现金替换为期初现金<br>
     * 年([初末])现金 -- 期$1现金<br>
     * // 分配股利、利润或偿付利息【所】支付的现金有时缺少“所”字<br>
     * (?<=所)支付的现金 -- 所支付的现金<br>
     *
     * @param rules 规则内容
     * @param delimiter 分隔符
     * @return 规则对象
     */
    public static WrapStringReplacer parseReplacers(List<String> rules, String delimiter) {
        List<StringReplacer> replacers = new ArrayList<>();
        List<String> cleared = RuleTools.clearCommentLines(rules);
        for (String rule : cleared) {
            String trimmed = rule.trim();
            RegexpStringReplacer replacer = parseReplacer(trimmed, delimiter);
            if (replacer != null) {
                replacers.add(replacer);
            }
        }
        return new WrapStringReplacer(replacers);
    }
}
