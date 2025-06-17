package com.gitee.qdbp.able.map.build;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import com.gitee.qdbp.able.annotations.Supports;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldContext;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldResolver;
import com.gitee.qdbp.able.map.build.MapBuilder.FieldRule;
import com.gitee.qdbp.tools.codec.Base58Tools;
import com.gitee.qdbp.tools.codec.Base64Tools;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.JsonTools;

/**
 * 对象转换为字符串
 *
 * @author zhaohuihua
 * @version 20250615
 */
@Supports({"toString", "toJsonString", "toBase64String", "toBase58String"})
public class FieldResolverForToString implements FieldResolver {

    /** 默认实例 **/
    public static final FieldResolverForToString defaults = new FieldResolverForToString();

    /**
     * 对象转换为字符串
     *
     * @param fieldValue 字段值
     * @param rule 转换规则
     * @param context 上下文对象
     * @return 解析后的字段值
     */
    // @toString() / @toJsonString() / @toBase64String() / @toBase58String()
    public Object resolveFieldValue(Object fieldValue, FieldRule rule, FieldContext context) {
        if (fieldValue == null) {
            return null;
        }
        switch (rule.getRuleType()) {
            case "toString":
                return fieldValue.toString();
            case "toJsonString":
                return JsonTools.toJsonString(fieldValue);
            case "toBase64String": {
                byte[] bytes = objectToBytes(fieldValue);
                return Base64Tools.encode(bytes);
            }
            case "toBase58String": {
                byte[] bytes = objectToBytes(fieldValue);
                return Base58Tools.encode(bytes);
            }
            default: {
                return fieldValue.toString();
            }
        }
    }

    protected byte[] objectToBytes(Object object) {
        if (object instanceof Integer) {
            return ByteBuffer.allocate(4).putInt((Integer) object).array();
        } else if (object instanceof Long) {
            return ByteBuffer.allocate(8).putLong((Long) object).array();
        } else if (object instanceof Short) {
            return ByteBuffer.allocate(2).putShort((Short) object).array();
        } else if (object instanceof Byte) {
            return ByteBuffer.allocate(1).put((Byte) object).array();
        } else if (object instanceof Float) {
            return ByteBuffer.allocate(4).putFloat((Float) object).array();
        } else if (object instanceof Double) {
            return ByteBuffer.allocate(8).putDouble((Double) object).array();
        } else if (object instanceof Boolean) {
            return ByteBuffer.allocate(1).put((Boolean) object ? (byte) 1 : (byte) 0).array();
        } else if (object instanceof Character) {
            return ByteBuffer.allocate(2).putChar((Character) object).array();
        } else if (object instanceof BigInteger) {
            return ((BigInteger) object).toByteArray();
        } else if (object instanceof BigDecimal) {
            return ((BigDecimal) object).toPlainString().getBytes(StandardCharsets.UTF_8);
        } else {
            String string = ConvertTools.toString(object, true);
            return string.getBytes(StandardCharsets.UTF_8);
        }
    }
}