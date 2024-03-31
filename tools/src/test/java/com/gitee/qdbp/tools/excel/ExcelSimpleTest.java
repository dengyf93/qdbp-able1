package com.gitee.qdbp.tools.excel;

import java.io.File;
import java.net.URL;
import java.util.Date;
import java.util.List;
import com.gitee.qdbp.tools.excel.model.FailedInfo;
import com.gitee.qdbp.tools.excel.utils.MetadataTools;
import com.gitee.qdbp.tools.files.PathTools;
import com.gitee.qdbp.tools.utils.DateTools;
import com.gitee.qdbp.tools.utils.JsonTools;

public class ExcelSimpleTest {

    public static void main(String[] args) throws Exception {
        URL configPath = PathTools.findClassResource(ExcelSimpleTest.class, "ExcelSimpleTest.properties");
        URL sourceExcel = PathTools.findClassResource(ExcelSimpleTest.class, "员工信息导入.1.xlsx");
        System.out.println("configPath = " + PathTools.toUriPath(configPath));
        System.out.println("sourceExcel = " + PathTools.toUriPath(sourceExcel));

        XMetadata metadata = MetadataTools.parseProperties(configPath);
        XExcelParser parser = new XExcelParser(metadata);
        ImportResult<EmployeeInfo> result = parser.parseAsBean(sourceExcel, EmployeeInfo.class);

        int fail = result.getFailed().size();
        int succ = result.getTotal() - fail;
        System.out.printf("finished: succ=%s, fail=%s%n", succ, fail);
        if (succ != 8 || fail != 2) {
            throw new Exception("不符合预期结果: succ!=8, fail!=2");
        }
        System.out.println("---------------");
        System.out.println("fail: " + fail);
        for (FailedInfo item : result.getFailed()) {
            System.out.println(JsonTools.toLogString(item));
        }
        List<EmployeeInfo> employees = result.getContents();
        System.out.println("---------------");
        System.out.println("succ: " + succ);
        for (EmployeeInfo item : employees) {
            System.out.println(JsonTools.toLogString(item));
        }
        System.out.println("---------------");

        URL templatePath = PathTools.findClassResource(ExcelSimpleTest.class, "员工信息(模板).1.xlsx");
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
