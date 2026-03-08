package cc.wang1.trace.websocket;

import cc.wang1.trace.context.TraceContext;
import cc.wang1.trace.properties.TraceProperties;
import cc.wang1.trace.util.TraceIds;
import org.springframework.lang.NonNull;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ExecutorChannelInterceptor;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.util.StringUtils;

import java.util.Set;

public class TraceChannelInterceptor implements ExecutorChannelInterceptor {

    private final TraceProperties traceProperties;

    public TraceChannelInterceptor(TraceProperties traceProperties) {
        this.traceProperties = traceProperties;
    }

    @Override
    public Message<?> preSend(@NonNull Message<?> message, @NonNull MessageChannel channel) {
        try {
            StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);
            if (accessor.getCommand() == null) {
                return message;
            }

            String traceIdField = traceProperties.getTraceIdField();
            String traceId = accessor.getFirstNativeHeader(traceIdField);
            if (StringUtils.hasText(traceId)) {
                return message;
            }

            accessor.setNativeHeader(traceIdField, TraceIds.random());
            return MessageBuilder.createMessage(message.getPayload(), accessor.getMessageHeaders());
        } catch (Exception ignored) {
        }
        return message;
    }

    @Override
    public Message<?> beforeHandle(@NonNull Message<?> message, @NonNull MessageChannel channel,
                                   @NonNull MessageHandler handler) {
        try {
            StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);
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
        return message;
    }

    @Override
    public void afterMessageHandled(@NonNull Message<?> message, @NonNull MessageChannel channel,
                                    @NonNull MessageHandler handler, Exception ex) {
        try {
            TraceIds.clear();
            TraceContext.clear(traceProperties.getCustomFields());
        } catch (Exception ignored) {
        }
    }
}
