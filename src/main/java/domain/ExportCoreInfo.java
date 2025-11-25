package domain;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class ExportCoreInfo implements Serializable {

    /*导出的类类型*/
    private Class clazz;

    /*导出字段 */
    private List<String> fieldList;

    /*导出字段列头描述 */
    private List<String> headNameList;

    /*导出列字段核心信息描述*/
    private List<ExportFieldCoreInfo> fieldCoreInfoList;
}
