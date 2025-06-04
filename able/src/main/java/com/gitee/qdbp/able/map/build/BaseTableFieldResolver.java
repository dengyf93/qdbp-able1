package com.gitee.qdbp.able.map.build;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.able.map.build.MapBuilder.BatchItem;
import com.gitee.qdbp.able.map.build.MapBuilder.BatchResolver;
import com.gitee.qdbp.able.map.build.MapBuilder.BatchResult;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldContext;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldRule;
import com.gitee.qdbp.able.map.build.MapBuilder.QueryKey;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 批量从数据库查询
 *
 * @author zhaohuihua
 * @version 20250525
 */
public abstract class BaseTableFieldResolver implements BatchResolver<QueryKey, String> {

    // @table(SYS_USER, id, realName)
    @Override
    public BatchItem<QueryKey, String> resolveFieldValue(Object fieldValue, FieldRule rule, FieldContext context) {
        if (VerifyTools.isBlank(fieldValue)) {
            return null;
        }
        if (rule.getParams() == null || rule.getParams().size() != 3) {
            String msg = "{} convert rule format error, the correct format is @table(TABLE, codeField, textField)";
            throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR).setDetails(msg, rule);
        }
        String tableName = rule.getParams().get(0);
        String codeField = rule.getParams().get(1);
        String textField = rule.getParams().get(2);
        QueryKey groupKey = new SimpleQueryKey(tableName, codeField, textField);
        return new TableBatchItem(groupKey, fieldValue.toString());
    }

    @Override
    public BatchResult<QueryKey, String> resolveFieldValues(QueryKey key, Collection<String> values) {
        Map<String, Object> map = queryFieldValue(key, values);
        return new TableBatchResult(map);
    }

    /** 批量查询字段值 **/
    protected abstract Map<String, Object> queryFieldValue(QueryKey key, Collection<String> values);

    /** 表字段批量查询项 **/
    protected static class TableBatchItem implements BatchItem<QueryKey, String> {

        private final QueryKey groupKey;
        private final String fieldValue;

        public TableBatchItem(QueryKey groupKey, String fieldValue) {
            this.groupKey = groupKey;
            this.fieldValue = fieldValue;
        }

        @Override
        public QueryKey getGroupKey() {
            return groupKey;
        }

        @Override
        public String getFieldValue() {
            return fieldValue;
        }
    }

    /**
     * 表格查询结果
     *
     * @author zhaohuihua
     * @version 20250525
     */
    protected static class TableBatchResult implements BatchResult<QueryKey, String> {

        private final Map<String, Object> container;

        public TableBatchResult(Map<String, Object> container) {
            this.container = container;
        }

        @Override
        public Object resolveFieldValue(QueryKey key, String value) {
            return container.get(value);
        }
    }

    /**
     * 表信息
     *
     * @author zhaohuihua
     * @version 20250525
     */
    protected static class SimpleQueryKey implements QueryKey {

        /** 数据类型 **/
        private final String dataType;
        /** 编号字段名 **/
        private final String codeField;
        /** 文本字段名 **/
        private final String textField;

        public SimpleQueryKey(String dataType, String codeField, String textField) {
            this.dataType = dataType;
            this.codeField = codeField;
            this.textField = textField;
        }

        /** 表名 **/
        public String getDataType() {
            return dataType;
        }

        /** 编号字段名 **/
        public String getSourceField() {
            return codeField;
        }

        /** 文本字段名 **/
        public String getTargetField() {
            return textField;
        }

        @Override
        public int hashCode() {
            return Objects.hash(dataType, codeField, textField);
        }

        @Override
        public boolean equals(Object object) {
            if (this == object) {
                return true;
            }
            if (!(object instanceof SimpleQueryKey)) {
                return false;
            }
            SimpleQueryKey item = (SimpleQueryKey) object;
            return Objects.equals(dataType, item.dataType)
                    && Objects.equals(codeField, item.codeField)
                    && Objects.equals(textField, item.textField);
        }
    }
}