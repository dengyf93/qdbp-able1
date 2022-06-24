package com.gitee.qdbp.tools.excel;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.Map;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.gitee.qdbp.able.enums.FileErrorCode;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.tools.excel.utils.ExcelHelper;
import com.gitee.qdbp.tools.files.PathTools;

/**
 * excel2007版解析器
 *
 * @author zhaohuihua
 * @version 160302
 */
public class XExcelParser {

    private static final Logger log = LoggerFactory.getLogger(XExcelParser.class);

    private final XMetadata metadata;

    public XExcelParser(XMetadata metadata) {
        this.metadata = metadata;
    }

    /**
     * 导入Excel, 解析为JavaBean
     *
     * @param file Excel文件
     * @param beanType JavaBean类型
     * @param <T> 泛型
     * @return 导入结果
     * @throws ServiceException 解析失败
     */
    public <T> ImportResult<T> parseAsBean(File file, Class<T> beanType) throws ServiceException {
        try (InputStream input = new FileInputStream(file)) {
            return parseAsBean(input, beanType);
        } catch (FileNotFoundException e) {
            throw new ServiceException(FileErrorCode.FILE_NOT_FOUND).setDetails(file.getPath());
        } catch (IOException e) {
            log.error("read excel error.", e);
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e).setDetails(file.getPath());
        }
    }

    /**
     * 导入Excel, 解析为JavaBean
     *
     * @param file Excel文件
     * @param beanType JavaBean类型
     * @param <T> 泛型
     * @return 导入结果
     * @throws ServiceException 解析失败
     */
    public <T> ImportResult<T> parseAsBean(URL file, Class<T> beanType) throws ServiceException {
        try (InputStream input = file.openStream()) {
            return parseAsBean(input, beanType);
        } catch (FileNotFoundException e) {
            throw new ServiceException(FileErrorCode.FILE_NOT_FOUND).setDetails(PathTools.toUriPath(file));
        } catch (IOException e) {
            log.error("read excel error.", e);
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e);
        }
    }

    /**
     * 导入Excel, 解析为JavaBean
     *
     * @param input Excel文件输入流
     * @param beanType JavaBean类型
     * @param <T> 泛型
     * @return 导入结果
     * @throws ServiceException 解析失败
     */
    public <T> ImportResult<T> parseAsBean(InputStream input, Class<T> beanType) throws ServiceException {
        ImportAsBean<T> callback = new ImportAsBean<>(beanType);
        parse(input, callback);
        return new ImportResult<>(callback.getContents(), callback);
    }

    /**
     * 导入Excel, 解析为JavaBean
     *
     * @param workbook Excel对象
     * @param beanType JavaBean类型
     * @param <T> 泛型
     * @return 导入结果
     * @throws ServiceException 解析失败
     */
    public <T> ImportResult<T> parseAsBean(Workbook workbook, Class<T> beanType) throws ServiceException {
        ImportAsBean<T> callback = new ImportAsBean<>(beanType);
        parse(workbook, callback);
        return new ImportResult<>(callback.getContents(), callback);
    }

    /**
     * 导入Excel, 解析为Map数据
     *
     * @param file Excel文件
     * @return 导入结果
     * @throws ServiceException 解析失败
     */
    public ImportResult<Map<String, Object>> parseAsMap(File file) throws ServiceException {
        try (InputStream input = new FileInputStream(file)) {
            return parseAsMap(input);
        } catch (FileNotFoundException e) {
            throw new ServiceException(FileErrorCode.FILE_NOT_FOUND).setDetails(file.getPath());
        } catch (IOException e) {
            log.error("read excel error.", e);
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e);
        }
    }
    /**
     * 导入Excel, 解析为Map数据
     *
     * @param file Excel文件
     * @return 导入结果
     * @throws ServiceException 解析失败
     */
    public ImportResult<Map<String, Object>> parseAsMap(URL file) throws ServiceException {
        try (InputStream input = file.openStream()) {
            return parseAsMap(input);
        } catch (FileNotFoundException e) {
            throw new ServiceException(FileErrorCode.FILE_NOT_FOUND).setDetails(PathTools.toUriPath(file));
        } catch (IOException e) {
            log.error("read excel error.", e);
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e);
        }
    }

    /**
     * 导入Excel, 解析为Map数据
     *
     * @param input Excel文件输入流
     * @return 导入结果
     * @throws ServiceException 解析失败
     */
    public ImportResult<Map<String, Object>> parseAsMap(InputStream input) throws ServiceException {
        ImportAsMap callback = new ImportAsMap();
        parse(input, callback);
        return new ImportResult<>(callback.getContents(), callback);
    }

    /**
     * 导入Excel, 解析为Map数据
     *
     * @param workbook Excel对象
     * @return 导入结果
     * @throws ServiceException 解析失败
     */
    public ImportResult<Map<String, Object>> parseAsMap(Workbook workbook) throws ServiceException {
        ImportAsMap callback = new ImportAsMap();
        parse(workbook, callback);
        return new ImportResult<>(callback.getContents(), callback);
    }

    /**
     * 解析Excel内容
     *
     * @param file Excel文件
     * @param callback 解析的回调处理类
     * @throws ServiceException 解析失败
     */
    public void parse(File file, ImportCallback callback) throws ServiceException {
        try (InputStream input = new FileInputStream(file)) {
            parse(input, callback);
        } catch (FileNotFoundException e) {
            throw new ServiceException(FileErrorCode.FILE_NOT_FOUND).setDetails(file.getPath());
        } catch (IOException e) {
            log.error("read excel error.", e);
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e);
        }
    }

    /**
     * 解析Excel内容
     *
     * @param file Excel文件
     * @param callback 解析的回调处理类
     * @throws ServiceException 解析失败
     */
    public void parse(URL file, ImportCallback callback) throws ServiceException {
        try (InputStream input = file.openStream()) {
            parse(input, callback);
        } catch (FileNotFoundException e) {
            throw new ServiceException(FileErrorCode.FILE_NOT_FOUND).setDetails(PathTools.toUriPath(file));
        } catch (IOException e) {
            log.error("read excel error.", e);
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR);
        }
    }

    /**
     * 解析Excel内容
     *
     * @param input Excel文件输入流
     * @param callback 解析的回调处理类
     * @throws ServiceException 解析失败
     */
    public void parse(InputStream input, ImportCallback callback) throws ServiceException {
        try (Workbook workbook = WorkbookFactory.create(input)) {
            this.parse(workbook, callback);
        } catch (FileNotFoundException e) {
            throw new ServiceException(FileErrorCode.FILE_NOT_FOUND);
        } catch (IOException e) {
            log.error("read excel error.", e);
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e);
        } catch (Exception e) {
            // poi-ooxml-3.17: org.apache.poi.POIXMLException
            // poi-ooxml-4.1.2: org.apache.poi.ooxml.POIXMLException
            log.error("read excel error.", e);
            if ("InvalidFormatException".equals(e.getClass().getSimpleName())) {
                throw new ServiceException(FileErrorCode.FILE_FORMAT_ERROR, e);
            } else {
                throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e);
            }
        }
    }

    /**
     * 解析Excel内容
     *
     * @param workbook Excel对象
     * @param callback 解析的回调处理类
     * @throws ServiceException 解析失败
     */
    public void parse(Workbook workbook, ImportCallback callback) {
        try {
            callback.init(workbook, metadata);
            for (int i = 0, total = workbook.getNumberOfSheets(); i < total; i++) {
                if (metadata.isEnableSheet(i, workbook.getSheetName(i))) {
                    Sheet sheet = workbook.getSheetAt(i);
                    if (!callback.onSheetStart(sheet, metadata)) {
                        continue; // 返回false跳过该Sheet 
                    }

                    // 解析Sheet
                    ExcelHelper.parse(sheet, metadata, callback);

                    if (!callback.onSheetFinished(sheet, metadata)) {
                        break; // 返回false跳过后面的所有Sheet 
                    }
                }
            }
            callback.finish(workbook, metadata);
        } catch (Exception e) {
            // poi-ooxml-3.17: org.apache.poi.POIXMLException
            // poi-ooxml-4.1.2: org.apache.poi.ooxml.POIXMLException
            log.error("read excel error.", e);
            if ("InvalidFormatException".equals(e.getClass().getSimpleName())) {
                throw new ServiceException(FileErrorCode.FILE_FORMAT_ERROR, e);
            } else {
                throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e);
            }
        }
    }
}
