package Utils;

import annotation.ConditionColor;
import annotation.ExportField;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import condition.factory.ConditionHandlerFactory;
import condition.handler.ConditionHandler;
import constant.ExportCenterCommonConfig;
import domain.CustomHeaderNode;
import domain.DownloadCenterConfigDO;
import domain.ExportCoreInfo;
import domain.ExportFieldCoreInfo;
import enums.ExceptionTypeEnum;
import exception.ExportException;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.ss.util.RegionUtil;
import org.apache.poi.xssf.streaming.SXSSFCell;
import org.apache.poi.xssf.streaming.SXSSFRow;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Created by Cheung on 2017/12/19.
 * <p>
 * Apache POI操作Excel对象
 * HSSF：操作Excel 2007之前版本(.xls)格式,生成的EXCEL不经过压缩直接导出
 * XSSF：操作Excel 2007及之后版本(.xlsx)格式,内存占用高于HSSF
 * SXSSF:从POI3.8 beta3开始支持,基于XSSF,低内存占用,专门处理大数据量(建议)。
 * <p>
 * 注意:
 * 值得注意的是SXSSFWorkbook只能写(导出)不能读(导入)
 * <p>
 * 说明:
 * .xls格式的excel(最大行数65536行,最大列数256列)
 * .xlsx格式的excel(最大行数1048576行,最大列数16384列)
 */
public class ExcelUtils {

    /**
     * 导出Excel(.xlsx)格式
     *
     * @param clazz    表格头信息集合
     * @param dataList 数据数组
     */
    public static <T> List<SXSSFWorkbook> exportExcelWorkbook(Class<T> clazz,
                                                              List<T> dataList,
                                                              List<List<String>> customHead,
                                                              DownloadCenterConfigDO config) {

        // 创建一个workbook集合
        List<SXSSFWorkbook> workbooks = new ArrayList<>();
        int sheetMaxCount = config.getFileSplitCount();
        // 设置文件切分的边界值
        int limit = dataList.size() / sheetMaxCount;
        int residue = dataList.size() % sheetMaxCount > 0 ? dataList.size() : 0;

        // 反射解析返回对象
        ExportCoreInfo exportCoreInfo = getExportCoreInfo(clazz);
        List<ExportFieldCoreInfo> fieldCoreInfoList = exportCoreInfo.getFieldCoreInfoList();

        for (int i = 0; i <= limit; i++) {
            // 大于1000行时会把之前的行写入硬盘
            SXSSFWorkbook workbook = new SXSSFWorkbook(ExportCenterCommonConfig.workbookMaxMemorySize);
            workbook.setCompressTempFiles(true);

            // 切分数据为多个文件
            List<T> subList;
            if (i == limit) {
                if (residue > 0) {
                    subList = dataList.subList(i * sheetMaxCount, residue);
                } else {
                    workbook.dispose();
                    break;
                }
            } else {
                subList = dataList.subList(i * sheetMaxCount, (i + 1) * sheetMaxCount);
            }

            // 生成一个表格
            SXSSFSheet sheet = workbook.createSheet();

            // 设置表头和列宽
            int dataStartRow = setHeadAndWidth(sheet, subList.size(), fieldCoreInfoList, initHeaderStyle(workbook, config), customHead, config);

            // 填充数据
            setData(dataStartRow, subList, sheet, fieldCoreInfoList, workbook, config);

            workbooks.add(workbook);
        }
        return workbooks;
    }

    /**
     * 填充数据
     *
     * @param subList           数据集合
     * @param sheet             表格
     * @param fieldCoreInfoList 表头信息集合
     * @param workbook          workbook
     * @param config            配置信息
     */
    private static <T> void setData(int dataStartRow,
                                    List<T> subList,
                                    SXSSFSheet sheet,
                                    List<ExportFieldCoreInfo> fieldCoreInfoList,
                                    SXSSFWorkbook workbook,
                                    DownloadCenterConfigDO config) {
        CellStyle oddCellStyle = initCellStyle(workbook);
        CellStyle evenCellStyle = initCellStyle(workbook);
        // 设置样式池
        Map<ConditionColor, CellStyle> cellStyleMap = new HashMap<>();
        for (ExportFieldCoreInfo info : fieldCoreInfoList) {
            ExportField exportField = info.getExportField();
            if (exportField != null && ObjectUtil.isNotEmpty(exportField.conditions())) {
                ConditionColor[] conditions = exportField.conditions();
                for (ConditionColor condition : conditions) {
                    CellStyle temp = initCellStyle(workbook);
                    ((XSSFCellStyle) temp).setFillForegroundColor(ExcelColorUtils.fromHex(condition.color()));
                    temp.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                    cellStyleMap.put(condition, temp);
                }
            }
        }
        int rowIndex = dataStartRow;
        for (T rowData : subList) {
            // 生成数据
            SXSSFRow dataRow = sheet.createRow(rowIndex);// 创建行
            dataRow.setHeightInPoints(config.getDataDefaultHeight());
            for (int j = 0; j < fieldCoreInfoList.size(); j++) {
                SXSSFCell cell = dataRow.createCell(j);// 创建单元格
                Method getterMethod = fieldCoreInfoList.get(j).getFieldGetterMethod();
                ExportField exportField = fieldCoreInfoList.get(j).getExportField();
                Object obj;
                try {
                    obj = DataHandleUtils.getFormattedValue(getterMethod.invoke(rowData), exportField, config);
                } catch (Exception e) {
//                    log.error("[Excel转换工具类] 数据转换异常：{}", e.getMessage(), e);
                    throw new ExportException(ExceptionTypeEnum.FILL_ERROR);
                }
                cell.setCellValue(obj.toString());
                if (config.getEnableAlternateColor()) {
                    // 数据行交替颜色
                    if (rowIndex % 2 == 0) {
                        ((XSSFCellStyle) oddCellStyle).setFillForegroundColor(ExcelColorUtils.fromHex(config.getAlternateColorSetting()));
                        oddCellStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
                        cell.setCellStyle(oddCellStyle);
                    } else {
                        cell.setCellStyle(evenCellStyle);
                    }
                } else {
                    // 填充数据-无颜色填充
                    cell.setCellStyle(evenCellStyle);
                }
                // 根据注解设置单元格颜色
                if (exportField != null && ObjectUtil.isNotEmpty(exportField.conditions())) {
                    for (int i = 0; i < exportField.conditions().length; i++) {
                        ConditionColor condition = exportField.conditions()[i];
                        ConditionHandler handler = ConditionHandlerFactory.getHandler(condition.type());
                        if (handler != null && handler.handle(obj, condition.value())) {
                            cell.setCellStyle(cellStyleMap.get(condition));
                        }
                    }
                }

            }
            rowIndex++;
        }
    }

    private static int setHeadAndWidth(SXSSFSheet sheet,
                                       int dataSize,
                                       List<ExportFieldCoreInfo> fieldCoreInfoList,
                                       CellStyle headerStyle,
                                       List<List<String>> customHead,
                                       DownloadCenterConfigDO config) {

        if (ObjectUtil.isEmpty(customHead)) {
            // (单独)冻结表头
            sheet.createFreezePane(0, 1, 0, 1);
            // 设置自动过滤
            CellRangeAddress range = new CellRangeAddress(0, dataSize, 0, fieldCoreInfoList.size() - 1);
            sheet.setAutoFilter(range);

            // 设置表头数据
            // 生成title+head信息
            SXSSFRow headerRow = sheet.createRow(0);
            // 设置行高
            headerRow.setHeightInPoints(config.getHeaderDefaultHeight());
            for (int i = 0; i < fieldCoreInfoList.size(); i++) {
                ExportFieldCoreInfo info = fieldCoreInfoList.get(i);
                int width = Math.max(info.getHeadName().getBytes().length, info.getColumnWidth());
                sheet.setColumnWidth(i, width * ExportCenterCommonConfig.EXCEL_CHAR_LENGTH);
                headerRow.createCell(i).setCellValue(info.getHeadName());
                headerRow.getCell(i).setCellStyle(headerStyle);
            }
            return 1;
        } else {
            //使用自定义表头
            int maxColumn = customHead.size();
            // 获取最大行数
            int maxRow = 0;
            for (List<String> list : customHead) {
                if (list.size() > maxRow) {
                    maxRow = list.size();
                }
            }
            // 构造列的合并参数
            int[] mergeParams = new int[maxColumn];
            for (int i = 0; i < customHead.size(); i++) {
                mergeParams[i] = customHead.get(i).size();
            }

            // (单独)冻结表头
            sheet.createFreezePane(0, maxRow, 0, 1);
            // 构建表头树
            CustomHeaderNode root = buildTree(customHead);
            // 写入表头
            writeHeader(sheet, root, headerStyle, mergeParams);
            // 设置自适应列宽
            List<Integer> configWidthList = fieldCoreInfoList.stream().map(ExportFieldCoreInfo::getColumnWidth).collect(Collectors.toList());
            autoSetColumnWidth(sheet, root, configWidthList);
            // 设置自动过滤
            setAutoFilter(sheet, root, dataSize);
            return maxRow;
        }
    }

    private static CellStyle initHeaderStyle(SXSSFWorkbook workbook,
                                             DownloadCenterConfigDO config) {
        // head样式
        CellStyle headerStyle = workbook.createCellStyle();
        // 居中
        headerStyle.setAlignment(HorizontalAlignment.CENTER);
        headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);

        // 背景色（灰色 #C0C0C0）
        ((XSSFCellStyle) headerStyle).setFillForegroundColor(ExcelColorUtils.fromHex(config.getHeaderDefaultBackColor()));
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

        // 设置表头字体
        Font headerFont = workbook.createFont();
        headerFont.setFontName("宋体");
        headerFont.setFontHeightInPoints(config.getHeaderDefaultFontSize());
        // 字体加粗
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);

        // 黑色边框
        headerStyle.setBorderBottom(BorderStyle.THIN);
        headerStyle.setBorderTop(BorderStyle.THIN);
        headerStyle.setBorderLeft(BorderStyle.THIN);
        headerStyle.setBorderRight(BorderStyle.THIN);
        headerStyle.setBottomBorderColor(IndexedColors.BLACK.getIndex());
        headerStyle.setTopBorderColor(IndexedColors.BLACK.getIndex());
        headerStyle.setLeftBorderColor(IndexedColors.BLACK.getIndex());
        headerStyle.setRightBorderColor(IndexedColors.BLACK.getIndex());

        return headerStyle;
    }

    private static CellStyle initCellStyle(SXSSFWorkbook workbook) {
        // 单元格样式
        CellStyle cellStyle = workbook.createCellStyle();
        cellStyle.setAlignment(HorizontalAlignment.CENTER);
        cellStyle.setVerticalAlignment(VerticalAlignment.CENTER);
        cellStyle.setBorderTop(BorderStyle.THIN);
        cellStyle.setBorderRight(BorderStyle.THIN);
        cellStyle.setBorderBottom(BorderStyle.THIN);
        cellStyle.setBorderLeft(BorderStyle.THIN);

        Font cellFont = workbook.createFont();
        // 普通字体
        cellFont.setBold(false);
        cellStyle.setFont(cellFont);

        return cellStyle;
    }

    /**
     * 将多个内存生成的Excel打包为ZIP的InputStream
     */
    public static <T> ByteArrayInputStream exportExcelZIP(Class<T> clazz,
                                                          List<T> dataList,
                                                          String fileName,
                                                          LocalDateTime exportTime,
                                                          List<List<String>> customHead,
                                                          DownloadCenterConfigDO config) {
        try {
            List<SXSSFWorkbook> workbooks = ExcelUtils.exportExcelWorkbook(clazz, dataList, customHead, config);
            ByteArrayOutputStream zipBaos = new ByteArrayOutputStream();
            try (ZipOutputStream zos = new ZipOutputStream(zipBaos)) {
                String date = DateUtil.format(exportTime, ExportCenterCommonConfig.FILE_NAME_DATE_FORMAT);
                for (int i = 0; i < workbooks.size(); i++) {
                    SXSSFWorkbook wb = workbooks.get(i);
                    ByteArrayOutputStream excelBaos = new ByteArrayOutputStream();
                    wb.write(excelBaos);
                    wb.dispose();

                    ZipEntry entry = new ZipEntry(fileName + "_" + i + "_" + date + ExportCenterCommonConfig.EXCEL_XLSX_SUFFIX);
                    zos.putNextEntry(entry);
                    zos.write(excelBaos.toByteArray());
                    zos.closeEntry();
                }
            }
            ByteArrayInputStream result = new ByteArrayInputStream(zipBaos.toByteArray());
            zipBaos.close();
            return result;
        } catch (Exception e) {
            e.printStackTrace();
//            log.error("[Excel转换工具类] 数据转换异常：{}", e.getMessage(), e);
            throw new ExportException(ExceptionTypeEnum.FILL_ERROR);
        }
    }

    /**
     * 将多个内存生成的Excel打包为ZIP的InputStream
     */
    public static <T> ByteArrayInputStream exportExcel(Class<T> clazz,
                                                       List<T> dataList,
                                                       List<List<String>> customHead,
                                                       DownloadCenterConfigDO config) throws IOException {
        try {
            if (dataList.size() > config.getFileSplitCount()) {
                throw new ExportException("超过单个Excel的导出限制, 当前限制数为: " + config.getFileSplitCount());
            }
            SXSSFWorkbook workbook = ExcelUtils.exportExcelWorkbook(clazz, dataList, customHead, config).getFirst();
            ByteArrayOutputStream excel = new ByteArrayOutputStream();
            workbook.write(excel);
            workbook.dispose();
            ByteArrayInputStream result = new ByteArrayInputStream(excel.toByteArray());
            excel.close();
            return result;
        } catch (Exception e) {
//            log.error("[Excel转换工具类] 数据转换异常：{}", e.getMessage(), e);
            throw new ExportException(ExceptionTypeEnum.FILL_ERROR);
        }
    }

    /**
     * 生成导出核心信息类
     *
     * @param clazz 导出类
     * @return 导出核心信息类
     */
    public static ExportCoreInfo getExportCoreInfo(Class clazz) {
        Class originClazz = clazz;

        //查询字段的详细导出信息 丢入map
        List<ExportFieldCoreInfo> coreInfoArrayList = new ArrayList<>();
        while (!Object.class.equals(clazz)) {
            Field[] parentFields = clazz.getDeclaredFields();
            for (Field field : parentFields) {
                ExportField exportField = field.getAnnotation(ExportField.class);
                if (exportField != null) {
                    ExportFieldCoreInfo exportFieldDto = new ExportFieldCoreInfo();
                    exportFieldDto.setFieldName(field.getName());
                    exportFieldDto.setHeadName(exportField.headName());
                    exportFieldDto.setSort(exportField.sort());
                    exportFieldDto.setColumnWidth(exportField.columnWidth());
                    exportFieldDto.setExportField(exportField);
                    try {
                        exportFieldDto.setFieldGetterMethod(clazz.getDeclaredMethod(getGetterName(field.getName())));
                    } catch (NoSuchMethodException e) {
//                        log.error("[Excel转化工具类] 获取字段getter方法异常：{}", e.getMessage(), e);
                        throw new ExportException(ExceptionTypeEnum.BUILD_EXPORT_INFO_FAIL);
                    }
                    coreInfoArrayList.add(exportFieldDto);
                }
            }
            clazz = clazz.getSuperclass();
        }
        if (coreInfoArrayList.isEmpty()) {
            throw new ExportException(ExceptionTypeEnum.FIELD_EMPTY);
        }
        // 根据注解配置对表头排序
        coreInfoArrayList.sort(Comparator.comparingInt(ExportFieldCoreInfo::getSort));
        // 聚合bean字段名称列表
        List<String> fieldList = coreInfoArrayList.stream().map(ExportFieldCoreInfo::getFieldName).collect(Collectors.toList());
        // 聚合表头名称列表
        List<String> headNameList = coreInfoArrayList.stream().map(ExportFieldCoreInfo::getHeadName).collect(Collectors.toList());

        ExportCoreInfo exportCoreInfo = new ExportCoreInfo();
        exportCoreInfo.setClazz(originClazz);
        exportCoreInfo.setFieldList(fieldList);
        exportCoreInfo.setHeadNameList(headNameList);
        exportCoreInfo.setFieldCoreInfoList(coreInfoArrayList);
        return exportCoreInfo;
    }

    private static String getGetterName(String propertyName) {
        StringBuilder sb = new StringBuilder(propertyName);
        sb.setCharAt(0, Character.toUpperCase(sb.charAt(0)));
        return "get" + sb;
    }

    /* ===================== 构建树结构 ===================== */
    public static CustomHeaderNode buildTree(List<List<String>> config) {

        CustomHeaderNode root = new CustomHeaderNode("ROOT");

        for (List<String> row : config) {
            CustomHeaderNode current = root;
            for (String col : row) {

                // 查找已有节点
                Optional<CustomHeaderNode> exist = current.getChildren().stream()
                        .filter(c -> c.getText().equals(col))
                        .findFirst();

                if (exist.isPresent()) {
                    current = exist.get();
                } else {
                    CustomHeaderNode newNode = new CustomHeaderNode(col);
                    current.getChildren().add(newNode);
                    current = newNode;
                }
            }
        }

        return root;
    }

    /* ===================== 计算 rowSpan, colSpan ===================== */
    public static void calcSpan(CustomHeaderNode node, int depth) {
        if (node.getChildren().isEmpty()) {
            node.setRowSpan(1);
            node.setColSpan(1);
            return;
        }

        node.setRowSpan(1);
        node.setColSpan(0);
        for (CustomHeaderNode child : node.getChildren()) {
            calcSpan(child, depth + 1);
            node.setColSpan(node.getColSpan() + child.getColSpan());
        }
    }

    public static int calcDepth(CustomHeaderNode node) {
        if (node.getChildren().isEmpty()) return 1;
        int max = 0;
        for (CustomHeaderNode c : node.getChildren()) {
            max = Math.max(max, calcDepth(c));
        }
        return max + 1;
    }

    /* ===================== 写入到 Excel ===================== */
    public static void writeHeader(Sheet sheet, CustomHeaderNode root, CellStyle headerStyle, int[] mergeParams) {
        calcSpan(root, 0);
        int startRow = -1;       // Excel第一行
        int startCol = 0;       // 从第一列开始
        writeNode(sheet, root, startRow, startCol, headerStyle);
        // 合并表头
        int totalDepth = calcDepth(root) - 1;
        mergeRow(sheet, mergeParams, totalDepth);
    }

    private static void mergeRow(Sheet sheet, int[] mergeParams, int totalDepth) {
        // 合并列
        for (int i = 0; i < mergeParams.length; i++) {
            int mergeRow = mergeParams[i];
            if (mergeRow < totalDepth) {
                CellRangeAddress region = new CellRangeAddress(
                        mergeRow - 1,
                        totalDepth - 1,
                        i,
                        i
                );
                mergedAndBorder(sheet, region);
            }
        }
    }

    private static void writeNode(Sheet sheet, CustomHeaderNode node, int row, int colStart, CellStyle headerStyle) {
        // 如果是 ROOT 节点，不写入单元格，但仍需递归子节点
        if (!"ROOT".equals(node.getText())) {
            Row sheetRow = sheet.getRow(row);
            if (sheetRow == null) sheetRow = sheet.createRow(row);

            Cell cell = sheetRow.createCell(colStart);
            cell.setCellValue(node.getText());
            cell.setCellStyle(headerStyle);

            // 如果需要合并单元格
            if (node.getRowSpan() > 1 || node.getColSpan() > 1) {
                CellRangeAddress region = new CellRangeAddress(
                        row,
                        row + node.getRowSpan() - 1,
                        colStart,
                        colStart + node.getColSpan() - 1
                );
                mergedAndBorder(sheet, region);
            }
        }

        // 递归写入子节点
        int currentCol = colStart;
        for (CustomHeaderNode child : node.getChildren()) {
            writeNode(sheet, child, row + 1, currentCol, headerStyle);
            currentCol += child.getColSpan(); // 累加列索引
        }
    }

    /**
     * 合并单元格并设置边框
     *
     * @param sheet
     * @param region
     */
    private static void mergedAndBorder(Sheet sheet, CellRangeAddress region) {
        sheet.addMergedRegion(region);
        // 修复边框消失
        RegionUtil.setBorderTop(BorderStyle.THIN, region, sheet);
        RegionUtil.setBorderBottom(BorderStyle.THIN, region, sheet);
        RegionUtil.setBorderLeft(BorderStyle.THIN, region, sheet);
        RegionUtil.setBorderRight(BorderStyle.THIN, region, sheet);
    }

    public static void collectLeafNodes(CustomHeaderNode node, List<CustomHeaderNode> leafList) {
        if (node.getChildren().isEmpty()) {
            leafList.add(node);
            return;
        }
        for (CustomHeaderNode child : node.getChildren()) {
            collectLeafNodes(child, leafList);
        }
    }

    /**
     * 根据最终表头（叶子节点）名称自动设置列宽
     */
    public static void autoSetColumnWidth(Sheet sheet, CustomHeaderNode root, List<Integer> defaultWidths) {
        List<CustomHeaderNode> leaves = new ArrayList<>();
        collectLeafNodes(root, leaves);

        for (int i = 0; i < leaves.size(); i++) {
            CustomHeaderNode leaf = leaves.get(i);
            String headName = leaf.getText();
            // 从配置中拿对应 width（如没有配置给0）
            int configWidth = (defaultWidths != null && i < defaultWidths.size()) ? defaultWidths.get(i) : 0;
            int width = Math.max(headName.getBytes().length, configWidth);
            sheet.setColumnWidth(i, width * ExportCenterCommonConfig.EXCEL_CHAR_LENGTH);
        }
    }

    /**
     * 在表头最后一行设置自动筛选
     *
     * @param sheet    Excel Sheet
     * @param root     表头树根节点
     * @param dataSize 数据长度(用于决定过滤区域结束行)
     */
    public static void setAutoFilter(Sheet sheet, CustomHeaderNode root, int dataSize) {

        // 叶子节点 = 最后一行的列数
        List<CustomHeaderNode> leaves = new ArrayList<>();
        collectLeafNodes(root, leaves);
        int maxColumn = leaves.size();  // 列数 = 叶子节点数

        // 表头真实深度（不算 ROOT）
        int depth = calcDepth(root) - 1;

        // AutoFilter 需从 "最后一行表头" 开始
        int headerLastRowIndex = depth - 1; // Excel从0开始计行

        // 自动过滤区域：从表头最后一行 到 数据结束行
        CellRangeAddress filterRange = new CellRangeAddress(
                headerLastRowIndex,
                headerLastRowIndex + dataSize,
                0,
                maxColumn - 1
        );

        sheet.setAutoFilter(filterRange);
    }

}
