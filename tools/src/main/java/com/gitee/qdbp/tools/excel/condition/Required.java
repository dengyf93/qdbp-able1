package com.gitee.qdbp.tools.excel.condition;

import java.io.Serializable;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 必填字段配置解析
 *
 * @author zhaohuihua
 * @version 160805
 */
public class Required implements Serializable {

    /** 版本序列号 **/
    private static final long serialVersionUID = 1L;

    /** 字段名 **/
    private final String name;

    /** 是不是必填字段 **/
    private final boolean required;

    public Required(String name, boolean required) {
        this.name = name;
        this.required = required;
    }

    /** 获取字段名 **/
    public String getName() {
        return name;
    }

    /** 是不是必填字段 **/
    public boolean isRequired() {
        return required;
    }

    public static Required of(String text) {
        VerifyTools.requireNotBlank(text, "text");

        // 星号开头或(*)结尾的字段为必填字段
        // * 姓名
        // 姓名 (*)
        text = text.trim();
        if (text.charAt(0) == '*') {
            String field = text.substring(1);
            return new Required(field.trim(), true);
        }
        String suffix = "(*)";
        if (text.endsWith(suffix)) {
            String field = text.substring(0, text.length() - suffix.length());
            return new Required(field.trim(), true);
        }
        return new Required(text, false);
    }

    public String toString() {
        if (name == null) {
            return "null";
        } else {
            return name + (required ? "(*)" : "");
        }
    }
}
