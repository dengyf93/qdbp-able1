package com.gitee.qdbp.tools.utils;

import java.lang.reflect.Array;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.able.exception.FormatException;
import ognl.ExpressionSyntaxException;
import ognl.InappropriateExpressionException;
import ognl.MethodFailedException;
import ognl.NoSuchPropertyException;
import ognl.Ognl;
import ognl.OgnlContext;
import ognl.OgnlException;

/**
 * OGNL工具类
 *
 * @author zhaohuihua
 * @version 20200531
 */
public class OgnlTools {

    /** 静态工具类私有构造方法 **/
    private OgnlTools() {
    }

    /**
     * 计算Ognl表达式的值
     * 
     * @param expression 表达式
     * @return 计算结果
     * @throws FormatException 表达式语法错误, 表达式取值错误
     */
    public static Object evaluate(String expression) throws FormatException {
        return evaluate(expression, false, null);
    }

    /**
     * 计算Ognl表达式的值
     * 
     * @param expression 表达式
     * @param root 变量根容器
     * @return 计算结果
     * @throws FormatException 表达式语法错误, 表达式取值错误
     */
    public static Object evaluate(String expression, Object root) throws FormatException {
        return evaluate(expression, false, root);
    }

    /**
     * 计算Ognl表达式的值
     * 
     * @param expression 表达式
     * @param useBigDecimal 是否转换为BigDecimal以解决浮点数计算精度的问题
     * @param root 变量根容器
     * @return 计算结果
     * @throws FormatException 表达式语法错误, 表达式取值错误
     */
    public static Object evaluate(String expression, boolean useBigDecimal, Object root) throws FormatException {
        if (expression == null || expression.trim().length() == 0) {
            throw new FormatException("ExpressionCanNotBeEmpty");
        }

        Object vars = root;
        if (useBigDecimal && root != null) {
            vars = convertFieldToBigDecimal(root);
        }

        OgnlContext context = new OgnlContext(null, null, OgnlMemberAccess.ALLOW_ALL_ACCESS);
        try {
            return Ognl.getValue(expression, context, vars);
        } catch (ExpressionSyntaxException e) {
            throw new FormatException("ExpressionSyntaxException: " + expression, e);
        } catch (MethodFailedException e) {
            throw new FormatException("MethodFailedException: " + expression, e);
        } catch (InappropriateExpressionException e) {
            // 不以属性引用结尾的表达式传递给setValue时将触发该异常
            throw new FormatException("InappropriateFormatException: " + expression, e);
        } catch (NoSuchPropertyException e) {
            // 表达式指定的属性不存在, 不需要报错, 以方便页面取值, 不需要空值判断
            return null;
        } catch (OgnlException e) {
            // source is null for getProperty(null, "fieldName")
            // 取Ognl表达式出错, 不需要报错, 以方便页面取值, 不需要空值判断
            return null;
        } catch (Exception e) {
            throw new FormatException("UnknownException: " + expression, e);
        }
    }

    private static Object convertFieldToBigDecimal(Object object) {
        if (object == null) {
            return null;
        }
        if (object instanceof BigDecimal || object instanceof BigInteger) {
            return object;
        } else if (object instanceof Number) {
            return new BigDecimal(String.valueOf(object));
        } else if (ReflectTools.isPrimitive(object.getClass(), false)) {
            return object;
        } else if (object instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) object;
            Map<Object, Object> result = new HashMap<>();
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                result.put(entry.getKey(), convertFieldToBigDecimal(entry.getValue()));
            }
            return result;
        } else if (object.getClass().isArray()) {
            List<Object> result = new ArrayList<>();
            int size = Array.getLength(object);
            for (int i = 0; i < size; i ++) {
                Object item = Array.get(object, i);
                result.add(convertFieldToBigDecimal(item));
            }
            return result.toArray();
        } else if (object instanceof Iterable) {
            Iterable<?> iterable = (Iterable<?>) object;
            List<Object> result = new ArrayList<>();
            for (Object item : iterable) {
                result.add(convertFieldToBigDecimal(item));
            }
            return result;
        } else {
            // 普通对象不能自动转换为map, 因为EL表达式中有可能会调用对象的方法
            // Map<String, Object> map = JsonTools.beanToMap(object, true, false);
            return object;
        }
    }

    /**
     * 从容器中获取Ognl表达式的值
     *
     * @param root 根容器
     * @param fields 字段名
     * @return 字段值
     * @throws FormatException 表达式语法错误, 表达式取值错误
     */
    public static Object getValue(Object root, String fields) throws FormatException {
        return evaluate(fields, false, root);
    }

    /**
     * 根据Ognl表达式向容器中设置值
     *
     * @param root 变量根容器
     * @param fields 字段名
     * @param value 字段值
     * @throws FormatException 表达式语法错误, 表达式指定的属性不存在
     */
    public static void setValue(Object root, String fields, Object value) throws FormatException {
        if (fields == null || fields.trim().length() == 0) {
            throw new FormatException("ExpressionCanNotBeEmpty");
        }

        // 检查需要设置的key的上级是否存在, 如果不存在则设置为空map
        checkParentFieldInMap(root, fields);

        OgnlContext context = new OgnlContext(null, null, OgnlMemberAccess.ALLOW_ALL_ACCESS);
        try {
            Ognl.setValue(fields, context, root, value);
        } catch (ExpressionSyntaxException e) {
            throw new FormatException("ExpressionSyntaxException: " + fields, e);
        } catch (MethodFailedException e) {
            throw new FormatException("MethodFailedException: " + fields, e);
        } catch (NoSuchPropertyException e) {
            throw new FormatException("NoSuchPropertyException: " + fields, e);
        } catch (InappropriateExpressionException e) {
            // 不以属性引用结尾的表达式传递给setValue时将触发该异常
            throw new FormatException("InappropriateFormatException: " + fields, e);
        } catch (OgnlException e) {
            throw new FormatException("UnknownException: " + fields, e);
        } catch (Exception e) {
            throw new FormatException("UnknownException: " + fields, e);
        }
    }

    // 为了能直接在map中通过多级key设置value
    // 先检查需要设置的key的上级是否存在, 如果不存在则设置为空map
    // 如setValue(map, "userBean.address.details", "Beijing China")
    // 如果userBean和address不存在就会报错
    private static void checkParentFieldInMap(Object root, String fields) {
        if (root instanceof Map && fields.indexOf('.') > 0) {
            String[] fieldNames = StringTools.split(fields, '.');
            @SuppressWarnings("unchecked")
            Map<String, Object> parent = (Map<String, Object>) root;
            for (int i = 0; i < fieldNames.length - 1; i++) {
                String fieldName = fieldNames[i];
                if (!StringTools.isWordString(fieldName)) {
                    break; // 如果不是字段名, 则退出, 如: address[0], getAddress()
                }
                Object fieldValue = parent.get(fieldName);
                if (fieldValue == null) {
                    Map<String, Object> map = new HashMap<>();
                    parent.put(fieldName, map);
                    parent = map;
                } else if (fieldValue instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, Object> map = (Map<String, Object>) fieldValue;
                    parent = map;
                } else {
                    break;
                }
            }
        }
    }
}
