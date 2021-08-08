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
        return doEvaluate(expression, RESULT_SCALE, CALC_SCALE, null);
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
        return doEvaluate(expression, RESULT_SCALE, CALC_SCALE, root);
    }

    /**
     * 计算Ognl表达式的值
     * 
     * @param expression 表达式
     * @param scale 结果保留几位小数 (只在结果是数字时生效)
     * @param root 变量根容器
     * @return 计算结果
     * @throws FormatException 表达式语法错误, 表达式取值错误
     */
    public static Object evaluate(String expression, int scale, Object root) throws FormatException {
        return doEvaluate(expression, scale, CALC_SCALE, root);
    }

    /**
     * 计算Ognl表达式的值
     * 
     * @param expression 表达式
     * @param resultScale 结果保留几位小数 (只在结果是数字时生效)
     * @param calcScale 计算过程中的数字保留几位小数
     * @param root 变量根容器
     * @return 计算结果
     * @throws FormatException 表达式语法错误, 表达式取值错误
     */
    public static Object evaluate(String expression, int resultScale, int calcScale, Object root)
            throws FormatException {
        return doEvaluate(expression, resultScale, calcScale, root);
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
        return doEvaluate(expression, null, useBigDecimal ? CALC_SCALE : null, root);
    }

    private static final Integer RESULT_SCALE = null;
    private static final Integer CALC_SCALE = 18;

    /**
     * 计算Ognl表达式的值
     * 
     * @param expression 表达式
     * @param resultScale 结果保留几位小数 (只在结果是数字时生效)
     * @param calcScale 计算过程中的数字保留几位小数
     * @param root 变量根容器
     * @return 计算结果
     * @throws FormatException 表达式语法错误, 表达式取值错误
     */
    private static Object doEvaluate(String expression, Integer resultScale, Integer calcScale, Object root)
            throws FormatException {
        if (expression == null || expression.trim().length() == 0) {
            throw new FormatException("ExpressionCanNotBeEmpty");
        }

        Object vars = root;
        if (root != null && calcScale != null) {
            vars = convertFieldToBigDecimal(root, calcScale);
        }

        OgnlContext context = new OgnlContext(null, null, OgnlMemberAccess.ALLOW_ALL_ACCESS);
        try {
            Object result = Ognl.getValue(expression, context, vars);
            return setResultScale(result, resultScale);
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

    private static Object setResultScale(Object result, Integer scale) {
        if (result instanceof BigDecimal) {
            BigDecimal number = (BigDecimal) result;
            if (scale == null) {
                return clearTrailingZeros(number);
            } else if (number.scale() > scale) {
                return number.setScale(scale, BigDecimal.ROUND_HALF_UP);
            }
        } else if (result instanceof Double) {
            BigDecimal number = new BigDecimal(String.valueOf(result));
            if (scale == null) {
                return clearTrailingZeros(number);
            } else if (number.scale() > scale) {
                return number.setScale(scale, BigDecimal.ROUND_HALF_UP).doubleValue();
            }
        } else if (result instanceof Float) {
            BigDecimal number = new BigDecimal(String.valueOf(result));
            if (scale == null) {
                return clearTrailingZeros(number);
            } else if (number.scale() > scale) {
                return number.setScale(scale, BigDecimal.ROUND_HALF_UP).floatValue();
            }
        }
        return result;
    }

    private static BigDecimal clearTrailingZeros(BigDecimal number) {
        number = number.stripTrailingZeros();
        // new BigDecimal(20000).stripTrailingZeros(); = 2E+4 (科学计数法)
        // 此时precision=1,scale=-4; 需要将scale设置为0
        if (number.scale() < 0) {
            number = number.setScale(0, BigDecimal.ROUND_HALF_UP);
        }
        return number;
    }

    private static Object convertFieldToBigDecimal(Object object, int scale) {
        if (object == null) {
            return null;
        }
        if (object instanceof BigDecimal) {
            BigDecimal number = (BigDecimal) object;
            if (number.scale() >= scale) {
                return number;
            } else {
                return number.setScale(scale, BigDecimal.ROUND_HALF_UP);
            }
        } else if (object instanceof BigInteger) {
            return new BigDecimal(object.toString()).setScale(scale, BigDecimal.ROUND_HALF_UP);
        } else if (object instanceof Number) {
            return new BigDecimal(String.valueOf(object)).setScale(scale, BigDecimal.ROUND_HALF_UP);
        } else if (ReflectTools.isPrimitive(object.getClass(), false)) {
            return object;
        } else if (object instanceof Map) {
            Map<?, ?> map = (Map<?, ?>) object;
            Map<Object, Object> result = new HashMap<>();
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                result.put(entry.getKey(), convertFieldToBigDecimal(entry.getValue(), scale));
            }
            return result;
        } else if (object.getClass().isArray()) {
            List<Object> result = new ArrayList<>();
            int size = Array.getLength(object);
            for (int i = 0; i < size; i++) {
                Object item = Array.get(object, i);
                result.add(convertFieldToBigDecimal(item, scale));
            }
            return result.toArray();
        } else if (object instanceof Iterable) {
            Iterable<?> iterable = (Iterable<?>) object;
            List<Object> result = new ArrayList<>();
            for (Object item : iterable) {
                result.add(convertFieldToBigDecimal(item, scale));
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
