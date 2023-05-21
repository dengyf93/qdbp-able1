package com.gitee.qdbp.tools.utils;

import java.util.ArrayList;
import java.util.List;

/**
 * 迪卡尔积测试类
 *
 * @author zhaohuihua
 * @version 20220206
 */
public class CartesianTest {

    public static void main(String[] args) {
        List<List<String>> sources = new ArrayList<>();
        sources.add(StringTools.splits("A1|A2|A3"));
        sources.add(StringTools.splits("B1|B2"));
        sources.add(StringTools.splits("C1|C2|C3|C4"));
        List<List<String>> targets = ConvertTools.toCartesianList(sources);
        for (List<String> list : targets) {
            System.out.println(ConvertTools.joinToString(list));
        }
    }
}
