package com.gitee.qdbp.tools.excel;

import java.net.URL;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.testng.Assert;
import com.gitee.qdbp.tools.excel.utils.ExcelTools;
import com.gitee.qdbp.tools.files.PathTools;

/**
 * 合并单元格取值测试
 *
 * @author zhaohuihua
 * @version 20240623
 */
public class MergedRegionTest {

    public static void main(String[] args) throws Exception {
        URL sourceExcel = PathTools.findClassResource(ExcelMultiHeadTest.class, "员工信息导入.1.xlsx");
        System.out.println("sourceExcel = " + PathTools.toUriPath(sourceExcel));

        try (Workbook workbook = WorkbookFactory.create(sourceExcel.openStream())) {
            Sheet sheet = workbook.getSheetAt(0);
            // 第二行
            Row row2 = sheet.getRow(1);
            Row row3 = sheet.getRow(2);
            // 第二行DEFG在2/3行合并, 值为[基本信息]
            {
                Object D2 = ExcelTools.findCellValueOnSameRow(row2, 3);
                Object E2 = ExcelTools.findCellValueOnSameRow(row2, 4);
                Object F2 = ExcelTools.findCellValueOnSameRow(row2, 5);
                Object G2 = ExcelTools.findCellValueOnSameRow(row2, 6);
                Object D3 = ExcelTools.findCellValueOnSameRow(row3, 3);
                Object E3 = ExcelTools.findCellValueOnSameRow(row3, 4);
                Object F3 = ExcelTools.findCellValueOnSameRow(row3, 5);
                Object G3 = ExcelTools.findCellValueOnSameRow(row3, 6);
                System.out.println("D2 = " + D2);
                System.out.println("E2 = " + E2);
                System.out.println("F2 = " + F2);
                System.out.println("G2 = " + G2);
                System.out.println("D3 = " + D3);
                System.out.println("E3 = " + E3);
                System.out.println("F3 = " + F3);
                System.out.println("G3 = " + G3);
                Assert.assertEquals(E2, D2);
                Assert.assertEquals(F2, D2);
                Assert.assertEquals(G2, D2);
                Assert.assertNull(D3);
                Assert.assertNull(E3);
                Assert.assertNull(F3);
                Assert.assertNull(G3);
            }
            {
                Object D2 = ExcelTools.findCellValueOnSameColumn(row2, 3);
                Object E2 = ExcelTools.findCellValueOnSameColumn(row2, 4);
                Object F2 = ExcelTools.findCellValueOnSameColumn(row2, 5);
                Object G2 = ExcelTools.findCellValueOnSameColumn(row2, 6);
                Object D3 = ExcelTools.findCellValueOnSameColumn(row3, 3);
                Object E3 = ExcelTools.findCellValueOnSameColumn(row3, 4);
                Object F3 = ExcelTools.findCellValueOnSameColumn(row3, 5);
                Object G3 = ExcelTools.findCellValueOnSameColumn(row3, 6);
                System.out.println("D2 = " + D2);
                System.out.println("E2 = " + E2);
                System.out.println("F2 = " + F2);
                System.out.println("G2 = " + G2);
                System.out.println("D3 = " + D3);
                System.out.println("E3 = " + E3);
                System.out.println("F3 = " + F3);
                System.out.println("G3 = " + G3);
                Assert.assertEquals(D3, D2);
                Assert.assertNull(E2);
                Assert.assertNull(F2);
                Assert.assertNull(G2);
                Assert.assertNull(E3);
                Assert.assertNull(F3);
                Assert.assertNull(G3);
            }
        }
    }
}
