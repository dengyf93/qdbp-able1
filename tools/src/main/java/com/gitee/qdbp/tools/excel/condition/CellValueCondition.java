package com.gitee.qdbp.tools.excel.condition;

import java.util.ArrayList;
import java.util.List;
import com.gitee.qdbp.able.matches.StringMatcher;
import com.gitee.qdbp.tools.excel.utils.ExcelTools;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.VerifyTools;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;

/**
 * 单元格值的判断条件 (多个Item为且关系, 必须同时满足)
 *
 * @author zhaohuihua
 * @version 181104
 */
public class CellValueCondition implements MatchesRowCondition {

    /** 判断条件 (多个Item为且关系, 必须同时满足) **/
    // skip.row.when = { A:"小计", H:"元" }
    private List<Item> items;

    public CellValueCondition() {
    }

    public CellValueCondition(Item... items) {
        this.items = ConvertTools.toList(items);
    }

    public CellValueCondition(List<Item> items) {
        this.items = items;
    }

    /** {@inheritDoc} **/
    @Override
    public boolean isMatches(Row row) {
        if (VerifyTools.isBlank(this.items)) {
            return true;
        }
        try {
            for (Item item : this.items) {
                Cell cell = row.getCell(item.getColumn());
                Object cellValue = cell == null ? null : ExcelTools.getCellValue(cell);
                String cellText = cellValue == null ? null : cellValue.toString();
                if (!isMatches(cellValue, cellText, item.getMatcher())) {
                    return false;
                }
            }
        } catch (Exception e) {
            return false;
        }
        return true;
    }

    protected boolean isMatches(Object cellValue, String cellText, StringMatcher matcher) {
        return matcher.matches(cellText);
    }

    public List<Item> getConditions() {
        return items;
    }

    public void setConditions(List<Item> conditions) {
        this.items = conditions;
    }

    public void addCondition(Item item) {
        if (this.items == null) {
            this.items = new ArrayList<>();
        }
        this.items.add(item);
    }

    public void addCondition(int column, StringMatcher matcher) {
        if (this.items == null) {
            this.items = new ArrayList<>();
        }
        this.items.add(new Item(column, matcher));
    }

    public static class Item {

        /** 列序号(从0开始) **/
        private int column;
        /** 匹配规则 **/
        private StringMatcher matcher;

        public Item(int column, StringMatcher matcher) {
            this.column = column;
            this.matcher = matcher;
        }

        public int getColumn() {
            return column;
        }

        public void setColumn(int column) {
            this.column = column;
        }

        public StringMatcher getMatcher() {
            return matcher;
        }

        public void setMatcher(StringMatcher matcher) {
            this.matcher = matcher;
        }
    }

    @Override
    public String toString() {
        if (items == null) {
            return "null";
        }
        List<String> buffer = new ArrayList<>();
        for (Item item : items) {
            if (item == null) {
                buffer.add("null");
            } else {
                String columnName = ExcelTools.columnIndexToName(item.getColumn() + 1);
                buffer.add(columnName + item.getMatcher());
            }
        }
        return this.getClass().getSimpleName() + "[" + ConvertTools.joinToString(buffer) + "]";
    }
}
