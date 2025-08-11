package com.calmperson.cellularengine.data.window;

import static com.calmperson.cellularengine.adapter.CoordinateAdapter.pack;

import com.calmperson.cellularengine.window.Window;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import kotlinx.coroutines.CoroutineScope;

public class WindowRepository {

    public final static Long2ObjectOpenHashMap<Window> windows = new Long2ObjectOpenHashMap<>();
    public final static Long2ObjectOpenHashMap<Window> lup = new Long2ObjectOpenHashMap<>();

    public static void create(int x, int y, int width, int height, CoroutineScope scope) {
        Window window = new Window(x, y, width, height, scope);
        long key = pack(x, y);
        windows.put(key, window);
        for (int dx = 0; dx < window.getGridWidth(); dx++) {
            for (int dy = 0; dy < window.getGridHeight(); dy++) {
                lup.put(pack(x + dx, y - dy), window);
            }
        }
    }

}
