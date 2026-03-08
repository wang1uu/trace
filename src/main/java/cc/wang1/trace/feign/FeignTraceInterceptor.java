package cc.wang1.trace.feign;

import cc.wang1.trace.context.TraceContext;
import cc.wang1.trace.properties.TraceProperties;
import cc.wang1.trace.util.TraceIds;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.util.StringUtils;

import java.util.Set;

public class FeignTraceInterceptor implements RequestInterceptor {

    private final TraceProperties traceProperties;

    public FeignTraceInterceptor(TraceProperties traceProperties) {
        this.traceProperties = traceProperties;
    }

    @Override
    public void apply(RequestTemplate requestTemplate) {
        try {
            String traceId = TraceIds.getOrRandom();
            String traceIdField = traceProperties.getTraceIdField();
            Set<String> customFields = traceProperties.getCustomFields();

            requestTemplate.header(traceIdField, traceId);

            for (String field : customFields) {
                String value = TraceContext.get(field);
                if (StringUtils.hasText(value)) {
                    requestTemplate.header(field, value);
                }
            }
        } catch (Exception ignored) {
        }
    }
}
