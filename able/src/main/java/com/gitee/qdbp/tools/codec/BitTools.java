package com.gitee.qdbp.tools.codec;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.gitee.qdbp.tools.utils.StringTools;

/**
 * Bit工具类
 *
 * @author zhaohuihua
 * @version 170323
 */
public abstract class BitTools {

    /**
     * 按位解析字符串<br>
     * BitUtils.formString("11110000");<br>
     * BitUtils.formString("11111111");<br>
     *
     * @param string 二进制字符串
     * @return byte数字
     */
    public static byte formString(String string) {
        // Byte.parseByte("11111111", 2); // Value out of range
        return (byte) Integer.parseInt(string.replace(" ", ""), 2);
    }

    /**
     * 按位解析字符串<br>
     * BitUtils.formString("11110000", "00001111", "11111111");
     *
     * @param one 参数1
     * @param two 参数2
     * @param more 更多参数
     * @return byte数组
     */
    public static byte[] formString(String one, String two, String... more) {
        List<String> list = new ArrayList<>();
        list.add(one);
        list.add(two);
        if (more.length > 0) {
            Collections.addAll(list, more);
        }
        byte[] bytes = new byte[list.size()];
        for (int i = 0; i < list.size(); i++) {
            bytes[i] = formString(list.get(i));
        }
        return bytes;
    }

    /**
     * 按位转换为字符串<br>
     * BitUtils.toString(0xFF); = 11111111<br>
     * BitUtils.toString(0x0F); = 00001111<br>
     *
     * @param b byte数字
     * @return 二进制字符串
     */
    public static String toString(int b) {
        int unsigned = b & 0xFF;
        String string = Integer.toString(unsigned, 2);
        return StringTools.pad(string, '0', 8);
    }

    /**
     * 按位读取
     *
     * @param b byte数字
     * @param p 位置, 从左向右算, 从1开始, 左边第1位=1, 右边第1位=8
     * @return 二进制位:0/1
     */
    public static int get(byte b, int p) {
        if (p < 1 || p > 8) {
            throw new IllegalArgumentException("position out of range: p >= 1 && p <= 8");
        }
        return (b >> (8 - p) & 1);
    }

    /**
     * 按位判断状态
     *
     * @param b byte数字
     * @param p 位置(1~8), 从左向右算, 从1开始, 左边第1位=1, 右边第1位=8
     * @return 状态: 1=true, 0=false
     */
    public static boolean state(byte b, int p) {
        return get(b, p) == 1;
    }

    /**
     * 布尔值转换为字节数组
     *
     * @param data 一个布尔值
     * @return 长度为 1 的字节数组
     */
    public static byte[] toBytes(boolean data) {
        return BitConverter.getBytes(data);
    }

    /**
     * short型数字转换为字节数组
     *
     * @param data short型数字
     * @return 长度为 2 的字节数组
     */
    public static byte[] toBytes(short data) {
        return BitConverter.getBytes(data);
    }

    /**
     * char型字符转换为字节数组
     *
     * @param data 字符
     * @return 长度为 2 的字节数组
     */
    public static byte[] toBytes(char data) {
        return BitConverter.getBytes(data);
    }

    /**
     * 整形数字转换为字节数组
     *
     * @param data 整形数字
     * @return 长度为 4 的字节数组
     */
    public static byte[] toBytes(int data) {
        return BitConverter.getBytes(data);
    }

    /**
     * long形数字转换为字节数组
     *
     * @param data long形数字
     * @return 长度为 4 的字节数组
     */
    public static byte[] toBytes(long data) {
        return BitConverter.getBytes(data);
    }

    /**
     * float形数字转换为字节数组
     *
     * @param data float形数字
     * @return 长度为 4 的字节数组
     */
    public static byte[] toBytes(float data) {
        return BitConverter.getBytes(data);
    }

    /**
     * double形数字转换为字节数组
     *
     * @param data double形数字
     * @return 长度为 8 的字节数组
     */
    public static byte[] toBytes(double data) {
        return BitConverter.getBytes(data);
    }

    /**
     * 字节数组转换为布尔值
     *
     * @param bytes 字节数组 (只会取前1位)
     * @return 布尔值
     */
    public static boolean toBoolean(byte[] bytes) {
        return BitConverter.toBoolean(bytes);
    }

    /**
     * 字节数组转换为short型数字
     *
     * @param bytes 字节数组 (只会取前2位)
     * @return short型数字
     */
    public static short toShort(byte[] bytes) {
        return BitConverter.toShort(bytes);
    }

    /**
     * 字节数组转换为整形数字
     *
     * @param bytes 字节数组 (只会取前4位)
     * @return 整形数字
     */
    public static int toInteger(byte[] bytes) {
        return BitConverter.toInt(bytes);
    }

    /**
     * 字节数组转换为long形数字
     *
     * @param bytes 字节数组 (只会取前8位)
     * @return long形数字
     */
    public static long toLong(byte[] bytes) {
        if (bytes.length == 4) {
            return BitConverter.toInt(bytes);
        } else {
            return BitConverter.toLong(bytes);
        }
    }

    /**
     * 字节数组转换为float形数字
     *
     * @param bytes 字节数组 (只会取前4位)
     * @return float形数字
     */
    public static float toFloat(byte[] bytes) {
        return BitConverter.toFloat(bytes);
    }

    /**
     * 字节数组转换为double形数字
     *
     * @param bytes 字节数组 (只会取前8位)
     * @return double形数字
     */
    public static double toDouble(byte[] bytes) {
        if (bytes.length == 4) {
            return BitConverter.toFloat(bytes);
        } else {
            return BitConverter.toDouble(bytes);
        }
    }


    /**
     * 字节数组转换为char字符
     *
     * @param bytes 字节数组 (只会取前2位)
     * @return char字符
     */
    public static char toCharacter(byte[] bytes) {
        return BitConverter.toChar(bytes);
    }
}
