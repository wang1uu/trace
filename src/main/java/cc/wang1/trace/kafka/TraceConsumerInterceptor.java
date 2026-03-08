package cc.wang1.trace.kafka;

import cc.wang1.trace.context.TraceContext;
import cc.wang1.trace.properties.TraceProperties;
import cc.wang1.trace.util.TraceIds;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.springframework.lang.NonNull;
import org.springframework.kafka.listener.RecordInterceptor;

import java.nio.charset.StandardCharsets;
import java.util.Set;

public class TraceConsumerInterceptor<K, V> implements RecordInterceptor<K, V> {

    private final TraceProperties traceProperties;

    public TraceConsumerInterceptor(TraceProperties traceProperties) {
        this.traceProperties = traceProperties;
    }

    @Override
    public ConsumerRecord<K, V> intercept(@NonNull ConsumerRecord<K, V> record, @NonNull Consumer<K, V> consumer) {
        try {
            Header traceHeader = record.headers().lastHeader(traceProperties.getTraceIdField());
            if (traceHeader != null) {
                TraceIds.set(new String(traceHeader.value(), StandardCharsets.UTF_8));
            } else {
                TraceIds.set(TraceIds.random());
            }

            Set<String> fields = traceProperties.getCustomFields();
            for (String field : fields) {
                Header header = record.headers().lastHeader(field);
                if (header != null) {
                    TraceContext.set(field, new String(header.value(), StandardCharsets.UTF_8));
                }
            }
        } catch (Exception ignored) {
        }
        return record;
    }

    @Override
    public void afterRecord(@NonNull ConsumerRecord<K, V> record, @NonNull Consumer<K, V> consumer) {
        try {
            TraceIds.clear();
            TraceContext.clear(traceProperties.getCustomFields());
        } catch (Exception ignored) {
        }
    }
}
