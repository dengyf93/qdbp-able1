package com.gitee.qdbp.tools.parse;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 方法参数解析结果
 *
 * @author zhaohuihua
 * @version 20210424
 */
public class MethodParamItems implements Serializable {

    /** serialVersionUID **/
    private static final long serialVersionUID = 1L;

    /** 参数列表 **/
    private List<String> items = new ArrayList<>();
    /** 开始位置 **/
    private int startIndex;
    /** 结束位置 **/
    private int endIndex;
    /** 左括号 **/
    private String leftBracket;
    /** 右括号 **/
    private String rightBracket;

    /** 参数列表 **/
    public List<String> getItems() {
        return items;
    }

    /** 参数列表 **/
    protected void setItems(List<String> items) {
        this.items = items;
    }

    /** 开始位置 **/
    public int getStartIndex() {
        return startIndex;
    }

    /** 开始位置 **/
    protected void setStartIndex(int startIndex) {
        this.startIndex = startIndex;
    }

    /** 结束位置 **/
    public int getEndIndex() {
        return endIndex;
    }

    /** 结束位置 **/
    protected void setEndIndex(int endIndex) {
        this.endIndex = endIndex;
    }

    /** 左括号 **/
    public String getLeftBracket() {
        return leftBracket;
    }

    /** 左括号 **/
    protected void setLeftBracket(String leftBracket) {
        this.leftBracket = leftBracket;
    }

    /** 右括号 **/
    public String getRightBracket() {
        return rightBracket;
    }

    /** 右括号 **/
    protected void setRightBracket(String rightBracket) {
        this.rightBracket = rightBracket;
    }
}
