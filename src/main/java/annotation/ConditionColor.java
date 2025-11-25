package annotation;

import enums.ConditionTypeEnum;

import java.lang.annotation.*;

@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface ConditionColor {
    /**
     * 条件值
     */
    String value();

    /**
     * 对应的颜色（十六进制或颜色名称）
     */
    String color();

    /**
     * 条件类型
     */
    ConditionTypeEnum type() default ConditionTypeEnum.EQUALS;

}
