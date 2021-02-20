package com.gitee.qdbp.tools.utils;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;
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

    /**
     * 计算Ognl表达式的值
     *
     * @param expression 关键字
     * @return 变量值
     * @throws FormatException 表达式语法错误, 表达式取值错误
     */
    public static Object getValue(String expression) throws FormatException {
        return getValue(null, expression);
    }

    /**
     * 从容器中获取Ognl表达式的值
     *
     * @param root 根容器
     * @param expression 关键字
     * @return 变量值
     * @throws FormatException 表达式语法错误, 表达式取值错误
     */
    public static Object getValue(Object root, String expression) throws FormatException {
        if (expression == null || expression.trim().length() == 0) {
            throw new FormatException("ExpressionCanNotBeEmpty");
        }

        OgnlContext context = new OgnlContext(null, null, OgnlMemberAccess.ALLOW_ALL_ACCESS);
        try {
            return Ognl.getValue(expression, context, root);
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

    /**
     * 根据Ognl表达式向容器中设置值
     *
     * @param root 根容器
     * @param expression 关键字
     * @param value 变量值
     * @throws FormatException 表达式语法错误, 表达式指定的属性不存在
     */
    public static void setValue(Object root, String expression, Object value) throws FormatException {
        if (expression == null || expression.trim().length() == 0) {
            throw new FormatException("ExpressionCanNotBeEmpty");
        }

        // 检查需要设置的key的上级是否存在, 如果不存在则设置为空map
        checkParentFieldInMap(root, expression);

        OgnlContext context = new OgnlContext(null, null, OgnlMemberAccess.ALLOW_ALL_ACCESS);
        try {
            Ognl.setValue(expression, context, root, value);
        } catch (ExpressionSyntaxException e) {
            throw new FormatException("ExpressionSyntaxException: " + expression, e);
        } catch (MethodFailedException e) {
            throw new FormatException("MethodFailedException: " + expression, e);
        } catch (NoSuchPropertyException e) {
            throw new FormatException("NoSuchPropertyException: " + expression, e);
        } catch (InappropriateExpressionException e) {
            // 不以属性引用结尾的表达式传递给setValue时将触发该异常
            throw new FormatException("InappropriateFormatException: " + expression, e);
        } catch (OgnlException e) {
            throw new FormatException("UnknownException: " + expression, e);
        } catch (Exception e) {
            throw new FormatException("UnknownException: " + expression, e);
        }
    }

    private static Pattern FIELD_NAME = Pattern.compile("[\\w\\$]+");

    // 为了能直接在map中通过多级key设置value
    // 先检查需要设置的key的上级是否存在, 如果不存在则设置为空map
    // 如setValue(map, "userBean.address.details", "Beijing China")
    // 如果userBean和address不存在就会报错
    private static void checkParentFieldInMap(Object root, String expression) {
        if (root instanceof Map && expression.indexOf('.') > 0) {
            String[] fieldNames = StringTools.split(expression, '.');
            @SuppressWarnings("unchecked")
            Map<String, Object> parent = (Map<String, Object>) root;
            for (int i = 0; i < fieldNames.length - 1; i++) {
                String fieldName = fieldNames[i];
                if (!FIELD_NAME.matcher(fieldName).matches()) {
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
