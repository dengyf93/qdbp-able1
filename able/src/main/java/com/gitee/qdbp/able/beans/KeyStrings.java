package com.gitee.qdbp.able.beans;

import java.util.ArrayList;
import java.util.Map;

/**
 * KeyString类的数组
 *
 * @author zhaohuihua
 * @version 20230129
 */
public class KeyStrings extends ArrayList<KeyString> {
    private static final long serialVersionUID = -2726116922920104529L;

    public Map<String, String> asMap() {
        return KeyString.toMap(this);
    }

    public Map<String, Object> asJson() {
        return KeyString.toMap(this);
    }
}
