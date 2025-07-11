package com.gitee.qdbp.able.map.build;

import java.util.List;
import com.gitee.qdbp.able.annotations.Supports;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldContext;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldResolver;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldRule;
import com.gitee.qdbp.tools.parse.StringParser;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 将数组连接为字符串
 *
 * @author zhaohuihua
 * @version 20250510
 */
@Supports("join")
public class FieldResolverForJoin implements FieldResolver {

    /** 默认实例 **/
    public static final FieldResolverForJoin defaults = new FieldResolverForJoin();

    /**
     * 将数组连接为字符串
     *
     * @param fieldValue 字段值
     * @param rule 转换规则
     * @param context 上下文对象
     * @return 解析后的字段值
     */
    // @join() / @join('|')
    public Object resolveFieldValue(Object fieldValue, FieldRule rule, FieldContext context) {
        if (VerifyTools.isCollection(fieldValue)) {
            List<Object> objects = ConvertTools.parseList(fieldValue);
            if (VerifyTools.isBlank(rule.getParams())) {
                return ConvertTools.joinToString(objects);
            } else {
                String param = rule.getParams().get(0);
                String separator = StringParser.unwrapQuotationMark(param);
                return ConvertTools.joinToString(objects, separator);
            }
        }
        return fieldValue;
    }

}