package condition.handler;

public class ContainsConditionHandler implements ConditionHandler {
    @Override
    public boolean handle(Object cellValue, String conditionValue) {
        return cellValue.toString().contains(conditionValue);
    }
}
