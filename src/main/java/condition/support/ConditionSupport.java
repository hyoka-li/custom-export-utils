package condition.support;

import java.math.BigDecimal;

public class ConditionSupport {
    public static int compareNumbers(Object cellValue, String conditionValue) {
        if (cellValue instanceof Number num) {
            BigDecimal cellNum = convertToBigDecimal(num);
            BigDecimal conditionNum = new BigDecimal(conditionValue);
            return cellNum.compareTo(conditionNum);
        }
        return cellValue.toString().compareTo(conditionValue);
    }

    public static BigDecimal convertToBigDecimal(Number number) {
        return number instanceof BigDecimal ? (BigDecimal) number :
                BigDecimal.valueOf(number.doubleValue());
    }
}
