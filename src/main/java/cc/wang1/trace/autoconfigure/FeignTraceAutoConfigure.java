package cc.wang1.trace.autoconfigure;

import cc.wang1.trace.feign.FeignTraceInterceptor;
import cc.wang1.trace.properties.TraceProperties;
import feign.RequestInterceptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnClass(RequestInterceptor.class)
public class FeignTraceAutoConfigure {

    @Bean
    @ConditionalOnMissingBean
    public FeignTraceInterceptor feignTraceInterceptor(TraceProperties traceProperties) {
        return new FeignTraceInterceptor(traceProperties);
    }
}
