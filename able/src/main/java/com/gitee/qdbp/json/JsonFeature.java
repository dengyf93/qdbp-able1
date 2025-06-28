package com.gitee.qdbp.json;

import java.io.Serializable;
import com.gitee.qdbp.able.beans.Copyable;
import com.gitee.qdbp.able.beans.ModifyStatus;

/**
 * Json特征配置
 *
 * @author zhaohuihua
 * @version 20211212
 */
public class JsonFeature {

    private JsonFeature() {
    }

    public static Serialization serialization() {
        return new Serialization();
    }

    public static Deserialization deserialization() {
        return new Deserialization();
    }

    /**
     * Json序列化的特征配置
     *
     * @author zhaohuihua
     * @version 20211212
     */
    public static class Serialization implements Copyable, Serializable {
        private static final long serialVersionUID = 176597457566019762L;
        private final ModifyStatus modifyStatus = new ModifyStatus();
        /** 是否处理循环引用 (设置为true就不会报错, 在fastjson下将会输出$ref, 在jackson下将会输出null) **/
        private boolean handleCircularReference = true;
        /** 字段名是否使用引号括起来 **/
        private boolean quoteFieldNames = true;
        /** 是否使用单引号 **/
        private boolean useSingleQuotes = false;
        /** 是否输出值为null的字段 **/
        private boolean writeNullValue = true;
        /** 输出枚举时是否使用toString **/
        private boolean writeEnumUsingToString = false;
        /** 序列化List类型数据时是否将null输出为空数组 **/
        private boolean writeNullListAsEmpty = false;
        /** 序列化String类型数据时是否将null输出为空字符串 **/
        private boolean writeNullStringAsEmpty = false;
        /** 序列化Number类型数据时是否将null输出为0 **/
        private boolean writeNullNumberAsZero = false;
        /** 序列化Boolean类型数据时是否将null输出为false **/
        private boolean writeNullBooleanAsFalse = false;
        /** 序列化float/double类型数据时是否使用toPlainString (即不使用科学计数法显示) **/
        private boolean writeFloatAsPlain = true;
        /** 序列化BigDecimal类型数据时是否使用toPlainString (即不使用科学计数法显示) **/
        private boolean writeBigDecimalAsPlain = true;
        /** 序列化Date类型数据时是否输出为long时间戳 **/
        private boolean writeDateAsTimestamp = false;
        /** 是否跳过transient修饰的字段 **/
        private boolean skipTransientField = true;
        /** 是否输出格式化后的Json字符串 **/
        private boolean prettyFormat = false;
        /** 日期格式 (writeDateAsTimestamp=false时生效) **/
        private String dateFormatPattern = "yyyy-MM-dd HH:mm:ss.SSS";

        /** 是否处理循环引用 (设置为true就不会报错, 在fastjson下将会输出$ref, 在jackson下将会输出null) **/
        public boolean isHandleCircularReference() {
            return handleCircularReference;
        }

        /** 是否处理循环引用 (设置为true就不会报错, 在fastjson下将会输出$ref, 在jackson下将会输出null) **/
        public Serialization setHandleCircularReference(boolean handleCircularReference) {
            this.modifyStatus.checkModifiable();
            this.handleCircularReference = handleCircularReference;
            return this;
        }

        /** 字段名是否使用引号括起来 **/
        public boolean isQuoteFieldNames() {
            return quoteFieldNames;
        }

        /** 字段名是否使用引号括起来 **/
        public Serialization setQuoteFieldNames(boolean quoteFieldNames) {
            this.modifyStatus.checkModifiable();
            this.quoteFieldNames = quoteFieldNames;
            return this;
        }

        /** 是否使用单引号 **/
        public boolean isUseSingleQuotes() {
            return useSingleQuotes;
        }

        /** 是否使用单引号 **/
        public Serialization setUseSingleQuotes(boolean useSingleQuotes) {
            this.modifyStatus.checkModifiable();
            this.useSingleQuotes = useSingleQuotes;
            return this;
        }

        /** 是否输出值为null的字段 **/
        public boolean isWriteNullValue() {
            return writeNullValue;
        }

        /** 是否输出值为null的字段 **/
        public Serialization setWriteNullValue(boolean writeNullValue) {
            this.modifyStatus.checkModifiable();
            this.writeNullValue = writeNullValue;
            return this;
        }

        /** 是否输出值为null的字段 **/
        @Deprecated // 改为writeNullValue
        public boolean isWriteFieldNullValue() {
            return false;
        }

        /** 是否输出值为null的字段 **/
        @Deprecated // 改为writeNullValue
        public Serialization setWriteFieldNullValue(boolean writeFieldNullValue) {
            this.modifyStatus.checkModifiable();
            return this;
        }

        /** 是否输出Map中的null值 **/
        @Deprecated // 改为writeNullValue
        public boolean isWriteMapNullValue() {
            return false;
        }

        /** 是否输出Map中的null值 **/
        @Deprecated // 改为writeNullValue
        public Serialization setWriteMapNullValue(boolean writeMapNullValue) {
            this.modifyStatus.checkModifiable();
            return this;
        }

        /** 输出枚举时是否使用toString **/
        public boolean isWriteEnumUsingToString() {
            return writeEnumUsingToString;
        }

        /** 输出枚举时是否使用toString **/
        public Serialization setWriteEnumUsingToString(boolean writeEnumUsingToString) {
            this.modifyStatus.checkModifiable();
            this.writeEnumUsingToString = writeEnumUsingToString;
            return this;
        }

        /** 序列化List类型数据时是否将null输出为空数组 **/
        public boolean isWriteNullListAsEmpty() {
            return writeNullListAsEmpty;
        }

        /** 序列化List类型数据时是否将null输出为空数组 **/
        public Serialization setWriteNullListAsEmpty(boolean writeNullListAsEmpty) {
            this.modifyStatus.checkModifiable();
            this.writeNullListAsEmpty = writeNullListAsEmpty;
            return this;
        }

        /** 序列化String类型数据时是否将null输出为空字符串 **/
        public boolean isWriteNullStringAsEmpty() {
            return writeNullStringAsEmpty;
        }

        /** 序列化String类型数据时是否将null输出为空字符串 **/
        public Serialization setWriteNullStringAsEmpty(boolean writeNullStringAsEmpty) {
            this.modifyStatus.checkModifiable();
            this.writeNullStringAsEmpty = writeNullStringAsEmpty;
            return this;
        }

        /** 序列化Number类型数据时是否将null输出为0 **/
        public boolean isWriteNullNumberAsZero() {
            return writeNullNumberAsZero;
        }

        /** 序列化Number类型数据时是否将null输出为0 **/
        public Serialization setWriteNullNumberAsZero(boolean writeNullNumberAsZero) {
            this.modifyStatus.checkModifiable();
            this.writeNullNumberAsZero = writeNullNumberAsZero;
            return this;
        }

        /** 序列化Boolean类型数据时是否将null输出为false **/
        public boolean isWriteNullBooleanAsFalse() {
            return writeNullBooleanAsFalse;
        }

        /** 序列化Boolean类型数据时是否将null输出为false **/
        public Serialization setWriteNullBooleanAsFalse(boolean writeNullBooleanAsFalse) {
            this.modifyStatus.checkModifiable();
            this.writeNullBooleanAsFalse = writeNullBooleanAsFalse;
            return this;
        }

        /** 序列化float/double类型数据时是否使用toPlainString (即不使用科学计数法显示) **/
        public boolean isWriteFloatAsPlain() {
            return writeFloatAsPlain;
        }

        /** 序列化float/double类型数据时是否使用toPlainString (即不使用科学计数法显示) **/
        public Serialization setWriteFloatAsPlain(boolean writeFloatAsPlain) {
            this.modifyStatus.checkModifiable();
            this.writeFloatAsPlain = writeFloatAsPlain;
            return this;
        }

        /** 序列化BigDecimal类型数据时是否使用toPlainString (即不使用科学计数法显示) **/
        public boolean isWriteBigDecimalAsPlain() {
            return writeBigDecimalAsPlain;
        }

        /** 序列化BigDecimal类型数据时是否使用toPlainString (即不使用科学计数法显示) **/
        public Serialization setWriteBigDecimalAsPlain(boolean writeBigDecimalAsPlain) {
            this.modifyStatus.checkModifiable();
            this.writeBigDecimalAsPlain = writeBigDecimalAsPlain;
            return this;
        }

        /** 序列化Date类型数据时是否输出为long时间戳 **/
        public boolean isWriteDateAsTimestamp() {
            return writeDateAsTimestamp;
        }

        /** 序列化Date类型数据时是否输出为long时间戳 **/
        public Serialization setWriteDateAsTimestamp(boolean writeDateAsTimestamp) {
            this.modifyStatus.checkModifiable();
            this.writeDateAsTimestamp = writeDateAsTimestamp;
            return this;
        }

        /** 是否跳过transient修饰的字段 **/
        public boolean isSkipTransientField() {
            return skipTransientField;
        }

        /** 是否跳过transient修饰的字段 **/
        public Serialization setSkipTransientField(boolean skipTransientField) {
            this.modifyStatus.checkModifiable();
            this.skipTransientField = skipTransientField;
            return this;
        }

        /** 是否输出格式化后的Json字符串 **/
        public boolean isPrettyFormat() {
            return prettyFormat;
        }

        /** 是否输出格式化后的Json字符串 **/
        public Serialization setPrettyFormat(boolean prettyFormat) {
            this.modifyStatus.checkModifiable();
            this.prettyFormat = prettyFormat;
            return this;
        }

        /** 日期格式 (writeDateAsTimestamp=false时生效) **/
        public String getDateFormatPattern() {
            return dateFormatPattern;
        }

        /** 日期格式 (writeDateAsTimestamp=false时生效) **/
        public Serialization setDateFormatPattern(String dateFormatPattern) {
            this.modifyStatus.checkModifiable();
            this.dateFormatPattern = dateFormatPattern;
            return this;
        }

        /** 数字格式 (防止double使用科学计数法) **/
        @Deprecated // 改为writeFloatAsPlain
        public String getDoubleFormatPattern() {
            return null;
        }

        /** 数字格式 (防止double使用科学计数法) **/
        @Deprecated // 改为writeFloatAsPlain
        public Serialization setDoubleFormatPattern(String doubleFormatPattern) {
            this.modifyStatus.checkModifiable();
            return this;
        }

        /** 作为全局配置对象使用时, 可调用该方法锁定为不可修改状态 **/
        public Serialization lockToUnmodifiable() {
            this.modifyStatus.lockToUnmodifiable();
            return this;
        }

        @Override
        public Serialization copy() {
            Serialization feature = new Serialization();
            // 是否处理循环引用 (设置为true就不会报错, 在fastjson下将会输出$ref, 在jackson下将会输出null)
            feature.setHandleCircularReference(this.isHandleCircularReference());
            // 字段名是否使用引号括起来
            feature.setQuoteFieldNames(this.isQuoteFieldNames());
            // 是否使用单引号
            feature.setUseSingleQuotes(this.isUseSingleQuotes());
            // 是否输出值为null的字段
            feature.setWriteNullValue(this.isWriteNullValue());
            // 是否输出值为null的字段
            // feature.setWriteFieldNullValue(this.isWriteFieldNullValue());
            // 是否输出Map中的null值
            // feature.setWriteMapNullValue(this.isWriteMapNullValue());
            // 输出枚举时是否使用toString
            feature.setWriteEnumUsingToString(this.isWriteEnumUsingToString());
            // 序列化List类型数据时是否将null输出为空数组
            feature.setWriteNullListAsEmpty(this.isWriteNullListAsEmpty());
            // 序列化String类型数据时是否将null输出为空字符串
            feature.setWriteNullStringAsEmpty(this.isWriteNullStringAsEmpty());
            // 序列化Number类型数据时是否将null输出为0
            feature.setWriteNullNumberAsZero(this.isWriteNullNumberAsZero());
            // 序列化Boolean类型数据时是否将null输出为false
            feature.setWriteNullBooleanAsFalse(this.isWriteNullBooleanAsFalse());
            // 序列化float/double类型数据时是否使用toPlainString (即不使用科学计数法显示)
            feature.setWriteFloatAsPlain(this.isWriteFloatAsPlain());
            // 序列化BigDecimal类型数据时是否使用toPlainString (即不使用科学计数法显示)
            feature.setWriteBigDecimalAsPlain(this.isWriteBigDecimalAsPlain());
            // 序列化Date类型数据时是否输出为long时间戳
            feature.setWriteDateAsTimestamp(this.isWriteDateAsTimestamp());
            // 是否跳过transient修饰的字段
            feature.setSkipTransientField(this.isSkipTransientField());
            // 是否输出格式化后的Json字符串
            feature.setPrettyFormat(this.isPrettyFormat());
            // 日期格式 (writeDateAsTimestamp=false时生效)
            feature.setDateFormatPattern(this.getDateFormatPattern());
            // 数字格式 (防止double使用科学计数法)
            // feature.setDoubleFormatPattern(this.getDoubleFormatPattern());
            return feature;
        }
    }

    /**
     * Json反序列化的特征配置
     *
     * @author zhaohuihua
     * @version 20211212
     */
    public static class Deserialization implements Copyable, Serializable {
        private static final long serialVersionUID = -8068715156133134255L;
        private final ModifyStatus modifyStatus = new ModifyStatus();
        /** 是否将浮点数解析为BigDecimal对象, 关闭后解析为Double对象 **/
        private boolean useBigDecimalForFloats = true;
        /** 遇到未知属性时是否抛出异常 **/
        private boolean failOnUnknownFields = false;
        /** 遇到未知的枚举值时是否抛出异常 **/
        private boolean failOnUnknownEnumValues = false;

        /** 是否将浮点数解析为BigDecimal对象, 关闭后解析为Double对象 **/
        public boolean isUseBigDecimalForFloats() {
            return useBigDecimalForFloats;
        }

        /** 是否将浮点数解析为BigDecimal对象, 关闭后解析为Double对象 **/
        public Deserialization setUseBigDecimalForFloats(boolean useBigDecimalForFloats) {
            this.modifyStatus.checkModifiable();
            this.useBigDecimalForFloats = useBigDecimalForFloats;
            return this;
        }

        /** 遇到未知属性时是否抛出异常 **/
        public boolean isFailOnUnknownFields() {
            return failOnUnknownFields;
        }

        /** 遇到未知属性时是否抛出异常 **/
        public Deserialization setFailOnUnknownFields(boolean failOnUnknownFields) {
            this.modifyStatus.checkModifiable();
            this.failOnUnknownFields = failOnUnknownFields;
            return this;
        }

        /** 遇到未知属性时是否抛出异常 **/
        public boolean isFailOnUnknownEnumValues() {
            return failOnUnknownEnumValues;
        }

        /** 遇到未知属性时是否抛出异常 **/
        public Deserialization setFailOnUnknownEnumValues(boolean failOnUnknownEnumValues) {
            this.modifyStatus.checkModifiable();
            this.failOnUnknownEnumValues = failOnUnknownEnumValues;
            return this;
        }

        /** 是否将字符类型的null字段值初始化为空字符串 **/
        @Deprecated // 删掉非必要特性 (给对象的字段设置初始值为空字符串即可实现)
        public boolean isReadNullStringAsEmpty() {
            return false;
        }

        /** 是否将字符类型的null字段值初始化为空字符串 **/
        @Deprecated // 删掉非必要特性 (给对象的字段设置初始值为空字符串即可实现)
        public Deserialization setReadNullStringAsEmpty(boolean readNullStringAsEmpty) {
            this.modifyStatus.checkModifiable();
            // this.readNullStringAsEmpty = readNullStringAsEmpty;
            return this;
        }

        /** 作为全局配置对象使用时, 可调用该方法锁定为不可修改状态 **/
        public Deserialization lockToUnmodifiable() {
            modifyStatus.setModifiable(false);
            return this;
        }

        @Override
        public Deserialization copy() {
            Deserialization feature = new Deserialization();
            // 是否将浮点数解析为BigDecimal对象, 关闭后解析为Double对象
            feature.setUseBigDecimalForFloats(this.isUseBigDecimalForFloats());
            // 遇到未知属性时是否抛出异常
            feature.setFailOnUnknownFields(this.isFailOnUnknownFields());
            // 遇到未知的枚举值时是否抛出异常
            feature.setFailOnUnknownEnumValues(this.isFailOnUnknownEnumValues());
            // 是否将字符类型的null字段值初始化为空字符串
            // feature.setReadNullStringAsEmpty(this.isReadNullStringAsEmpty());
            return feature;
        }
    }
}
