package com.gitee.qdbp.json.fastjson;

import java.lang.reflect.Type;
import java.util.Map;
import com.alibaba.fastjson.parser.DefaultJSONParser;
import com.alibaba.fastjson.parser.ParserConfig;
import com.alibaba.fastjson.parser.deserializer.JavaBeanDeserializer;

/**
 * 将Map填充至实体类的处理器
 *
 * @author zhaohuihua
 * @version 20211207
 */
public class MapFillToBeanHandler extends JavaBeanDeserializer {
    private final Object bean;

    private final ParserConfig config;

    public MapFillToBeanHandler(Object bean, ParserConfig config) {
        super(config, bean.getClass());
        this.bean = bean;
        this.config = config;
    }

    @Override
    public Object createInstance(DefaultJSONParser parser, Type type) {
        // 调用此方法时: JavaBeanDeserializer.createInstance(Map<String, Object> map, ParserConfig config)
        // 会调用本方法: createInstance(DefaultJSONParser parser, Type type)
        // 这里直接返回构造方法中传入的bean, 达到将map赋值给已知对象的目的
        return bean;
    }

    public Object createInstance(Map<String, Object> map) {
        try {
            return createInstance(map, config);
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }
}