package condition.handler;

import condition.support.ConditionSupport;

public class LessConditionHandler implements ConditionHandler{
    @Override
    public boolean handle(Object cellValue, String conditionValue) {
        return ConditionSupport.compareNumbers(cellValue, conditionValue) < 0;
    }
}
