package com.gitee.qdbp.tools.utils;

import org.testng.Assert;
import org.testng.annotations.Test;

@Test
public class DurationTest {

    /**
     * 转换为持续时间中文描述字符串<br>
     * 8000=8秒<br>
     * 488000=8分8秒<br>
     * 11288000=3小时8分8秒<br>
     * 97688000=1天3小时8分8秒<br>
     * 31536000000=365天<br>
     */
    @Test
    public void toDurationChineseString() {
        Assert.assertEquals(DateTools.toDurationChineseString(8000), "8秒");
        Assert.assertEquals(DateTools.toDurationChineseString(488000), "8分8秒");
        Assert.assertEquals(DateTools.toDurationChineseString(11288000), "3小时8分8秒");
        Assert.assertEquals(DateTools.toDurationChineseString(97688000), "1天3小时8分8秒");
        Assert.assertEquals(DateTools.toDurationChineseString(31536000000L), "365天");
        Assert.assertEquals(DateTools.toDurationChineseString(31536000001L), "365天1毫秒");
    }

    /**
     * 转换为持续时间字符串(秒级)<br>
     * 8000=00:00:08<br>
     * 488000=00:08:08<br>
     * 11288000=03:08:08<br>
     * 97688000=1DAY 03:08:08<br>
     * 31536000000=365DAY 00:00:00<br>
     */
    @Test
    public void toDurationSecondString() {
        Assert.assertEquals(DateTools.toDurationSecondString(8000), "00:00:08");
        Assert.assertEquals(DateTools.toDurationSecondString(488000), "00:08:08");
        Assert.assertEquals(DateTools.toDurationSecondString(11288000), "03:08:08");
        Assert.assertEquals(DateTools.toDurationSecondString(97688000), "1DAY 03:08:08");
        Assert.assertEquals(DateTools.toDurationSecondString(31536000000L), "365DAY 00:00:00");
        Assert.assertEquals(DateTools.toDurationSecondString(31536000001L), "365DAY 00:00:00");
    }

    /**
     * 转换为持续时间字符串(毫秒级)<br>
     * 8000=00:00:08.000<br>
     * 488000=00:08:08.000<br>
     * 11288000=03:08:08.000<br>
     * 97688000=1DAY 03:08:08.000<br>
     * 31536000000=365DAY 00:00:00.000<br>
     */
    @Test
    public void toDurationMillisString() {
        Assert.assertEquals(DateTools.toDurationMillisString(8000), "00:00:08.000");
        Assert.assertEquals(DateTools.toDurationMillisString(488000), "00:08:08.000");
        Assert.assertEquals(DateTools.toDurationMillisString(11288000), "03:08:08.000");
        Assert.assertEquals(DateTools.toDurationMillisString(97688000), "1DAY 03:08:08.000");
        Assert.assertEquals(DateTools.toDurationMillisString(31536000000L), "365DAY 00:00:00.000");
        Assert.assertEquals(DateTools.toDurationMillisString(31536000001L), "365DAY 00:00:00.001");
    }
}
