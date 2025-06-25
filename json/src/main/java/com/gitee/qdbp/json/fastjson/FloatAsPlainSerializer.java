package com.gitee.qdbp.json.fastjson;

import java.io.IOException;
import java.lang.reflect.Type;
import com.alibaba.fastjson.serializer.JSONSerializer;
import com.alibaba.fastjson.serializer.ObjectSerializer;
import com.alibaba.fastjson.serializer.SerializeWriter;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.gitee.qdbp.tools.utils.NumberTools;

/**
 * 将浮点数(float/double)转换为BigDecimal对象, 并调用toPlainString()方法输出为字符串, 防止科学计数法
 *
 * @author zhaohuihua
 * @version 20250625
 */
public class FloatAsPlainSerializer implements ObjectSerializer {

    public final static FloatAsPlainSerializer instance      = new FloatAsPlainSerializer();

    public void write(JSONSerializer serializer, Object object, Object fieldName, Type fieldType, int features) throws IOException {
        SerializeWriter out = serializer.out;

        if (object == null) {
            out.writeNull(features, SerializerFeature.WriteNullNumberAsZero.mask);
            return;
        }

        double doubleValue = (Double) object;

        if (Double.isNaN(doubleValue) || Double.isInfinite(doubleValue)) {
            out.writeNull();
        } else {
            String number = NumberTools.toPlainString(doubleValue);
            out.writeString(number);
        }
    }
}