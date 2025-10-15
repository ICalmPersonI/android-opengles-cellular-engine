package com.calmperson.cellularengine.domain.rule;

import java.util.Enumeration;
import java.util.concurrent.ConcurrentHashMap;

public class RuleRegistry {

    private static final ConcurrentHashMap<String, RuleFunction> rules = new ConcurrentHashMap<>();

    static {
        register(
                "gameOfLife",
                (neighbors -> {
                    int count = 0;
                    byte currState = neighbors[1][1];

                    count += neighbors[0][0] == 1 ? 1 : 0;
                    count += neighbors[0][1] == 1 ? 1 : 0;
                    count += neighbors[0][2] == 1 ? 1 : 0;

                    count += neighbors[1][0] == 1 ? 1 : 0;
                    count += neighbors[1][2] == 1 ? 1 : 0;

                    count += neighbors[2][0] == 1 ? 1 : 0;
                    count += neighbors[2][1] == 1 ? 1 : 0;
                    count += neighbors[2][2] == 1 ? 1 : 0;

                    if (currState == 0 && count == 3) return (byte) 1;
                    if (currState == 1 && (count < 2 || count > 3)) return (byte) 0;

                    return currState;
                })
        );
    }

    public static void register(String name, RuleFunction function) {
        rules.put(name, function);
    }

    public static RuleFunction get(String name) {
        return rules.get(name);
    }

    public static Enumeration<String> getNames() {
        return rules.keys();
    }
}
