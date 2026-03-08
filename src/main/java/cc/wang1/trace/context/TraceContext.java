package cc.wang1.trace.context;

import org.slf4j.MDC;

import java.util.Set;

public class TraceContext {

    public static void set(String key, String value) {
        MDC.put(key, value);
    }

    public static void setIfAbsent(String key, String value) {
        if (MDC.get(key) == null) {
            MDC.put(key, value);
        }
    }

    public static String get(String key) {
        return MDC.get(key);
    }

    public static void clear(String key) {
        MDC.remove(key);
    }

    public static void clear(Set<String> keys) {
        for (String key : keys) {
            MDC.remove(key);
        }
    }
}
