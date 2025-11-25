package annotation;


import java.lang.annotation.*;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface ExportField {
    /**
     * 列字段描述
     */
    String headName();

    /**
     * 列字段导出顺序
     */
    int sort() default 0;

    /**
     * 列字段导出宽度
     */
    int columnWidth() default 17;

    /**
     * 时间格式化模板
     */
    String dateFormat() default "yyyy-MM-dd HH:mm:ss";

    /**
     * 数字格式化模板
     */
    String numFormat() default "0";

    /**
     * 数据字典的转换：默认为空
     * 格式：1=男,2=女
     * 当有该格式描述时，会进行数据字典转换
     */
    String dictDesc() default "";

    /**
     * 指定用于映射的枚举类（默认为 Void 表示不使用）
     */
    Class<?> enumClass() default Void.class;

    /**
     * 用于在枚举中匹配值的字段名或方法名（例如 "code" 对应 getCode()/code 字段）。若为空则尝试常见字段名。
     */
    String enumMatchField() default "";

    /**
     * 用于在枚举中取出用于显示的字段名或方法名（例如 "desc" 对应 getDesc()/desc 字段）。若为空则尝试常见字段名或 toString()/name()
     */
    String enumDisplayField() default "";

    /**
     * 添加后缀
     */
    String suffix() default "";

    /**
     * 根据条件设置单元格背景颜色
     * 格式: conditions = {
     *      @ConditionColor(value = "1", color = "#00FF00"),
     *      @ConditionColor(value = "2", color = "#FF0000", type = ConditionTypeEnum.GREATER),
     *      @ConditionColor(value = "警告", color = "#FFFF00")
     * }
     */
    ConditionColor[] conditions() default {};
}
