package com.gitee.qdbp.tools.excel;

import java.io.File;
import java.net.URL;
import java.util.Date;
import java.util.List;
import java.util.Map;
import com.gitee.qdbp.tools.excel.condition.NameListCondition;
import com.gitee.qdbp.tools.excel.model.FailedInfo;
import com.gitee.qdbp.tools.excel.utils.MetadataTools;
import com.gitee.qdbp.tools.files.PathTools;
import com.gitee.qdbp.tools.utils.DateTools;
import com.gitee.qdbp.tools.utils.JsonTools;

/**
 * 多级表头测试
 *
 * @author zhaohuihua
 * @version 20240623
 */
public class ExcelMultiHeadTest {

    public static void main(String[] args) throws Exception {
        URL sourceExcel = PathTools.findClassResource(ExcelMultiHeadTest.class, "员工信息导入.1.xlsx");
        System.out.println("sourceExcel = " + PathTools.toUriPath(sourceExcel));

        XMetadata metadata = new XMetadata();
        metadata.setSheetNames(new NameListCondition("!说明"));
        metadata.setFieldRows(MetadataTools.parseIndexRange("1-3"));
        metadata.setFieldSeparator("/");
        metadata.setValidRequired(false);
        metadata.setAutoSkipTopRows(true);
        metadata.setSkipRowWhen(MetadataTools.parseCellEqualsCondition("{A:'注意：前面加*的为必填项'}"));
        XExcelParser parser = new XExcelParser(metadata);
        ImportResult<Map<String, Object>> result = parser.parseAsMap(sourceExcel);

        int fail = result.getFailed().size();
        int succ = result.getTotal() - fail;
        System.out.printf("finished: succ=%s, fail=%s%n", succ, fail);
        System.out.println("---------------");
        System.out.println("fail: " + fail);
        for (FailedInfo item : result.getFailed()) {
            System.out.println(JsonTools.toLogString(item));
        }
        List<Map<String, Object>> employees = result.getContents();
        System.out.println("---------------");
        System.out.println("succ: " + succ);
        for (Map<String, Object> item : employees) {
            System.out.println(JsonTools.toLogString(item));
        }
        System.out.println("---------------");

        URL templatePath = PathTools.findClassResource(ExcelMultiHeadTest.class, "员工信息(模板).1.xlsx");
        String saveFolder = PathTools.getOutputFolder(sourceExcel, "./");
        String targetExcel = PathTools.concat(saveFolder, "员工信息导出.1.xlsx");
        System.out.println("templatePath = " + PathTools.toUriPath(templatePath));
        System.out.println("targetExcel = " + targetExcel);

        // 导出
        XExcelExporter exporter = new XExcelExporter(metadata);
        Date start = new Date();
        exporter.export(employees, templatePath, new File(targetExcel));

        System.out.println("export successful, " + DateTools.toDurationMillisString(start));
    }
}
