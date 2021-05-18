package com.gitee.qdbp.able.jdbc.ordering;

import java.io.Serializable;
import java.util.List;
import com.gitee.qdbp.able.beans.Copyable;
import com.gitee.qdbp.able.jdbc.base.OrderByCondition;
import com.gitee.qdbp.tools.parse.StringParser;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * 排序信息<br>
 * userName asc<br>
 * pinyin(userName) asc<br>
 * -- functionName=pinyin, functionParams=[] (只有唯一参数且是字段名则设置为空)<br>
 * include(userType,'GlobalDecode.userType') asc<br>
 * -- functionName=include, functionParams=[userType,'GlobalDecode.userType']<br>
 * -- getOnlyStringParam=GlobalDecode.userType<br>
 * decode(orderState,'PAID',1,'CANCELED',2,10)<br>
 * -- functionName=decode, functionParams=[orderState,'PAID',1,'CANCELED',2,10]<br>
 *
 * @author zhaohuihua
 * @version 151223
 */
public class Ordering implements Copyable, OrderByCondition, Serializable {

    /** 版本序列号 **/
    private static final long serialVersionUID = 2099951019209473307L;

    /** 排序字段名 **/
    private String orderBy;
    /** 排序类型 **/
    private OrderType orderType;
    /** 函数名称 **/
    private String functionName;
    /** 函数参数 **/
    private List<String> functionParams;
    /** 源字符串 **/
    private String original;

    /** 获取排序字段 **/
    public void setOrderBy(String orderBy) {
        this.orderBy = orderBy;
    }

    /** 设置排序字段 **/
    public String getOrderBy() {
        return orderBy;
    }

    /** 获取排序类型 **/
    public void setOrderType(OrderType orderType) {
        this.orderType = orderType;
    }

    /** 设置排序字段 **/
    public OrderType getOrderType() {
        return orderType != null ? orderType : OrderType.ASC;
    }

    /** 函数名称 **/
    public String getFunctionName() {
        return functionName;
    }

    /** 函数名称 **/
    public void setFunctionName(String functionName) {
        this.functionName = functionName;
    }

    /** 函数参数 **/
    public List<String> getFunctionParams() {
        return functionParams;
    }

    /** 函数参数 **/
    public void setFunctionParams(List<String> functionParams) {
        this.functionParams = functionParams;
    }

    /** 源字符串 **/
    public String getOriginal() {
        return original;
    }

    /** 源字符串 **/
    public void setOriginal(String original) {
        this.original = original;
    }

    /**
     * 获取唯一的字符串参数<br>
     * 如 include(u.userType,'GlobalDecode.userType') 返回 GlobalDecode.userType<br>
     * 如果不是两个参数, 或第1个参数不是字段名, 或第2个参数不是单括号包围的字符串, 将返回null
     * 
     * @return 返回唯一的那个字符串参数
     */
    public String getOnlyStringParam() {
        if (functionParams != null && functionParams.size() == 2) {
            String field = functionParams.get(0);
            if (!isFieldParam(field)) {
                return null;
            }
            String param = functionParams.get(1);
            if (StringParser.isWrappedBySingleQuotationMark(param)) {
                return StringParser.unwrapSingleQuotationMark(param);
            }
        }
        return null;
    }

    @Override
    public boolean isEmpty() {
        return VerifyTools.isBlank(orderBy);
    }

    @Override
    public Ordering copy() {
        Ordering instance = new Ordering();
        copyTo(instance);
        return instance;
    }

    public void copyTo(Ordering instance) {
        instance.setOrderBy(this.getOrderBy());
        instance.setOrderType(this.getOrderType());
        instance.setFunctionName(this.getFunctionName());
        instance.setFunctionParams(this.getFunctionParams());
    }

    @Override
    public String toString() {
        if (original != null && original.length() > 0) {
            return original;
        } else {
            return orderBy + " " + getOrderType();
        }
    }

    /** 判断是不是字段参数, userName 或 t.orderState **/
    public static boolean isFieldParam(String string) {
        if (VerifyTools.isExists(string.toLowerCase(), "true", "false", "null")) {
            return false;
        }
        int dotIndex = string.indexOf('.');
        if (dotIndex == 0) {
            return false;
        } else if (dotIndex < 0) {
            return StringTools.isWordString(string);
        } else {
            String prefix = string.substring(0, dotIndex);
            String suffix = string.substring(dotIndex + 1);
            return StringTools.isWordString(prefix) && StringTools.isWordString(suffix);
        }
    }
}
