package com.gitee.qdbp.tools.chart;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import com.gitee.qdbp.tools.utils.ConvertTools;
import com.gitee.qdbp.tools.utils.StringTools;
import com.gitee.qdbp.tools.utils.VerifyTools;

/**
 * UI样式工具类
 *
 * @author zhaohuihua
 * @version 20200215
 */
public class UiStyleTools {

    public static void main(String[] args) {
        System.out.println(getDefaultHeitiFontName());
    }
    /** 默认黑体字体表 **/
    // @formatter:off
    private static final String[] DEFAULT_HEITI_FONT_FAMILY = new String[] {
            // windows
            "YaHei:Microsoft YaHei; SimSun; NSimSun; STXihei",
            // linux
            "Source Han:~ Sans CN,~ Serif SC; WenQuanYi:~ Micro Hei, ~ Zen Hei", 
            // Mac OS
            "PingFang:~ SC; Hiragino:~ Sans GB; Heiti:~ SC; STHeiti"
        };
    // @formatter:on

    /** 获取默认黑体字体名称 **/
    public static String getDefaultHeitiFontName() {
        return DefaultHeitiFont.NAME;
    }

    private static class DefaultHeitiFont {

        private static final String NAME = findAvailableFontName(null, DEFAULT_HEITI_FONT_FAMILY);
    }

    /** 查找可用的字体名称 **/
    public static String findAvailableFontName(String chooseNames) {
        return findAvailableFontName(null, StringTools.split(chooseNames, ';'));
    }

    /** 查找可用的字体名称 **/
    public static String findAvailableFontName(String defaults, String chooseNames) {
        return findAvailableFontName(defaults, StringTools.split(chooseNames, ';'));
    }

    /** 查找可用的字体名称 **/
    public static String findAvailableFontName(String[] chooseNames) {
        String font = findAvailableFontName(null, chooseNames);
        if (font != null) {
            return font;
        } else {
            throw new IllegalArgumentException("Font not found: " + ConvertTools.joinToString(chooseNames, "; "));
        }
    }

    /** 查找可用的字体名称 **/
    public static String findAvailableFontName(String defaults, String[] chooseNames) {
        // 解析chooseNames: 先按分号拆分, 再按冒号拆分, 冒号后的按equals处理, 冒号前的按contains处理
        List<String> equalsNames = new ArrayList<>();
        List<String> containsNames = new ArrayList<>();
        for (String groupItem : chooseNames) {
            String[] groupArray = StringTools.split(groupItem, ';');
            for (String groupString : groupArray) {
                int colonIndex = groupString.indexOf(':');
                if (colonIndex < 0) {
                    // 没有分号, equals/contains都处理: Microsoft YaHei, SimSun
                    String[] fontArray = StringTools.split(groupString, ',');
                    for (String fontName : fontArray) {
                        String lowerCaseName = fontName.toLowerCase();
                        equalsNames.add(lowerCaseName);
                        containsNames.add(lowerCaseName);
                    }
                } else {
                    // 有分号, key按contains处理, values按equals处理: Source Han:~ Sans CN
                    String key = groupString.substring(0, colonIndex).trim();
                    String values = groupString.substring(colonIndex + 1).trim();
                    containsNames.add(key.toLowerCase());
                    String[] fontArray = StringTools.split(values, ',');
                    for (String fontName : fontArray) {
                        equalsNames.add(StringTools.replace(fontName, "~", key).toLowerCase());
                    }
                }
            }
        }

        // 获取所有字体
        Font[] fonts = GraphicsEnvironment.getLocalGraphicsEnvironment().getAllFonts();
        List<Font> allFonts = Arrays.asList(fonts);

        // 先按equals查找
        for (String fontName : equalsNames) {
            String matchesName = isMatchesForEquals(fontName, allFonts);
            if (matchesName != null) {
                return matchesName;
            }
        }
        // 字体分类
        List<Font> normalFonts = new ArrayList<>();
        List<Font> boldFonts = new ArrayList<>();
        List<Font> italicFonts = new ArrayList<>();
        for (Font font : allFonts) {
            if (font.isItalic()) {
                italicFonts.add(font);
            } else if (font.isBold()) {
                boldFonts.add(font);
            } else {
                normalFonts.add(font);
            }
        }
        // 先按contains查找非粗体和非斜体
        for (String fontName : containsNames) {
            String matchesName = isMatchesForContains(fontName, normalFonts);
            if (matchesName != null) {
                return matchesName;
            }
        }
        // 再按contains查找粗体
        for (String fontName : containsNames) {
            String matchesName = isMatchesForContains(fontName, boldFonts);
            if (matchesName != null) {
                return matchesName;
            }
        }
        // 再按contains查找斜体
        for (String fontName : containsNames) {
            String matchesName = isMatchesForContains(fontName, italicFonts);
            if (matchesName != null) {
                return matchesName;
            }
        }
        return defaults;
    }

    private static String isMatchesForEquals(String fontName, List<Font> fonts) {
        for (Font font : fonts) {
            String name = font.getName();
            if (name.toLowerCase().equals(fontName)) {
                return name;
            }
            String enName = font.getFontName(Locale.ENGLISH);
            if (enName.toLowerCase().equals(fontName)) {
                return enName;
            }
            String cnName = font.getFontName(Locale.CHINESE);
            if (cnName.toLowerCase().equals(fontName)) {
                return cnName;
            }
        }
        return null;
    }

    private static String isMatchesForContains(String fontName, List<Font> fonts) {
        for (Font font : fonts) {
            String name = font.getName();
            if (name.toLowerCase().contains(fontName)) {
                return name;
            }
            String enName = font.getFontName(Locale.ENGLISH);
            if (enName.toLowerCase().contains(fontName)) {
                return enName;
            }
            String cnName = font.getFontName(Locale.CHINESE);
            if (cnName.toLowerCase().contains(fontName)) {
                return cnName;
            }
        }
        return null;
    }

    /** 解析16进制表示的颜色列表 **/
    public static Color[] parseHexColors(String... strings) {
        VerifyTools.requireNotBlank(strings, "HexColorString");
        List<Color> colors = new ArrayList<>();
        for (String string : strings) {
            if (string.indexOf(',') < 0) {
                colors.add(Color.decode("0x" + string));
            } else {
                String[] words = StringTools.split(string, ',');
                for (String word : words) {
                    colors.add(Color.decode("0x" + word));
                }
            }
        }
        return colors.toArray(new Color[0]);
    }
}
