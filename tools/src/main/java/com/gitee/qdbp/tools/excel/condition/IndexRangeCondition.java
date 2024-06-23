package com.gitee.qdbp.tools.excel.condition;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.gitee.qdbp.able.beans.Copyable;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 序号范围配置类<br>
 * 配置规则: 1|2|5-8|12<br>
 *
 * @author zhaohuihua
 * @version 160805
 */
public class IndexRangeCondition implements Copyable, Serializable {

    /** 版本序列号 **/
    private static final long serialVersionUID = 1L;

    /** 日志对象 **/
    private static final Logger log = LoggerFactory.getLogger(IndexRangeCondition.class);

    /** Index列表 (从0开始) **/
    private final List<Integer> indexes = new ArrayList<>();

    /** Index最小值 (从0开始) **/
    private Integer min;

    /** Index最大值 (从0开始) **/
    private Integer max;

    /** 构造函数 **/
    public IndexRangeCondition() {
    }

    /** 构造函数 **/
    public IndexRangeCondition(int... index) {
        if (index != null) {
            for (int i : index) {
                addIndex(i);
            }
        }
    }

    /** 构造函数 **/
    public IndexRangeCondition(List<Integer> index) {
        if (index != null) {
            for (int i : index) {
                addIndex(i);
            }
        }
    }

    /** 从文本构造序号范围对象 **/
    public IndexRangeCondition(String text) {
        this(text, 0);
    }

    /**
     * 从文本构造序号范围对象
     *
     * @param text 序号文本, 如: 1|2|5-8|12
     * @param startBy 传入的序号从几开始
     */
    public IndexRangeCondition(String text, int startBy) {
        parse(text, startBy);
    }

    /**
     * 判断给定序号是否在范围内
     *
     * @param index 序号 (从0开始)
     * @return 是否在范围内
     */
    public boolean isEnable(int index) {
        if (indexes.isEmpty()) {
            return false;
        } else {
            return indexes.contains(index);
        }
    }

    /** Index最小值 **/
    public Integer getMin() {
        return min;
    }

    /** Index最大值 **/
    public Integer getMax() {
        return max;
    }

    /**
     * 解析文本序号范围
     *
     * @param text 序号文本, 如: 1|2|5-8|12
     * @param startBy 传入的序号从几开始, 如配置时从1开始, 内部以0开始, 那么startBy=1
     */
    private void parse(String text, int startBy) {
        if (VerifyTools.isBlank(text)) {
            return;
        }
        text = text.trim();
        if (VerifyTools.isBlank(text)) {
            return;
        }
        String[] digits = StringTools.split(text, '|');
        for (String digit : digits) {
            if (StringTools.isDigit(digit)) {
                addIndex(ConvertTools.toInteger(digit) - startBy);
                continue;
            }
            String[] ranges = StringTools.split(digit, '-');
            if (ranges.length != 2 || !StringTools.isDigit(ranges[0]) || !StringTools.isDigit(ranges[1])) {
                log.warn("ExcelIndexError: " + digit);
                continue;
            }
            int start = ConvertTools.toInteger(ranges[0]) - startBy;
            int end = ConvertTools.toInteger(ranges[1]) - startBy;
            if (start > end) {
                int temp = start;
                start = end;
                end = temp;
            }
            for (int i = start; i <= end; i++) {
                addIndex(i);
            }
        }
    }

    private void addIndex(int index) {
        this.indexes.add(index);
        if (min == null || min > index) {
            min = index;
        }
        if (max == null || max < index) {
            max = index;
        }
    }

    /**
     * 增加内部变量的值
     *
     * @param delta 增量值
     */
    public void increment(int delta) {
        for (int i = 0; i < indexes.size(); i++) {
            Integer index = indexes.get(i);
            if (index != null) {
                indexes.set(i, index + delta);
            }
        }
        if (min != null) {
            min += delta;
        }
        if (max != null) {
            max += delta;
        }
    }

    @Override
    public String toString() {
        if (this.min == null && this.max == null) {
            return "[]";
        } else if (this.min == null) {
            return "[" + this.max + "]";
        } else if (this.max == null) {
            return "[" + this.min + "]";
        } else {
            if (this.min.equals(max)) {
                return "[" + this.min + "]";
            } else {
                return "[" + this.min + "," + this.max + "]";
            }
        }
    }

    @Override
    public IndexRangeCondition copy() {
        return new IndexRangeCondition(indexes);
    }
}
