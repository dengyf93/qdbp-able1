package com.gitee.qdbp.able.jdbc.model;

import java.io.Serializable;

/**
 * 数据库原生值(sysdate, CURRENT_TIMESTAMP等)
 *
 * @author zhaohuihua
 * @version 20200708
 */
public class DbRawValue implements Serializable {

    /** serialVersionUID **/
    private static final long serialVersionUID = 1L;

    private final String value;

    public DbRawValue(String value) {
        this.value = value;
    }

    public String toString() {
        return this.value;
    }
}
