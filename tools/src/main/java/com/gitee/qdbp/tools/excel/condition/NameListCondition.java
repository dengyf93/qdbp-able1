package com.gitee.qdbp.tools.excel.condition;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 名称列表配置类<br>
 * 配置规则: * 表示全部<br>
 * 配置规则: 开发|测试<br>
 * 配置规则: !说明|描述 表示排除<br>
 *
 * @author zhaohuihua
 * @version 160805
 */
public class NameListCondition implements Serializable {

    /** 版本序列号 **/
    private static final long serialVersionUID = 1L;

    /** 是不是全部允许 **/
    private boolean all = false;

    /** 是不是排除法 **/
    private boolean exclude = false;

    /** 名称列表 **/
    private List<String> names;

    /** 默认全部允许 **/
    public NameListCondition() {
        this.all = true;
    }

    public NameListCondition(boolean exclude, String... name) {
        this.exclude = exclude;
        this.names = new ArrayList<>();
        Collections.addAll(this.names, name);
    }

    /** 解析文本规则 **/
    public NameListCondition(String text) {
        parse(text);
    }

    public boolean isEnable(String name) {
        if (all) {
            return true;
        } else if (names == null) {
            return false;
        } else if (exclude) {
            return !names.contains(name.trim());
        } else {
            return names.contains(name.trim());
        }
    }

    private void parse(String text) {
        if (VerifyTools.isBlank(text)) {
            return;
        }
        text = text.trim();
        if (VerifyTools.isBlank(text)) {
            return;
        }

        if ("*".equals(text.trim())) {
            this.all = true;
            return;
        }

        // 以感叹号开头的, 是排除规则
        if (text.charAt(0) == '!') {
            exclude = true;
            text = text.substring(1).trim();
        }

        String[] digits = StringTools.split(text, '|');
        List<String> names = new ArrayList<>();
        for (String digit : digits) {
            names.add(digit.trim());
        }
        this.names = names;
    }

    public String toString() {
        if (all) {
            return "*";
        } else {
            return (exclude ? "exclude " : "include") + "[" + ConvertTools.joinToString(names) + "]";
        }
    }
}
