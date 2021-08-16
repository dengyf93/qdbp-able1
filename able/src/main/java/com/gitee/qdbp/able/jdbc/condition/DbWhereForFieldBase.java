package com.gitee.qdbp.able.jdbc.condition;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Collection;
import com.gitee.qdbp.able.enums.LogicType;
import com.gitee.qdbp.able.jdbc.model.LikeValue;

/**
 * 数据库Where条件容器
 *
 * @author zhaohuihua
 * @version 181221
 */
public class DbWhereForFieldBase<T> extends DbWhereBase<T> {

    private final DbWhereForStartCore<T> start;
    private final SkipType skipType;
    private final LogicType logicType;
    private final String fieldName;

    protected DbWhereForFieldBase(DbWhereForStartCore<T> start, SkipType skipType, LogicType logicType,
            String fieldName) {
        super(start.root, start.items);
        this.start = start;
        this.skipType = skipType;
        this.logicType = logicType;
        this.fieldName = fieldName;
    }

    /**
     * 自定义条件
     * 
     * @param operate 操作符
     * @param fieldValues 字段值
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartCore<T> when(String operate, Object... fieldValues) {
        return this.on(operate, fieldValues);
    }

    /**
     * 增加条件
     * 
     * @param operate 操作符
     * @param fieldValues 字段值
     * @return 返回后续流式操作对象
     */
    protected DbWhereForStartCore<T> on(String operate, Object... fieldValues) {
        if (skipType == SkipType.NONE || skipType == SkipType.BLANK_VALUE && !InnerUtils.isBlank(fieldValues)) {
            this.put(logicType, fieldName, operate, fieldValues);
        }
        return start;
    }

    /**
     * 等于条件<br>
     * [SQL] AND fieldName = fieldValue
     * 
     * @param fieldValue 字段值
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartCore<T> equals(Serializable fieldValue) {
        return this.on("=", fieldValue);
    }

    /**
     * 不等于条件<br>
     * [SQL] AND fieldName != fieldValue
     * 
     * @param fieldValue 字段值
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartCore<T> notEquals(Object fieldValue) {
        return this.on("!=", fieldValue);
    }

    /**
     * 小于条件<br>
     * [SQL] AND fieldName < fieldValue
     * 
     * @param fieldValue 字段值
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartCore<T> lessThen(Object fieldValue) {
        return this.on("<", fieldValue);
    }

    /**
     * 小于等于条件<br>
     * [SQL] AND fieldName <= fieldValue
     * 
     * @param fieldValue 字段值
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartCore<T> lessEqualsThen(Object fieldValue) {
        return this.on("<=", fieldValue);
    }

    /**
     * 大于条件<br>
     * [SQL] AND fieldName > fieldValue
     * 
     * @param fieldValue 字段值
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartCore<T> greaterThen(Object fieldValue) {
        return this.on(">", fieldValue);
    }

    /**
     * 大于等于条件<br>
     * [SQL] AND fieldName >= fieldValue
     * 
     * @param fieldValue 字段值
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartCore<T> greaterEqualsThen(Object fieldValue) {
        return this.on(">=", fieldValue);
    }

    /**
     * LIKE条件<br>
     * [ORACLE/DB2] AND fieldName LIKE('%'||fieldValue||'%')<br>
     * [MYSQL] AND fieldName LIKE CONCAT('%',fieldValue,'%')<br>
     * 如果fieldValue中包含%等特殊字符, 只会当作普通字符处理, 就表示查找带有%的数据, 将会自动生成带ESCAPE的SQL<br>
     * 如果希望自己处理ESCAPE逻辑, 可使用{@link #like(LikeValue)}方法<br>
     * 
     * @param fieldValue 字段值
     * @return 返回后续流式操作对象
     * @see #like(LikeValue)
     */
    public DbWhereForStartCore<T> like(String fieldValue) {
        return this.on("like", fieldValue);
    }

    /**
     * LIKE条件<br>
     * AND fieldName LIKE fieldValue ESCAPE escapeChar<br>
     * 如果传入了escapeChar, 将会自动生成带ESCAPE的SQL<br>
     * 如: andLike("code", new LikeValue('#', "%10#%"));表示查找以10%结尾的数据<br>
     * 如: andLike("code", new LikeValue("%HOT%COOL%"));表示查找含有HOT和COOL的数据<br>
     * 
     * @param fieldValue 字段值 (带escapeChar和通配符的LikeValue)
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartCore<T> like(LikeValue fieldValue) {
        return this.on("like", fieldValue);
    }

    /**
     * NOT LIKE条件<br>
     * [ORACLE/DB2] AND fieldName NOT LIKE('%'||fieldValue||'%')<br>
     * [MYSQL] AND fieldName NOT LIKE CONCAT('%',fieldValue,'%')<br>
     * 如果fieldValue中包含%等特殊字符, 只会当作普通字符处理, 就表示查找不包含%的数据, 将会自动生成带ESCAPE的SQL<br>
     * 如果希望自己处理ESCAPE逻辑, 可使用{@link #notLike(LikeValue)}方法<br>
     * 
     * @param fieldValue 字段值
     * @return 返回后续流式操作对象
     * @see #notLike(LikeValue)
     */
    public DbWhereForStartCore<T> notLike(String fieldValue) {
        return this.on("not like", fieldValue);
    }

    /**
     * NOT LIKE条件<br>
     * AND fieldName NOT LIKE fieldValue ESCAPE escapeChar<br>
     * 如果传入了escapeChar, 将会自动生成带ESCAPE的SQL<br>
     * 如: andNotLike("code", new LikeValue('#', "%10#%"));表示查找不以10%结尾的数据<br>
     * 如: andNotLike("code", new LikeValue("%HOT%COOL%"));表示查找不含有HOT和COOL的数据<br>
     * 
     * @param fieldValue 字段值 (带escapeChar和通配符的LikeValue)
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartCore<T> notLike(LikeValue fieldValue) {
        return this.on("not like", fieldValue);
    }

    /**
     * LIKE前缀查询条件<br>
     * [ORACLE/DB2] AND fieldName LIKE(fieldValue||'%')<br>
     * [MYSQL] AND fieldName LIKE CONCAT(fieldValue,'%')<br>
     * 如果fieldValue中包含%等特殊字符, 只会当作普通字符处理, 就表示查找以%开头的数据, 将会自动生成带ESCAPE的SQL<br>
     * 如果希望自己处理ESCAPE逻辑, 可使用{@link #like(LikeValue)}方法<br>
     * 
     * @param fieldValue 字段值
     * @return 返回后续流式操作对象
     * @see #like(LikeValue)
     */
    public DbWhereForStartCore<T> startsWith(String fieldValue) {
        return this.on("starts", fieldValue);
    }

    /**
     * NOT LIKE前缀查询条件<br>
     * [ORACLE/DB2] AND fieldName NOT LIKE(fieldValue||'%')<br>
     * [MYSQL] AND fieldName NOT LIKE CONCAT(fieldValue,'%')<br>
     * 如果fieldValue中包含%等特殊字符, 只会当作普通字符处理, 就表示查找不以%开头的数据, 将会自动生成带ESCAPE的SQL<br>
     * 如果希望自己处理ESCAPE逻辑, 可使用{@link #notLike(LikeValue)}方法<br>
     * 
     * @param fieldValue 字段值
     * @return 返回后续流式操作对象
     * @see #notLike(LikeValue)
     */
    public DbWhereForStartCore<T> notStartsWith(String fieldValue) {
        return this.on("not starts", fieldValue);
    }

    /**
     * LIKE后缀查询条件<br>
     * [ORACLE/DB2] AND fieldName LIKE('%'||fieldValue)<br>
     * [MYSQL] AND fieldName LIKE CONCAT('%',fieldValue)<br>
     * 如果fieldValue中包含%等特殊字符, 只会当作普通字符处理, 就表示查找以%结尾的数据, 将会自动生成带ESCAPE的SQL<br>
     * 如果希望自己处理ESCAPE逻辑, 可使用{@link #like(LikeValue)}方法<br>
     * 
     * @param fieldValue 字段值
     * @return 返回后续流式操作对象
     * @see #like(LikeValue)
     */
    public DbWhereForStartCore<T> endsWith(String fieldValue) {
        return this.on("ends", fieldValue);
    }

    /**
     * NOT LIKE后缀查询条件<br>
     * [ORACLE/DB2] AND fieldName NOT LIKE('%'||fieldValue)<br>
     * [MYSQL] AND fieldName NOT LIKE CONCAT('%',fieldValue)<br>
     * 如果fieldValue中包含%等特殊字符, 只会当作普通字符处理, 就表示查找不以%结尾的数据, 将会自动生成带ESCAPE的SQL<br>
     * 如果希望自己处理ESCAPE逻辑, 可使用{@link #notLike(LikeValue)}方法<br>
     * 
     * @param fieldValue 字段值
     * @return 返回后续流式操作对象
     * @see #notLike(LikeValue)
     */
    public DbWhereForStartCore<T> notEndsWith(String fieldValue) {
        return this.on("not ends", fieldValue);
    }

    /**
     * IN查询条件<br>
     * [SQL] AND fieldName IN (fieldValue1, fieldValue2, ...)
     * 
     * @param fieldValues 字段值
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartCore<T> in(Collection<? extends Serializable> fieldValues) {
        return this.on("in", fieldValues);
    }

    /**
     * IN查询条件<br>
     * [SQL] AND fieldName IN (fieldValue1, fieldValue2, ...)
     * 
     * @param fieldValues 字段值
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartCore<T> in(Serializable... fieldValues) {
        return this.on("in", Arrays.asList(fieldValues));
    }

    /**
     * NOT IN查询条件<br>
     * [SQL] AND fieldName NOT IN (fieldValue1, fieldValue2, ...)
     * 
     * @param fieldValues 字段值
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartCore<T> notIn(Collection<? extends Serializable> fieldValues) {
        return this.on("not in", fieldValues);
    }

    /**
     * NOT IN查询条件<br>
     * [SQL] AND fieldName NOT IN (fieldValue1, fieldValue2, ...)
     * 
     * @param fieldValues 字段值
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartCore<T> notIn(Serializable... fieldValues) {
        return this.on("not in", Arrays.asList(fieldValues));
    }

    /**
     * BETWEEN查询条件<br>
     * [SQL] AND fieldName BETWEEN startValue AND endValue<br>
     * 在常见数据库中, BETWEEN是包含两端的, 即 fieldName&gt;=startValue AND fieldName&lt;=endValue<br>
     * 
     * @param startValue 开始字段值
     * @param endValue 结束字段值
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartCore<T> between(Serializable startValue, Serializable endValue) {
        return this.on("between", startValue, endValue);
    }

    /**
     * NOT BETWEEN查询条件<br>
     * [SQL] AND fieldName NOT BETWEEN startValue AND endValue
     * 
     * @param startValue 开始字段值
     * @param endValue 结束字段值
     * @return 返回后续流式操作对象
     */
    public DbWhereForStartCore<T> notBetween(Serializable startValue, Serializable endValue) {
        return this.on("not between", startValue, endValue);
    }

}
