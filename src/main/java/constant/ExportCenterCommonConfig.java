package constant;

import java.io.Serializable;

public class ExportCenterCommonConfig implements Serializable{

    // 默认工作簿最大内存大小
    public static final int workbookMaxMemorySize = 1000;

    // Excel文件后缀
    public static final String EXCEL_XLSX_SUFFIX = ".xlsx";

    // Excel文件一个字符长度默认256
    public static final int EXCEL_CHAR_LENGTH = 256;

    // 文件名时间格式
    public static final String FILE_NAME_DATE_FORMAT = "yyyy-MM-dd'T'HHmmss.SSS";
}
