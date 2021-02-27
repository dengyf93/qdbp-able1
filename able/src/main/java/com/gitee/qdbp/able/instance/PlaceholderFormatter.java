package com.gitee.qdbp.able.instance;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.DateTools;
import com.gitee.qdbp.tools.utils.RandomTools;
import com.gitee.qdbp.tools.utils.StringTools;

/**
 * 占位符格式化工具类
 *
 * @author zhaohuihua
 * @version 20210227
 */
public class PlaceholderFormatter {

    private String startFlag = "{";
    private String endFlag = "}";
    private Replacer exceptional;
    private List<Replacer> replacers;

    public PlaceholderFormatter() {
        this(new ArrayList<Replacer>());
    }

    public PlaceholderFormatter(List<Replacer> replacers) {
        this.replacers = replacers;
    }

    public static PlaceholderFormatter defaults() {
        PlaceholderFormatter bean = new PlaceholderFormatter();
        bean.addReplacer(new UuidReplacer());
        bean.addReplacer(new RandomNumberReplacer());
        bean.addReplacer(new SuffixReplacer());
        bean.addReplacer(new PrefixReplacer());
        bean.addReplacer(TimeReplacer.defaults());
        bean.setExceptional(new ExceptionalReplacer());
        return bean;
    }

    /** 格式化字符串 **/
    public String format(String string, Map<String, Object> data) {
        Map<String, Object> realData = data != null ? data : new HashMap<String, Object>();
        Map<String, Object> context = new HashMap<>();
        context.put("now", new Date());

        StringBuilder buffer = new StringBuilder();
        int index = 0;
        while (index < string.length()) {
            int startIndex = string.indexOf(startFlag, index);
            if (startIndex < 0) {
                break;
            }
            int endIndex = string.indexOf(endFlag, startIndex + startFlag.length());
            if (endIndex < 0) {
                break;
            }
            if (startIndex > index) {
                buffer.append(string.substring(index, startIndex));
            }
            String placeholder = string.substring(startIndex + startFlag.length(), endIndex);
            if (realData.containsKey(placeholder)) {
                Object value = realData.get(placeholder);
                if (value == null && exceptional != null) {
                    value = exceptional.replace(placeholder, realData, context);
                }
                if (value != null) {
                    buffer.append(value);
                }
            } else {
                String replacement = null;
                for (Replacer replacer : replacers) {
                    String temp = replacer.replace(placeholder, realData, context);
                    if (temp != null) {
                        replacement = temp;
                        break;
                    }
                }
                if (replacement == null && exceptional != null) {
                    replacement = exceptional.replace(placeholder, realData, context);
                }
                if (replacement != null) {
                    buffer.append(replacement);
                }
            }
            index = endIndex + endFlag.length();
        }
        if (index < string.length()) {
            buffer.append(string.substring(index));
        }
        return buffer.toString();
    }

    /** 增加替换规则 **/
    public void addReplacer(Replacer... replacers) {
        for (Replacer item : replacers) {
            this.replacers.add(item);
        }
    }

    /** 设置例外处理器 **/
    public void setExceptional(Replacer replacer) {
        this.exceptional = replacer;
    }

    /** 设置语法标记 **/
    public void setSyntaxFlag(String startFlag, String endFlag) {
        this.startFlag = startFlag;
        this.endFlag = endFlag;
    }

    public static interface Replacer {

        String replace(String placeholder, Map<String, Object> data, Map<String, Object> context);
    }

    /** 随机数占位符处理类, 例如{random:10}替换为10位随机数 **/
    public static class RandomNumberReplacer implements Replacer {

        @Override
        public String replace(String placeholder, Map<String, Object> data, Map<String, Object> context) {
            if (!placeholder.startsWith("random:")) {
                return null;
            }
            int number = ConvertTools.toInteger(placeholder.substring("random:".length()));
            return RandomTools.generateNumber(number);
        }
    }

    /** UUID占位符处理类, 将{uuid}替换为UUID字符串 **/
    public static class UuidReplacer implements Replacer {

        protected boolean supports(String placeholder) {
            return "uuid".equalsIgnoreCase(placeholder);
        }

        @Override
        public String replace(String placeholder, Map<String, Object> data, Map<String, Object> context) {
            return supports(placeholder) ? RandomTools.generateUuid().toLowerCase() : null;
        }
    }

    /** 时间占位符处理类, 例如{yyyy}替换为当前年份, {yyyyMMdd}替换为当前年月日 **/
    public static class TimeReplacer implements Replacer {

        private List<String> formats = new ArrayList<>();

        public TimeReplacer() {
        }

        public static TimeReplacer defaults() {
            TimeReplacer replacer = new TimeReplacer();
            replacer.addFormat("yyyy,MM,dd,HH,mm,ss,SSS,yyyyMM,yyyyMMdd,HHmmss,HHmmssSSS");
            replacer.addFormat("yyyyMMddHHmmss,yyyyMMddHHmmssSSS");
            replacer.addFormat("yy,yyMM,yyMMdd,yyMMddHHmmss,yyMMddHHmmssSSS");
            return replacer;
        }

        public void addFormat(String string) {
            String[] array = StringTools.split(string, ',');
            for (String item : array) {
                this.formats.add(item);
            }
        }

        protected boolean supports(String placeholder) {
            return formats.contains(placeholder);
        }

        @Override
        public String replace(String placeholder, Map<String, Object> data, Map<String, Object> context) {
            if (!supports(placeholder)) {
                return null;
            }
            Date now;
            if (context.containsKey("now")) {
                now = (Date) context.get("now");
            } else {
                context.put("now", now = new Date());
            }
            return DateTools.format(now, placeholder);
        }
    }

    /** 取前缀, 例如{id:prefix:3}, 取ID的前三位 **/
    public static class PrefixReplacer extends SubstringReplacer {

        public PrefixReplacer() {
            super(":prefix:");
        }

        @Override
        protected String substring(String string, int number) {
            return string.substring(0, number);
        }
    }

    /** 取后缀, 例如{id:suffix:3}, 取ID的后三位 **/
    public static class SuffixReplacer extends SubstringReplacer {

        public SuffixReplacer() {
            super(":suffix:");
        }

        @Override
        protected String substring(String string, int number) {
            return string.substring(string.length() - number);
        }
    }

    public abstract static class SubstringReplacer implements Replacer {

        private String keyword;

        public SubstringReplacer(String keyword) {
            this.keyword = keyword;
        }

        protected abstract String substring(String string, int number);

        @Override
        public String replace(String placeholder, Map<String, Object> data, Map<String, Object> context) {
            // id:suffix:3 or id:prefix:3
            int index = placeholder.indexOf(keyword);
            if (index <= 0) {
                return null;
            }
            String fieldName = placeholder.substring(0, index);
            Object value = data.get(fieldName);
            if (value == null) {
                return "";
            }
            String string = value.toString();
            int number = ConvertTools.toInteger(placeholder.substring(index + keyword.length()));
            if (string.length() <= number) {
                return string;
            } else {
                return substring(string, number);
            }
        }
    }

    /** 例外处理器, 返回null字符串 **/
    public static class ExceptionalReplacer implements Replacer {

        @Override
        public String replace(String placeholder, Map<String, Object> data, Map<String, Object> context) {
            return "null";
        }
    }
}
