package cc.wang1.trace.autoconfigure;

import cc.wang1.trace.okhttp.TraceOkHttpInterceptor;
import cc.wang1.trace.properties.TraceProperties;
import okhttp3.Interceptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnClass(Interceptor.class)
public class OkHttpTraceAutoConfigure {

    @Bean
    @ConditionalOnMissingBean
    public TraceOkHttpInterceptor traceOkHttpInterceptor(TraceProperties traceProperties) {
        return new TraceOkHttpInterceptor(traceProperties);
    }
}
