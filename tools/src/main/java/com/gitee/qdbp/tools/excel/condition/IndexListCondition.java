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
 * 序号列表配置类<br>
 * 配置规则: * 表示全部<br>
 * 配置规则: 1|2|5-8|12<br>
 * 配置规则: !1 表示排除第1个<br>
 * 配置规则: !1|3|5 表示排除第1/3/5个<br>
 *
 * @author zhaohuihua
 * @version 160805
 */
public class IndexListCondition implements Serializable {

    /** 版本序列号 **/
    private static final long serialVersionUID = 1L;

    /** 日志对象 **/
    private static final Logger log = LoggerFactory.getLogger(IndexListCondition.class);

    /** 是不是全部允许 **/
    private boolean all = false;

    /** 是不是排除法 **/
    private boolean exclude = false;

    /** Index列表 **/
    private List<Integer> indexs;

    /** 默认全部允许 **/
    public IndexListCondition() {
        this.all = true;
    }

    public IndexListCondition(boolean exclude, int... index) {
        this.exclude = exclude;
        this.indexs = new ArrayList<>();
        for (int i : index) {
            this.indexs.add(i);
        }
    }

    public IndexListCondition(int... index) {
        this(false, index);
    }

    /** 解析文本规则 **/
    public IndexListCondition(String text) {
        this(text, 0);
    }

    /** 解析文本规则 **/
    public IndexListCondition(String text, int startBy) {
        parse(text, startBy);
    }

    public boolean isEnable(int index) {
        if (all) {
            return true;
        } else if (indexs == null) {
            return false;
        } else if (exclude) {
            return !indexs.contains(index);
        } else {
            return indexs.contains(index);
        }
    }

    private void parse(String text, int startBy) {
        if (VerifyTools.isBlank(text)) {
            return;
        }
        text = text.trim();
        if (VerifyTools.isBlank(text)) {
            return;
        }
        if ("*".equals(text)) {
            this.all = true;
            return;
        }

        // 以感叹号开头的, 是排除规则
        if (text.charAt(0) == '!') {
            exclude = true;
            text = text.substring(1).trim();
        }
        String[] digits = StringTools.split(text, '|');
        List<Integer> indexes = new ArrayList<>();
        for (String digit : digits) {
            if (StringTools.isDigit(digit)) {
                indexes.add(ConvertTools.toInteger(digit) - startBy);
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
                indexes.add(i);
            }
        }
        this.indexs = indexes;
    }

    public String toString() {
        if (all) {
            return "*";
        } else {
            return (exclude ? "exclude" : "include") + "[" + ConvertTools.joinToString(indexs) + "]";
        }
    }
}
