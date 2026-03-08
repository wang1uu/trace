package cc.wang1.trace.websocket;

import cc.wang1.trace.context.TraceContext;
import cc.wang1.trace.properties.TraceProperties;
import cc.wang1.trace.util.TraceIds;
import org.springframework.context.event.EventListener;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.util.StringUtils;
import org.springframework.web.socket.messaging.AbstractSubProtocolEvent;

import java.util.Set;

public class TraceStompEventListener {

    private final TraceProperties traceProperties;

    public TraceStompEventListener(TraceProperties traceProperties) {
        this.traceProperties = traceProperties;
    }

    @Order(Ordered.HIGHEST_PRECEDENCE)
    @EventListener
    public void setTrace(AbstractSubProtocolEvent event) {
        try {
            StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());
            String traceIdField = traceProperties.getTraceIdField();
            String traceId = accessor.getFirstNativeHeader(traceIdField);
            TraceIds.setOrRandom(traceId);

            Set<String> fields = traceProperties.getCustomFields();
            for (String field : fields) {
                String value = accessor.getFirstNativeHeader(field);
                if (StringUtils.hasText(value)) {
                    TraceContext.set(field, value);
                }
            }
        } catch (Exception ignored) {
        }
    }

    @Order(Ordered.LOWEST_PRECEDENCE)
    @EventListener
    public void clearTrace(AbstractSubProtocolEvent event) {
        try {
            TraceIds.clear();
            TraceContext.clear(traceProperties.getCustomFields());
        } catch (Exception ignored) {
        }
    }
}
