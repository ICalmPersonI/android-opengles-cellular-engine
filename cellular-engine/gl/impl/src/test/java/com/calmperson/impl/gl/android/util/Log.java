package android.util;

import java.util.ArrayList;

public class Log {

    public enum Level {
        D, I, W, E
    }

    public static class Entry {
        public final Level level;
        public final String tag;
        public final String msg;
        public final Throwable e;

        Entry(Level level, String tag, String msg, Throwable e) {
            this.level = level;
            this.tag = tag;
            this.msg = msg;
            this.e = e;
        }

        Entry(Level level, String tag, String msg) {
            this.level = level;
            this.tag = tag;
            this.msg = msg;
            this.e = null;
        }
    }

    public static ArrayList<Entry> logs = new ArrayList<>();

    public static int d(String tag, String msg) {
        System.out.println("DEBUG: " + tag + ": " + msg);
        logs.add(new Entry(Level.D, tag, msg));
        return 0;
    }

    public static int d(String tag, String msg, Throwable e) {
        System.out.println("DEBUG: " + tag + ": " + msg + " " + e.getMessage());
        logs.add(new Entry(Level.D, tag, msg, e));
        return 0;
    }

    public static int i(String tag, String msg) {
        System.out.println("INFO: " + tag + ": " + msg);
        logs.add(new Entry(Level.I, tag, msg));
        return 0;
    }

    public static int i(String tag, String msg, Throwable e) {
        System.out.println("DEBUG: " + tag + ": " + msg + " " + e.getMessage());
        logs.add(new Entry(Level.I, tag, msg, e));
        return 0;
    }

    public static int w(String tag, String msg) {
        System.out.println("WARN: " + tag + ": " + msg);
        logs.add(new Entry(Level.W, tag, msg));
        return 0;
    }

    public static int w(String tag, String msg, Throwable e) {
        System.out.println("DEBUG: " + tag + ": " + msg + " " + e.getMessage());
        logs.add(new Entry(Level.W, tag, msg, e));
        return 0;
    }

    public static int e(String tag, String msg) {
        System.out.println("ERROR: " + tag + ": " + msg);
        logs.add(new Entry(Level.E, tag, msg));
        return 0;
    }

    public static int e(String tag, String msg, Throwable e) {
        System.out.println("DEBUG: " + tag + ": " + msg + " " + e.getMessage());
        logs.add(new Entry(Level.E, tag, msg, e));
        return 0;
    }

}
