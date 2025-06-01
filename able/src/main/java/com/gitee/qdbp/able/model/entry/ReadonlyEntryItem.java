package com.gitee.qdbp.able.model.entry;

import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.result.ResultCode;

/**
 * 父容器不可修改的字段项变量
 *
 * @author zhaohuihua
 * @version 20230527
 * @since 5.6.0
 */
public class ReadonlyEntryItem extends BaseEntryItem {

    private final Object object;

    public ReadonlyEntryItem(Object object, String key, String name, Object value) {
        super(key, name, value);
        this.object = object;
    }

    @Override
    public boolean inCollection() {
        return false;
    }

    @Override
    public void resetValue(Object value) {
        String className = (object == null ? null : object.getClass().getSimpleName());
        throw new ServiceException(ResultCode.UNSUPPORTED_OPERATION)
                .setDetails("Cannot set field value for " + className + ", --> " + key);
    }
}