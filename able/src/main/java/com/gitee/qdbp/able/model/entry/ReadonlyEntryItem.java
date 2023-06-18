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

    private final boolean isCollection;

    public ReadonlyEntryItem(Object object, boolean isCollection) {
        this.object = object;
        this.isCollection = isCollection;
    }

    @Override
    public boolean isCollection() {
        return isCollection;
    }

    public ReadonlyEntryItem init(String key, String name, Object value) {
        super.init(key, name, value);
        return this;
    }

    @Override
    public void resetValue(Object value) {
        String className = (object == null ? null : object.getClass().getSimpleName());
        throw new ServiceException(ResultCode.UNSUPPORTED_OPERATION)
                .setDetails("Cannot set field value for " + className + ", --> " + key);
    }
}