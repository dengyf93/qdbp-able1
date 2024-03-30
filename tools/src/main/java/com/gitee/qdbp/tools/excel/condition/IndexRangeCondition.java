package com.gitee.qdbp.tools.excel.condition;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
public class IndexRangeCondition implements Serializable {

    /** 版本序列号 **/
    private static final long serialVersionUID = 1L;

    /** 日志对象 **/
    private static final Logger log = LoggerFactory.getLogger(IndexRangeCondition.class);

    /** Index列表 **/
    private List<Integer> indexs;

    private Integer min;

    private Integer max;

    public IndexRangeCondition(int... index) {
        this.indexs = new ArrayList<>();
        if (index != null) {
            for (int i : index) {
                addIndex(i);
            }
        }
    }

    /** 解析文本规则 **/
    public IndexRangeCondition(String text) {
        this(text, 0);
    }

    /** 解析文本规则 **/
    public IndexRangeCondition(String text, int startBy) {
        parse(text, startBy);
    }

    public boolean isEnable(int index) {
        if (indexs == null || indexs.isEmpty()) {
            return false;
        } else {
            return indexs.contains(index);
        }
    }

    public Integer getMin() {
        return min;
    }

    public Integer getMax() {
        return max;
    }

    private void parse(String text, int startBy) {
        if (VerifyTools.isBlank(text)) {
            return;
        }
        text = text.trim();
        if (VerifyTools.isBlank(text)) {
            return;
        }
        String[] digits = StringTools.split(text, '|');
        this.indexs = new ArrayList<>();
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
        this.indexs.add(index);
        if (min == null || min > index) {
            min = index;
        }
        if (max == null || max < index) {
            max = index;
        }
    }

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
}
