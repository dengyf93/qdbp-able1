package com.gitee.qdbp.able.model.entry;

import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.tools.utils.ReflectTools;

/**
 * 父容器为Object的字段项变量
 *
 * @author zhaohuihua
 * @version 20230527
 * @since 5.6.0
 */
public class ObjectEntryItem extends BaseEntryItem {

    private final Object object;

    public ObjectEntryItem(Object object) {
        this.object = object;
    }

    @Override
    public boolean isCollection() {
        return false;
    }

    public ObjectEntryItem init(String key, String name, Object value) {
        super.init(key, name, value);
        return this;
    }

    @Override
    public void resetValue(Object value) {
        if (object != null) {
            ReflectTools.setFieldValue(object, name, value);
            this.value = value;
        } else {
            throw new ServiceException(ResultCode.UNSUPPORTED_OPERATION)
                    .setDetails("Cannot set field value for null, --> " + key);
        }
    }

}