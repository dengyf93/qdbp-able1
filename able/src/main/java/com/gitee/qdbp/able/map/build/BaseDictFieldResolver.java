package com.gitee.qdbp.able.map.build;

import java.util.Collection;
import java.util.Map;
import com.gitee.qdbp.able.beans.KeyString;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.able.result.ResultCode;
import com.gitee.qdbp.able.map.build.MapBuilder.BatchItem;
import com.gitee.qdbp.able.map.build.MapBuilder.BatchResolver;
import com.gitee.qdbp.able.map.build.MapBuilder.BatchResult;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldContext;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldRule;
import com.gitee.qdbp.tools.utils.MapTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 批量查询字典
 *
 * @author zhaohuihua
 * @version 20250525
 */
public abstract class BaseDictFieldResolver implements BatchResolver<String, KeyString> {

    // @dict(GENDER)
    @Override
    public BatchItem<String, KeyString> resolveFieldValue(Object fieldValue, FieldRule rule, FieldContext context) {
        if (VerifyTools.isBlank(fieldValue)) {
            return null;
        }
        if (rule.getParams() == null || rule.getParams().size() != 1) {
            String msg = "{} convert rule format error, the correct format is @dict(GENDER)";
            throw new ServiceException(ResultCode.SYSTEM_CONFIG_ERROR).setDetails(msg, rule);
        }
        String ruleType = rule.getRuleType();
        String dictType = rule.getParams().get(0);
        String dictValue = fieldValue.toString();
        return new DictBatchItem(ruleType, new KeyString(dictType, dictValue));
    }

    @Override
    public BatchResult<String, KeyString> resolveFieldValues(String key, Collection<KeyString> values) {
        Map<String, Map<String, Object>> map = queryFieldValue(key, values);
        return new DictBatchResult(map);
    }

    /** 批量查询字段值 **/
    protected abstract Map<String, Map<String, Object>> queryFieldValue(String key, Collection<KeyString> values);

    /** 表字段批量查询项 **/
    protected static class DictBatchItem implements BatchItem<String, KeyString> {

        private final String groupKey;
        private final KeyString fieldValue;

        public DictBatchItem(String groupKey, KeyString fieldValue) {
            this.groupKey = groupKey;
            this.fieldValue = fieldValue;
        }

        @Override
        public String getGroupKey() {
            return groupKey;
        }

        @Override
        public KeyString getFieldValue() {
            return fieldValue;
        }
    }

    /**
     * 表格查询结果
     *
     * @author zhaohuihua
     * @version 20250525
     */
    protected static class DictBatchResult implements BatchResult<String, KeyString> {

        private final Map<String, Map<String, Object>> container;

        public DictBatchResult(Map<String, Map<String, Object>> container) {
            this.container = container;
        }

        @Override
        public String resolveFieldValue(String key, KeyString group) {
            String dictKey = StringTools.concat('.', group.getKey(), group.getValue());
            return MapTools.getString(container, dictKey);
        }
    }

}