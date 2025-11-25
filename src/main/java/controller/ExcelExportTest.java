package controller;

import Utils.ExcelUtils;
import Utils.RandomObjectGenerator;
import cn.hutool.core.date.DateUtil;
import domain.DownloadCenterConfigDO;
import domain.Student;
import enums.ExceptionTypeEnum;
import exception.ExportException;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * Created by Cheung on 2017/12/19.
 *
 * @author Cheung
 * @version 2.0.0
 * @date 2018/4/19
 */
public class ExcelExportTest {


    public static void main(String[] args) throws Exception {
        /**
         * 模拟100W条数据,存入JsonArray,此处使用fastJson(号称第一快json解析)快速解析大数据量数据
         * 至于容量问题,Java数组的length必须是非负的int，所以它的理论最大值就是java.lang.Integer.MAX_VALUE = 2^31-1 = 2147483647。
         * 由于xlsx最大支持行数为1048576行,此处模拟了1048573调数据,剩下的3条占用留给自定义的excel的头信息和列项.
         */

        List<List<String>> head = Arrays.asList(
                Arrays.asList("基本信息", "姓名"),
                Arrays.asList("基本信息", "年龄"),
                Arrays.asList("基本信息", "生日"),
                Arrays.asList("基本信息", "身高"),
                Arrays.asList("基本信息", "体重"),
                Arrays.asList("基本信息", "性别"),
                Arrays.asList("测试数据", "测试整数"),
                Arrays.asList("测试数据", "测试时间", "测试时间1"),
                Arrays.asList("测试数据", "测试时间", "测试时间2"),
                Arrays.asList("测试数据", "测试时间", "测试时间3"),
                Arrays.asList("测试数据", "测试枚举")
        );

        // int count = 100000;
        // int count = 1000000;
        int count = 10000;

        List<Student> studentList = RandomObjectGenerator.generateList(count, Student.class);
        DownloadCenterConfigDO config = getConfig();

        File file = new File("D://ExcelExportDemo/");
        if (!file.exists()) file.mkdirs();// 创建该文件夹目录
        try {
            System.out.println("正在导出xlsx...");
            long start = System.currentTimeMillis();
            String fileName = "测试导出文件";
            ByteArrayInputStream result = null;
            try {
                if (count > config.getFileSplitCount()) {
                    result = ExcelUtils.exportExcelZIP(Student.class, studentList, fileName, LocalDateTime.now(), head, config);
                    // 例如写出到磁盘
                    try (FileOutputStream fos = new FileOutputStream("D://ExcelExportDemo/测试导出文件.zip")) {
                        result.transferTo(fos);
                    }
                } else {
                    result = ExcelUtils.exportExcel(Student.class, studentList, head, config);
                    OutputStream os = Files.newOutputStream(Paths.get("D://ExcelExportDemo/" + fileName + "_0_" + DateUtil.format(new Date(), "yyyy-MM-dd'T'HHmmss.SSS") + ".xlsx"));
                    os.write(result.readAllBytes());
                    os.flush();// 刷新此输出流并强制将所有缓冲的输出字节写出
                    os.close();// 关闭流
                }
            } catch (IOException e) {
//                log.error("数据导出异常：{}", e.getMessage(), e);
                throw new ExportException(ExceptionTypeEnum.FILL_ERROR);
            } finally {
                if (result != null) {
                    result.close();
                }
            }
            System.out.println("导出完成...共" + count + "条数据,用时" + (System.currentTimeMillis() - start) + "毫秒");
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private static DownloadCenterConfigDO getConfig() {
        DownloadCenterConfigDO config = new DownloadCenterConfigDO();
        config.setId(1L);
        config.setEnableAlternateColor(true);
        config.setEnableEnumConversion(true);
        config.setAlternateColorSetting("#FFFECB");
        config.setPageSize(2000);
        config.setFileSplitCount(50000);
        config.setHeaderDefaultHeight(18.5f);
        config.setHeaderDefaultFontSize((short) 14);
        config.setHeaderDefaultBackColor("#C0C0C0");
        config.setDataDefaultHeight(15f);
        return config;
    }
}
