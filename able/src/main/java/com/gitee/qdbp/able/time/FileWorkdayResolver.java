package com.gitee.qdbp.able.time;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import com.gitee.qdbp.able.enums.FileErrorCode;
import com.gitee.qdbp.able.exception.ResourceNotFoundException;
import com.gitee.qdbp.able.exception.ServiceException;
import com.gitee.qdbp.tools.files.PathTools;
import com.gitee.qdbp.tools.utils.DateTools;

/**
 * 从文件中读取节假日的工作日接口
 *
 * @author zhaohuihua
 * @version 20211127
 */
public class FileWorkdayResolver extends SettingWorkdayResolver {

    public FileWorkdayResolver(String file) {
        URL url = PathTools.findResource(file);
        try (InputStream input = url.openStream()) {
            readSettings(input);
        } catch (IOException e) {
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e).setDetails(PathTools.toUriPath(url));
        }
    }

    public FileWorkdayResolver(File file) {
        try (InputStream input = new FileInputStream(file)) {
            readSettings(input);
        } catch (FileNotFoundException e) {
            String desc = "File location [" + file.getAbsolutePath() + "]";
            throw new ResourceNotFoundException(desc + " do not exist");
        } catch (IOException e) {
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e).setDetails(file.getAbsolutePath());
        }
    }

    public FileWorkdayResolver(URL url) {
        try (InputStream input = url.openStream()) {
            readSettings(input);
        } catch (FileNotFoundException e) {
            String desc = "URL location [" + PathTools.toUriPath(url) + "]";
            throw new ResourceNotFoundException(desc + " do not exist");
        } catch (IOException e) {
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e).setDetails(url.toString());
        }
    }

    public FileWorkdayResolver(InputStream input) {
        readSettings(input);
    }

    /** 已经一次性从文件中读取了所有配置, 因此始终返回true **/
    @Override
    protected boolean isCached(int day) {
        return true;
    }

    private void readSettings(InputStream input) {
        try (InputStreamReader isr = new InputStreamReader(input);
                BufferedReader reader = new BufferedReader(isr)) {
            List<Date> holidays = new ArrayList<>();
            List<Date> workdays = new ArrayList<>();
            boolean isHoliday = true;
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.length() == 0) {
                    continue; // 空行
                }
                String trimed = line.trim();
                if (trimed.startsWith("#") || trimed.startsWith("!")) {
                    continue; // 注释
                }
                if (trimed.length() == 0) {
                    continue; // 空行
                }
                if (line.startsWith("holidays")) {
                    isHoliday = true;
                    continue;
                }
                if (line.startsWith("workdays")) {
                    isHoliday = false;
                    continue;
                }
                try {
                    Date date = DateTools.parse(line);
                    if (isHoliday) {
                        holidays.add(date);
                    } else {
                        workdays.add(date);
                    }
                } catch (Exception ignore) {
                }
            }
            if (!holidays.isEmpty() || !workdays.isEmpty()) {
                this.putDateToCache(holidays, workdays);
            }
        } catch (IOException e) {
            throw new ServiceException(FileErrorCode.FILE_READ_ERROR, e);
        }
    }
}
