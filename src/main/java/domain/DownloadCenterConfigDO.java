package domain;

import lombok.*;

@Data
public class DownloadCenterConfigDO {

    /**
     * 编号
     */
    private Long id;
    /**
     * 是否开启枚举转换
     */
    private Boolean enableEnumConversion;
    /**
     * 是否开启交替颜色
     */
    private Boolean enableAlternateColor;
    /**
     * 交替颜色设置
     */
    private String alternateColorSetting;
    /**
     * 分页查询数量
     */
    private Integer pageSize;
    /**
     * 文件分割数量
     */
    private Integer fileSplitCount;
    /**
     * 表头默认行高
     */
    private Float headerDefaultHeight;
    /**
     * 默认表头字号
     */
    private Short headerDefaultFontSize;
    /**
     * 默认表头背景色
     */
    private String headerDefaultBackColor;
    /**
     * 数据默认行高
     */
    private Float dataDefaultHeight;
}