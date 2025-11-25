package Utils;

import annotation.ExportField;
import domain.DownloadCenterConfigDO;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class DataHandleUtils {

    /**
     * 根据反射获取到的值和注解规则，返回格式化后的 Excel 数据
     *
     * @param value      数据
     * @param excelField 注解
     * @return 格式化后的值（可直接用于 Excel）
     */
    public static Object getFormattedValue(Object value, ExportField excelField,
                                           DownloadCenterConfigDO config) {
        try {
            if (value == null) {
                return "";
            }

            if (excelField == null) {
                return value;
            }

            // 1. 如果注解指定了枚举类 -> 先做枚举映射（优先）
            if (config.getEnableEnumConversion()) {
                if (excelField.enumClass() != Void.class) {
                    Class<?> enumClass = excelField.enumClass();
                    String matchField = excelField.enumMatchField();
                    String displayField = excelField.enumDisplayField();
                    Object mapped = mapValueToEnumDisplay(value, enumClass, matchField, displayField);
                    // 若找不到映射，继续后续处理（不会抛异常）
                    value = Objects.requireNonNullElse(mapped, "");
                }
            }

            // 2. 处理替换规则 例如 dictDesc="1=男,2=女"
            if (!excelField.dictDesc().isEmpty()) {
                Map<String, String> replaceMap = parseReplaceMap(excelField.dictDesc());
                String key = value.toString();
                if (replaceMap.containsKey(key)) {
                    value = replaceMap.get(key);
                }
            }

            // 3. 日期处理格式化
            if (!excelField.dateFormat().isEmpty()) {
                String format = excelField.dateFormat();
                if (value instanceof Date) {
                    value = new SimpleDateFormat(format).format((Date) value);
                } else if (value instanceof LocalDateTime) {
                    value = ((LocalDateTime) value).format(DateTimeFormatter.ofPattern(format));
                } else if (value instanceof LocalDate) {
                    value = ((LocalDate) value).format(DateTimeFormatter.ofPattern(format));
                }
            }

            // 4. 数字处理格式化
            if (!excelField.numFormat().isEmpty()) {
                String format = excelField.numFormat();
                if (value instanceof Number) {
                    value = new DecimalFormat(format).format(value);
                }
            }

            // 5. 添加后缀
            if (!excelField.suffix().isEmpty()) {
                value = value.toString() + excelField.suffix();
            }

            return value.toString();

        } catch (Exception e) {
//            log.error("[数据处理工具类] 数据转换异常：{}", e.getMessage(), e);
            return "";
        }
    }

    /**
     * 把原始值（通常是 Integer/String 等）映射到 enumClass 中的某个常量，然后从该常量取出显示值。
     *
     * @param rawValue     原始值（例如 Integer 1）
     * @param enumClass    目标枚举类
     * @param matchField   在枚举中用于匹配原始值的字段或方法名（如 "code" => getCode() 或 code 字段）
     * @param displayField 在枚举中用于显示的字段或方法名（如 "desc" => getDesc() 或 desc 字段）
     * @return 映射后的显示文本（若找不到映射或发生异常，返回 null）
     */
    private static Object mapValueToEnumDisplay(Object rawValue, Class<?> enumClass, String matchField, String displayField) {
        try {
            if (!enumClass.isEnum()) return null;
            Object[] constants = enumClass.getEnumConstants();
            if (constants == null) return null;

            String rawStr = rawValue.toString();

            // 尝试候选匹配字段名集合（若用户没指定 matchField 则尝试常见名字）
            List<String> matchCandidates = new ArrayList<>();
            if (matchField != null && !matchField.trim().isEmpty()) {
                matchCandidates.add(matchField.trim());
            } else {
                matchCandidates.addAll(Arrays.asList("code", "value", "val", "id", "key"));
            }

            // 先按 matchCandidates 去寻找枚举常量
            for (Object constant : constants) {
                // 尝试每个候选 match 字段/方法
                for (String candidate : matchCandidates) {
                    Object candidateVal = getFieldOrMethodValue(constant, candidate);
                    if (candidateVal != null && rawStr.equals(candidateVal.toString())) {
                        return extractDisplayFromEnumConstant(constant, displayField);
                    }
                }

                // 若没有 matchField，尝试按 name() 或 ordinal() 匹配
                if (rawStr.equals(((Enum<?>) constant).name())) {
                    return extractDisplayFromEnumConstant(constant, displayField);
                }
                try {
                    int ordinal = ((Enum<?>) constant).ordinal();
                    if (String.valueOf(ordinal).equals(rawStr)) {
                        return extractDisplayFromEnumConstant(constant, displayField);
                    }
                } catch (Exception ignored) {
                }
            }

            // 最后尝试按数字相等（用于 rawValue 为 Number 且枚举有 getCode() 返回数字的情况）
            if (rawValue instanceof Number) {
                long rawLong = ((Number) rawValue).longValue();
                for (Object constant : constants) {
                    Object candidateVal = null;
                    // 尝试 getCode(), getValue(), value field
                    candidateVal = tryInvokeNoArgMethod(constant, "getCode");
                    if (candidateVal == null) candidateVal = tryInvokeNoArgMethod(constant, "getValue");
                    if (candidateVal == null) candidateVal = getFieldValueIfExists(constant, "code");
                    if (candidateVal instanceof Number) {
                        if (((Number) candidateVal).longValue() == rawLong) {
                            return extractDisplayFromEnumConstant(constant, displayField);
                        }
                    } else if (candidateVal != null) {
                        // 尝试字符串比较
                        if (candidateVal.toString().equals(String.valueOf(rawLong))) {
                            return extractDisplayFromEnumConstant(constant, displayField);
                        }
                    }
                }
            }

            // 没找到映射
            return null;

        } catch (Exception e) {
//            log.error("[数据处理工具类] 枚举转换异常：{}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 从枚举常量中提取显示值（先用 displayField 指定的字段或方法，若未指定或失败，尝试 desc/label/text/name/toString）
     */
    private static Object extractDisplayFromEnumConstant(Object enumConstant, String displayField) {
        // 1) 指定的 displayField（如果存在）
        if (displayField != null && !displayField.trim().isEmpty()) {
            Object v = getFieldOrMethodValue(enumConstant, displayField.trim());
            if (v != null) return v;
        }
        // 2) 常见字段
        List<String> displayCandidates = Arrays.asList("desc", "label", "text", "name", "value");
        for (String cand : displayCandidates) {
            Object v = getFieldOrMethodValue(enumConstant, cand);
            if (v != null) return v;
        }
        // 3) 尝试 toString()
        try {
            return enumConstant.toString();
        } catch (Exception ignored) {
        }
        // 4) 回退为 enum name()
        try {
            return ((Enum<?>) enumConstant).name();
        } catch (Exception ignored) {
        }
        return null;
    }

    private static Object getFieldOrMethodValue(Object instance, String name) {
        if (instance == null || name == null || name.isEmpty()) return null;
        String cap = Character.toUpperCase(name.charAt(0)) + name.substring(1);
        String[] methodNames = new String[]{"get" + cap, "is" + cap, name};
        for (String mName : methodNames) {
            Object v = tryInvokeNoArgMethod(instance, mName);
            if (v != null) return v;
        }
        Object v = getFieldValueIfExists(instance, name);
        if (v != null) return v;
        return null;
    }

    private static Object tryInvokeNoArgMethod(Object instance, String methodName) {
        try {
            Method m = instance.getClass().getMethod(methodName);
            m.setAccessible(true);
            return m.invoke(instance);
        } catch (Exception e) {
            return null;
        }
    }

    private static Object getFieldValueIfExists(Object instance, String fieldName) {
        try {
            Field f = instance.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(instance);
        } catch (Exception e) {
            return null;
        }
    }

    // 解析 dictDesc 规则 "1=男,2=女"
    private static Map<String, String> parseReplaceMap(String dictDesc) {
        Map<String, String> map = new HashMap<>();
        if (dictDesc == null || dictDesc.isEmpty()) return map;
        String[] pairs = dictDesc.split(",");
        for (String pair : pairs) {
            String[] kv = pair.split("=");
            if (kv.length == 2) {
                map.put(kv[0], kv[1]);
            }
        }
        return map;
    }
}
