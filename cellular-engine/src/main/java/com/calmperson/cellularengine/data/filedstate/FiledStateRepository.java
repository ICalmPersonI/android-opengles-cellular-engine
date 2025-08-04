package com.calmperson.cellularengine.data.filedstate;

import static com.calmperson.cellularengine.Constants.CELL_STATE_NUMBER;

import java.util.concurrent.ConcurrentHashMap;

public class FiledStateRepository {

    private static final ConcurrentHashMap<Short, Integer> NUMBER = new ConcurrentHashMap<>(CELL_STATE_NUMBER);

    public static int get(short key) {
        return NUMBER.getOrDefault(key, 0);
    }

    public static void increase(short key) {
        NUMBER.put(key, NUMBER.getOrDefault(key, 0));
    }

    public static void clear() {
        NUMBER.clear();
    }

}
