package com.gitee.qdbp.able.jdbc.condition;

import com.gitee.qdbp.tools.utils.VerifyTools;

class InnerUtils {

    public static boolean isBlank(Object... fieldValues) {
        if (fieldValues == null) {
            return true;
        } else if (fieldValues.length == 0) {
            return true;
        } else {
            for (Object object : fieldValues) {
                if (VerifyTools.isNotBlank(object)) {
                    return false;
                }
            }
            return true;
        }
    }
}
