package domain;

import annotation.ExportField;
import lombok.Data;

import java.io.Serializable;
import java.lang.reflect.Method;

@Data
public class ExportFieldCoreInfo implements Serializable {

    /*导出列bean中字段*/
    private String fieldName;

    /*导出列表头名称*/
    private String headName;

    /*导出列排序*/
    private int sort;

    /*导出列排序*/
    private int columnWidth;

    /*导出列bean中字段的getter方法*/
    private Method fieldGetterMethod;

    /*导出列bean中字段的导出注解*/
    private ExportField exportField;

}
