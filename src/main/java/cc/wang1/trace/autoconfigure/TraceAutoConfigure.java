package cc.wang1.trace.autoconfigure;

import cc.wang1.trace.properties.TraceProperties;
import cc.wang1.trace.scheduled.TraceScheduledAdvisor;
import cc.wang1.trace.scheduled.TraceScheduledProcessor;
import cc.wang1.trace.util.TraceIds;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@EnableConfigurationProperties(TraceProperties.class)
public class TraceAutoConfigure {

    @Bean
    @ConditionalOnMissingBean
    public TraceIds traceIds(TraceProperties traceProperties) {
        return new TraceIds(traceProperties.getTraceIdField());
    }

    @Bean
    @ConditionalOnMissingBean
    public TraceScheduledProcessor traceScheduledProcessor() {
        return new TraceScheduledProcessor();
    }

    @Bean
    @ConditionalOnMissingBean
    public TraceScheduledAdvisor traceScheduledAdvisor(TraceScheduledProcessor processor) {
        return new TraceScheduledAdvisor(processor);
    }
}
