package condition.factory;

import condition.handler.*;
import enums.ConditionTypeEnum;

import java.util.EnumMap;
import java.util.Map;

public class ConditionHandlerFactory {
    private static final Map<ConditionTypeEnum, ConditionHandler> HANDLERS = new EnumMap<>(ConditionTypeEnum.class);

    static {
        HANDLERS.put(ConditionTypeEnum.EQUALS, new EqualsConditionHandler());
        HANDLERS.put(ConditionTypeEnum.CONTAINS, new ContainsConditionHandler());
        HANDLERS.put(ConditionTypeEnum.GREATER, new GreaterConditionHandler());
        HANDLERS.put(ConditionTypeEnum.LESS, new LessConditionHandler());
    }

    public static ConditionHandler getHandler(ConditionTypeEnum type) {
        return HANDLERS.get(type);
    }

}
