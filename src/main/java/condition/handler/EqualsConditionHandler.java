package condition.handler;

public class EqualsConditionHandler implements ConditionHandler {
    @Override
    public boolean handle(Object cellValue, String conditionValue) {
        return cellValue.toString().equals(conditionValue);
    }
}
