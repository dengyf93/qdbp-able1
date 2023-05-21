package com.gitee.qdbp.tools.utils;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.List;
import com.gitee.qdbp.tools.files.FileTools;
import com.gitee.qdbp.tools.files.PathTools;

/**
 * 测试结果比对工具
 *
 * @author zhaohuihua
 * @version 20200614
 */
public class AssertTools {

    /** 静态工具类私有构造方法 **/
    private AssertTools() {
    }

    /**
     * 比对两个对象是否深度一致
     * 
     * @param actual 实际对象
     * @param expected 期望对象
     */
    public static void assertDeepEquals(Object actual, Object expected) {
        String owner = "Root object";
        if (expected != null) {
            owner = expected.getClass().getSimpleName();
        } else if (actual != null) {
            owner = actual.getClass().getSimpleName();
        }
        assertDeepEquals(actual, expected, owner);
    }

    /**
     * 比对两个对象是否深度一致
     * 
     * @param actual 实际对象
     * @param expected 期望对象
     */
    public static void assertDeepEquals(Object actual, Object expected, String desc) {
        DeepEqualsAssertion assertion = new DeepEqualsAssertion();
        assertion.assertDeepEquals(actual, expected, desc);
        List<String> errors = assertion.getErrors();
        if (!errors.isEmpty()) {
            String msg = "caught " + errors.size() + " exceptions!\n" + ConvertTools.joinToString(errors, "\n");
            throw new AssertionError(msg);
        }
    }

    /**
     * 按行比较两个文本文件是否一致(〇为通配符)
     * 
     * @param actual 实际的文本文件路径
     * @param expected 对比的文本文件路径
     * @throws IOException 文件不存在或文件读取失败
     */
    public static void assertTextFileEquals(String actual, String expected) throws IOException {
        String aContent = FileTools.readTextContent(new File(actual));
        String eContent = FileTools.readTextContent(new File(expected));
        assertTextLinesEquals(aContent, eContent, expected);
    }

    /**
     * 按行比较两个文本文件是否一致(〇为通配符)
     * 
     * @param actual 实际的文本文件路径
     * @param expected 对比的文本文件路径
     * @throws IOException 文件不存在或文件读取失败
     */
    public static void assertTextFileEquals(File actual, File expected) throws IOException {
        String aContent = FileTools.readTextContent(actual);
        String eContent = FileTools.readTextContent(expected);
        assertTextLinesEquals(aContent, eContent, expected.getName());
    }

    /**
     * 按行比较两个文本文件是否一致(〇为通配符)
     * 
     * @param actual 实际的文本文件路径
     * @param expected 对比的文本文件路径
     * @throws IOException 文件不存在或文件读取失败
     */
    public static void assertTextFileEquals(URL actual, URL expected) throws IOException {
        String aContent = PathTools.downloadString(actual);
        String eContent = PathTools.downloadString(expected);
        assertTextLinesEquals(aContent, eContent, PathTools.getFileName(expected.toString()));
    }

    /**
     * 按行比较两个文本内容是否一致(〇为通配符)
     * 
     * @param actual 实际文本内容
     * @param expected 期望文本内容
     */
    public static void assertTextLinesEquals(String actual, String expected) {
        assertTextLinesEquals(actual, expected, null);
    }

    /**
     * 按行比较两个文本内容是否一致(〇为通配符)
     * 
     * @param actual 实际文本内容
     * @param expected 期望文本内容
     * @param desc 描述信息
     */
    public static void assertTextLinesEquals(String actual, String expected, String desc) {
        String[] actualLines = splitStringByNewline(actual);
        String[] expectLines = splitStringByNewline(expected);
        int aLines = actualLines.length;
        int eLines = expectLines.length;
        if (aLines != eLines) {
            String msg = "Number of text lines is not equals, expected = " + eLines + ", actual = " + aLines;
            throw new AssertionError(desc == null ? msg : (desc + ' ' + msg));
        }
        for (int i = 0; i < aLines; i++) {
            String aString = actualLines[i];
            String eString = expectLines[i];
            if (checkTextEquals(aString, eString)) {
                continue;
            }

            StringBuilder msg = new StringBuilder();
            if (desc != null) {
                msg.append(desc).append(' ');
            }
            msg.append("The text on line ").append(i + 1).append(" is not equals");
            if (aString.length() <= 10 && eString.length() <= 10) {
                msg.append(", expected = ").append(eString).append(", actual = ").append(aString);
            } else {
                msg.append("\n\texpected = ").append(eString).append("\n\tactual   = ").append(aString);
            }
            throw new AssertionError(msg);
        }
    }

    /**
     * 按行比较两个文本内容是否一致(〇为通配符)
     * 
     * @param actual 实际文本内容
     * @param expected 期望文本文件
     * @throws IOException 文件不存在或文件读取失败
     */
    public static void assertTextLinesEquals(String actual, File expected) throws IOException {
        assertTextLinesEquals(actual, expected, expected.getName());
    }

    /**
     * 按行比较两个文本内容是否一致(〇为通配符)
     * 
     * @param actual 实际文本内容
     * @param expected 期望文本文件
     * @param desc 描述信息
     * @throws IOException 文件不存在或文件读取失败
     */
    public static void assertTextLinesEquals(String actual, File expected, String desc) throws IOException {
        String eContent = FileTools.readTextContent(expected);
        assertTextLinesEquals(actual, eContent, desc);
    }

    /**
     * 按行比较两个文本内容是否一致(〇为通配符)
     * 
     * @param actual 实际文本内容
     * @param expected 期望文本文件
     * @throws IOException 文件不存在或文件读取失败
     */
    public static void assertTextLinesEquals(String actual, URL expected) throws IOException {
        assertTextLinesEquals(actual, expected, PathTools.getFileName(expected.toString()));
    }

    /**
     * 按行比较两个文本内容是否一致(〇为通配符)
     * 
     * @param actual 实际文本内容
     * @param expected 期望文本文件
     * @param desc 描述信息
     * @throws IOException 文件不存在或文件读取失败
     */
    public static void assertTextLinesEquals(String actual, URL expected, String desc) throws IOException {
        String eContent = PathTools.downloadString(expected);
        assertTextLinesEquals(actual, eContent, desc);
    }

    protected static boolean checkTextEquals(String aString, String eString) {
        if (aString.length() != eString.length()) {
            return false;
        }
        char[] a = aString.toCharArray();
        char[] e = eString.toCharArray();
        for (int i = a.length - 1; i >= 0; i--) {
            // '\u3007' = 〇, 通配符
            if (e[i] != '\u3007' && a[i] != e[i]) {
                return false;
            }
        }
        return true;
    }

    private static String[] splitStringByNewline(String string) {
        // \r\n替换为\n, 单独的\r替换为\n
        string = StringTools.replace(string, "\r\n", "\n", "\r", "\n");
        return StringTools.split(string, false, '\n');
    }
}
