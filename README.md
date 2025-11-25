# custom-export-utils
基于POI实现的Excel导出工具，可以导出百万数据，按照配置分割文件，或者sheet。通过注解配置数据处理规则，实现通过注解对单元格进行标色。

`注解 @ExportField 介绍：指定字段导出表头名称、列字段导出顺序、列字段导出宽度、日期格式化、数字格式化、数据字典转换、枚举类转换、添加后缀、设置单元格颜色`

|注解参数| 说明                                                | 类型               |是否必填|
|--|---------------------------------------------------|------------------|--|
|headName| 字段导出表头名称                                          | String           |是|
|sort| 列字段导出顺序                                           | int              |否|
|columnWidth| 列字段导出宽度                                           | int              |否|
|dateFormat| 指定日期格式化格式，默认：yyyy-MM-dd HH:mm:ss                  | String                                                   | 否                |
|numFormat| 指定数字类型格式化格式：默认：0（保留整数） 0.0：保留小数点后一位 0.00：保留小数点后两位 | String           |否|
|dictDesc| 数据转换描述:格式：1=男,2=女（字段数据=转换后的文本）                    | String           |否|
|enumClass| 需要转换的枚举类                                          | Class<?>         |否|
|enumMatchField| 该字段的值在枚举中对应的字段名                                   | String           |否|
|enumDisplayField| 该字段需要翻译的文本在枚举中对应的字段名                              | String           |否|
|suffix| 为数据添加后缀，如：元、￥等                                    | String           |否|
|conditions| 为符合数据条件的单元格设置指定的颜色                                | ConditionColor[] |否|

`注解 @ConditionColor 介绍：指定条件设置单元格颜色`

|注解参数|说明|类型|是否必填|
|--|--|--|--|
|value|字段条件值|String|是|
|color|列字段导出顺序|String|是|
|type|列字段导出宽度|ConditionTypeEnum|是|
