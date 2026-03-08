package cc.wang1.trace.kafka;

import cc.wang1.trace.constant.TraceConstant;
import cc.wang1.trace.context.TraceContext;
import cc.wang1.trace.properties.TraceProperties;
import cc.wang1.trace.util.TraceIds;
import org.apache.kafka.clients.producer.ProducerInterceptor;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.clients.producer.RecordMetadata;
import org.apache.kafka.common.header.internals.RecordHeader;
import org.springframework.lang.Nullable;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.Set;

public class TraceProducerInterceptor implements ProducerInterceptor<String, Object> {

    @Nullable
    private TraceProperties traceProperties;

    @Override
    public void configure(Map<String, ?> configs) {
        this.traceProperties = (TraceProperties) configs.get(TraceConstant.TRACE_ID_PROPERTIES);
    }

    @Override
    public ProducerRecord<String, Object> onSend(ProducerRecord<String, Object> producerRecord) {
        if (traceProperties == null) {
            return producerRecord;
        }
        try {
            producerRecord.headers().add(
                    new RecordHeader(traceProperties.getTraceIdField(), TraceIds.getOrRandom().getBytes()));

            Set<String> fields = traceProperties.getCustomFields();
            for (String field : fields) {
                String value = TraceContext.get(field);
                if (StringUtils.hasText(value)) {
                    producerRecord.headers().add(new RecordHeader(field, value.getBytes()));
                }
            }
        } catch (Exception ignored) {
        }
        return producerRecord;
    }

    @Override
    public void onAcknowledgement(@Nullable RecordMetadata recordMetadata, @Nullable Exception e) {
    }

    @Override
    public void close() {
    }
}
