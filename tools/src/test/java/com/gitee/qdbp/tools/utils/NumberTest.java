package com.gitee.qdbp.tools.utils;

import java.math.BigDecimal;
import org.testng.Assert;
import org.testng.annotations.Test;

@Test
public class NumberTest {

    @Test
    public void testConvertToDouble() {
        Assert.assertEquals(NumberTools.toDouble("1.0"), 1.0);
        Assert.assertEquals(NumberTools.toDouble("8.00"), 8.0);
        Assert.assertEquals(NumberTools.toDouble("8.88"), 8.88);
        Assert.assertEquals(NumberTools.toDouble("88888888.88"), 88888888.88);

        Assert.assertEquals(NumberTools.toDouble("-1.0"), -1.0);
        Assert.assertEquals(NumberTools.toDouble("-8.00"), -8.0);
        Assert.assertEquals(NumberTools.toDouble("-8.88"), -8.88);
        Assert.assertEquals(NumberTools.toDouble("-88888888.88"), -88888888.88);

        Assert.assertEquals(NumberTools.toDouble("4.9e-324"), Double.MIN_VALUE);
        Assert.assertEquals(NumberTools.toDouble("1.7976931348623157e+308"), Double.MAX_VALUE);
    }

    @Test
    public void testToPlainString() {
        // 值为8.888888888E7
        Assert.assertEquals(String.valueOf(88888888.88), "8.888888888E7");
        Assert.assertEquals(NumberTools.toPlainString(88888888.88), "88888888.88");
    }

    @Test(expectedExceptions = NumberFormatException.class)
    public void testOutOfDoubleRange() {
        BigDecimal number = NumberTools.toBigDecimal(Double.MAX_VALUE).add(BigDecimal.ONE);
        String string = NumberTools.toPlainString(number);
        NumberTools.toDouble(string);
    }
}
