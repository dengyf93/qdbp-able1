package com.gitee.qdbp.able.instance;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.beans.ModifyStatus;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.DateTools;
import com.gitee.qdbp.tools.utils.MapTools;
import com.gitee.qdbp.tools.utils.RandomTools;
import com.gitee.qdbp.tools.utils.StringTools;

/**
 * 占位符格式化工具类
 *
 * @author zhaohuihua
 * @version 20210227
 */
public class PlaceholderFormatter {

    /** 默认实例 **/
    public static final PlaceholderFormatter me;
    static {
        me = defaults();
        me.modifyStatus.setModifiable(false);
    }

    /** 占位符开始标记 **/
    private String startFlag = "{";
    /** 占位符结束标记 **/
    private String endFlag = "}";
    /** 例外处理器 **/
    private Replacer exceptional;
    /** 替换类集合, 后加入的优先级高 **/
    private final List<Replacer> replacers;
    /** 修改状态 **/
    private final ModifyStatus modifyStatus = new ModifyStatus();

    /** 构造函数 **/
    public PlaceholderFormatter() {
        // 兼容jdk7
        this(new ArrayList<Replacer>());
    }

    /** 构造函数 **/
    public PlaceholderFormatter(List<Replacer> replacers) {
        this.replacers = replacers;
    }

    /** 创建默认实例 **/
    public static PlaceholderFormatter defaults() {
        PlaceholderFormatter bean = new PlaceholderFormatter();
        bean.addReplacer(new UuidReplacer());
        bean.addReplacer(new RandomNumberReplacer());
        bean.addReplacer(new SuffixReplacer());
        bean.addReplacer(new PrefixReplacer());
        bean.addReplacer(DatePartsReplacer.defaults());
        bean.addReplacer(DateFormatReplacer.defaults());
        bean.setExceptional(new ExceptionalReplacer());
        return bean;
    }

    /** 设置修改状态 **/
    public void setModifiable(boolean modifiable) {
        this.modifyStatus.setModifiable(modifiable);
    }

    /** 格式化字符串 **/
    public String format(String string, Map<String, Object> data) {
        Map<String, Object> realData = data;
        if (data == null) {
            realData = new HashMap<>();
        }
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
                buffer.append(string, index, startIndex);
            }
            String placeholder = string.substring(startIndex + startFlag.length(), endIndex);
            if (MapTools.containsKey(realData, placeholder)) {
                Object value = MapTools.getValue(realData, placeholder);
                if (value == null && exceptional != null) {
                    value = exceptional.replace(placeholder, realData, context);
                }
                if (value != null) {
                    buffer.append(value);
                }
            } else {
                String replacement = null;
                // 后加入的优先级高
                for (int i = replacers.size() - 1; i >= 0; i--) {
                    Replacer replacer = replacers.get(i);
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
        this.modifyStatus.checkModifiable();
        for (Replacer replacer : replacers) {
            this.replacers.add(replacer);
            if (replacer instanceof ModifiableReplacer) {
                ((ModifiableReplacer) replacer).setModifyStatus(this.modifyStatus);
            }
        }
    }

    /** 设置例外处理器 **/
    public void setExceptional(Replacer replacer) {
        this.modifyStatus.checkModifiable();
        this.exceptional = replacer;
        if (replacer instanceof ModifiableReplacer) {
            ((ModifiableReplacer) replacer).setModifyStatus(this.modifyStatus);
        }
    }

    /** 设置语法标记 **/
    public void setSyntaxFlag(String startFlag, String endFlag) {
        this.modifyStatus.checkModifiable();
        this.startFlag = startFlag;
        this.endFlag = endFlag;
    }

    /** 查找当前时间 **/
    protected static Date findNowValue(Map<String, Object> data, Map<String, Object> context) {
        Date now;
        if (data.containsKey("now") && data.get("now") instanceof Date) {
            now = (Date) data.get("now");
        } else if (context.containsKey("now")) {
            now = (Date) context.get("now");
        } else {
            context.put("now", now = new Date());
        }
        return now;
    }

    /**
     * 占位符替换接口
     *
     * @author zhaohuihua
     * @version 20210227
     */
    public interface Replacer {

        String replace(String placeholder, Map<String, Object> data, Map<String, Object> context);
    }

    /**
     * 可变的占位符替换接口 (提供检查修改状态的方法, 防止作为全局变量时被修改)
     *
     * @author zhaohuihua
     * @version 20210227
     */
    public static abstract class ModifiableReplacer implements Replacer {

        /** 修改状态 **/
        private ModifyStatus modifyStatus;

        /** 设置修改状态对象 **/
        protected void setModifyStatus(ModifyStatus modifyStatus) {
            this.modifyStatus = modifyStatus;
        }

        /** 检查是否可修改 **/
        protected void checkModifiable() {
            if (this.modifyStatus != null) {
                this.modifyStatus.checkModifiable();
            }
        }
    }

    /** 随机数占位符处理类, 例如{random:10}替换为10位随机数 **/
    public static class RandomNumberReplacer implements Replacer {

        @Override
        public String replace(String placeholder, Map<String, Object> data, Map<String, Object> context) {
            if (!placeholder.startsWith("random:")) {
                return null;
            }
            String suffix = placeholder.substring("random:".length());
            if (!StringTools.isDigit(suffix)) {
                return null;
            }
            int number = ConvertTools.toInteger(suffix);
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
            return supports(placeholder) ? RandomTools.generateUuid() : null;
        }
    }

    /** 日期时间命名参数占位符处理类, 例如{year}替换为当前年份, {month}替换为当前月份 **/
    public static class DatePartsReplacer extends ModifiableReplacer {

        private final Map<String, String> dateParts = new LinkedHashMap<>();

        public static DatePartsReplacer defaults() {
            DatePartsReplacer replacer = new DatePartsReplacer();
            replacer.addParts("year", "yyyy");
            replacer.addParts("month", "MM");
            replacer.addParts("day", "dd");
            replacer.addParts("hour", "HH");
            replacer.addParts("minute", "mm");
            replacer.addParts("second", "ss");
            replacer.addParts("millis", "SSS");
            replacer.addParts("millisecond", "SSS");
            return replacer;
        }

        /** 增加日期模式 **/
        public void addParts(String key, String pattern) {
            this.checkModifiable();
            this.dateParts.put(key, pattern);
        }

        /** 判断是否支持指定占位符 **/
        protected boolean supports(String placeholder) {
            return dateParts.containsKey(placeholder);
        }

        @Override
        public String replace(String placeholder, Map<String, Object> data, Map<String, Object> context) {
            if (!supports(placeholder)) {
                return null;
            }
            Date now = findNowValue(data, context);
            String pattern = dateParts.get(placeholder);
            return DateTools.format(now, pattern);
        }
    }

    /** 日期时间占位符处理类, 例如{yyyy}替换为当前年份, {yyyyMMdd}替换为当前年月日 **/
    public static class DateFormatReplacer extends ModifiableReplacer {

        private final List<String> patterns = new ArrayList<>();

        public static DateFormatReplacer defaults() {
            DateFormatReplacer replacer = new DateFormatReplacer();
            replacer.addPattern("yyyy,MM,dd,HH,mm,ss,SSS,yyyyMM,yyyyMMdd,HHmmss,HHmmssSSS");
            replacer.addPattern("yyyyMMddHHmmss,yyyyMMddHHmmssSSS");
            replacer.addPattern("yy,yyMM,yyMMdd,yyMMddHHmmss,yyMMddHHmmssSSS");
            return replacer;
        }

        /** 增加日期模式 **/
        public void addPattern(String string) {
            this.checkModifiable();
            this.patterns.addAll(StringTools.splits(string, ','));
        }

        /** 判断是否支持指定占位符 **/
        protected boolean supports(String placeholder) {
            return patterns.contains(placeholder);
        }

        @Override
        public String replace(String placeholder, Map<String, Object> data, Map<String, Object> context) {
            if (!supports(placeholder)) {
                return null;
            }
            Date now = findNowValue(data, context);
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

    /** 字符串截取处理类, id:suffix:3 or id:prefix:3 **/
    public abstract static class SubstringReplacer implements Replacer {

        private final String keyword;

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
