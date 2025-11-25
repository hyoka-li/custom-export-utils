package Utils;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 随机对象生成器
 */
public class RandomObjectGenerator {

    private static final ThreadLocalRandom random = ThreadLocalRandom.current();
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final String[] FIRST_NAMES = {"张三", "李四", "王五", "赵六", "钱七", "孙八", "周九", "吴十"};
    private static final String[] LAST_NAMES = {"明", "红", "强", "霞", "伟", "芳", "磊", "静"};

    public static <T> List<T> generateList(int count, Class<T> clazz) throws Exception {
        List<T> list = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            T obj = generateObject(clazz, i);
            list.add(obj);
        }
        return list;
    }

    private static <T> T generateObject(Class<T> clazz, int index) throws Exception {
        T obj = clazz.getDeclaredConstructor().newInstance();
        Field[] fields = clazz.getDeclaredFields();

        for (Field field : fields) {
            field.setAccessible(true);
            Object value = generateRandomValue(field.getType(), field.getName(), index);
            field.set(obj, value);
        }

        return obj;
    }

    private static Object generateRandomValue(Class<?> type, String fieldName, int index) {
        // 根据字段名进行智能匹配
        if (fieldName.toLowerCase().contains("name")) {
            return generateRandomName(index);
        } else if (fieldName.toLowerCase().contains("age")) {
            return random.nextInt(18, 65);
        } else if (fieldName.toLowerCase().contains("birthday") || fieldName.toLowerCase().contains("date")) {
            return generateRandomDate();
        } else if (fieldName.toLowerCase().contains("height")) {
            return random.nextDouble(150.0, 200.0);
        } else if (fieldName.toLowerCase().contains("weight")) {
            return random.nextDouble(45.0, 100.0);
        } else if (fieldName.toLowerCase().contains("sex") || fieldName.toLowerCase().contains("gender")) {
            return random.nextInt(1, 3);
        } else if (fieldName.toLowerCase().contains("email")) {
            return generateRandomEmail(index);
        } else if (fieldName.toLowerCase().contains("phone")) {
            return generateRandomPhone();
        } else if (fieldName.toLowerCase().contains("id")) {
            return index + 1;
        } else if (fieldName.toLowerCase().contains("enum")) {
            return random.nextInt(1, 5);
        }

        // 根据类型进行匹配
        if (type == String.class) {
            return generateRandomString(10);
        } else if (type == int.class || type == Integer.class) {
            return random.nextInt(1000);
        } else if (type == long.class || type == Long.class) {
            return random.nextLong(10000);
        } else if (type == double.class || type == Double.class) {
            return random.nextDouble(1000.0);
        } else if (type == float.class || type == Float.class) {
            return random.nextFloat() * 1000;
        } else if (type == boolean.class || type == Boolean.class) {
            return random.nextBoolean();
        } else if (type == Date.class) {
            return generateRandomDate();
        } else if (type == LocalDate.class) {
            return generateRandomLocalDate();
        } else if (type == LocalDateTime.class) {
            return generateRandomLocalDateTime();
        } else if (type == BigDecimal.class) {
            return BigDecimal.valueOf(random.nextDouble(10000.0));
        } else if (type.isEnum()) {
            return generateRandomEnum(type);
        } else if (type == List.class) {
            return new ArrayList<>();
        } else if (type == Map.class) {
            return new HashMap<>();
        }

        // 默认值
        return null;
    }

    private static String generateRandomName(int index) {
        String firstName = FIRST_NAMES[random.nextInt(FIRST_NAMES.length)];
        String lastName = LAST_NAMES[random.nextInt(LAST_NAMES.length)];
        return firstName + lastName;
    }

    private static String generateRandomEmail(int index) {
        return "user" + index + "@example.com";
    }

    private static String generateRandomPhone() {
        return "1" + String.format("%010d", random.nextLong(10000000000L));
    }

    private static String generateRandomString(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        return sb.toString();
    }

    private static Date generateRandomDate() {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.YEAR, -random.nextInt(50));
        cal.add(Calendar.DAY_OF_YEAR, -random.nextInt(365));
        return cal.getTime();
    }

    private static LocalDate generateRandomLocalDate() {
        return LocalDate.now()
                .minusYears(random.nextInt(50))
                .minusDays(random.nextInt(365));
    }

    private static LocalDateTime generateRandomLocalDateTime() {
        return LocalDateTime.now()
                .minusYears(random.nextInt(50))
                .minusDays(random.nextInt(365))
                .minusHours(random.nextInt(24));
    }

    @SuppressWarnings("unchecked")
    private static <E extends Enum<E>> E generateRandomEnum(Class<?> enumClass) {
        E[] enumConstants = (E[]) enumClass.getEnumConstants();
        return enumConstants[random.nextInt(enumConstants.length)];
    }
}