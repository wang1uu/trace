package cc.wang1.trace.util;

import cc.wang1.trace.context.TraceContext;
import org.springframework.util.StringUtils;

import java.util.Optional;
import java.util.UUID;

public class TraceIds {

    private static String TRACE_ID;

    public TraceIds(String traceIdField) {
        TraceIds.TRACE_ID = traceIdField;
    }

    public void setTraceId(String traceIdField) {
        TraceIds.TRACE_ID = traceIdField;
    }

    public static String random() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    public static void set(String traceId) {
        TraceContext.set(TRACE_ID, traceId);
    }

    public static void setOrRandom(String traceId) {
        TraceContext.set(TRACE_ID, Optional.ofNullable(traceId)
                .filter(StringUtils::hasText)
                .orElse(TraceIds.random()));
    }

    public static void setIfAbsent(String traceId) {
        TraceContext.setIfAbsent(TRACE_ID, traceId);
    }

    public static String get() {
        return TraceContext.get(TRACE_ID);
    }

    public static String getOrRandom() {
        return Optional.ofNullable(TraceContext.get(TRACE_ID)).orElse(random());
    }

    public static void clear() {
        TraceContext.clear(TRACE_ID);
    }
}
