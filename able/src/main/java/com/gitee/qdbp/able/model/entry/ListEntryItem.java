package com.gitee.qdbp.able.model.entry;

import java.util.Collection;
import java.util.List;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.result.ResultCode;

/**
 * 父容器为List的字段项变量
 *
 * @author zhaohuihua
 * @version 20230527
 * @since 5.6.0
 */
public class ListEntryItem extends BaseEntryItem {

    private final Collection<?> list;
    private int index;

    public ListEntryItem(Collection<?> list) {
        this.list = list;
    }

    @Override
    public boolean isCollection() {
        return true;
    }

    public ListEntryItem init(String path, String name, int index, Object value) {
        super.init(path, name, value);
        this.index = index;
        return this;
    }

    @Override
    public void resetValue(Object value) {
        if (this.list instanceof List) {
            int i = this.index >= 0 ? this.index : this.list.size() + this.index;
            @SuppressWarnings("unchecked")
            List<Object> objects = (List<Object>) this.list;
            objects.set(i, value);
            this.value = value;
        } else {
            throw new ServiceException(ResultCode.UNSUPPORTED_OPERATION)
                    .setDetails("Cannot set value, collection real type is " + list.getClass() + ", --> " + key);
        }
    }

}