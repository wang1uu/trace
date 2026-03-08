package cc.wang1.trace.okhttp;

import cc.wang1.trace.context.TraceContext;
import cc.wang1.trace.properties.TraceProperties;
import cc.wang1.trace.util.TraceIds;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.util.Set;

public class TraceOkHttpInterceptor implements Interceptor {

    private final TraceProperties traceProperties;

    public TraceOkHttpInterceptor(TraceProperties traceProperties) {
        this.traceProperties = traceProperties;
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request.Builder builder = chain.request().newBuilder();
        try {
            String traceId = TraceIds.getOrRandom();
            String traceIdField = traceProperties.getTraceIdField();
            Set<String> customFields = traceProperties.getCustomFields();

            builder.header(traceIdField, traceId);

            for (String field : customFields) {
                String value = TraceContext.get(field);
                if (StringUtils.hasText(value)) {
                    builder.header(field, value);
                }
            }
        } catch (Exception ignored) {
        }
        return chain.proceed(builder.build());
    }
}
