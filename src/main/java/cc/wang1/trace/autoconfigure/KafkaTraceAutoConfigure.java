package cc.wang1.trace.autoconfigure;

import cc.wang1.trace.constant.TraceConstant;
import cc.wang1.trace.kafka.TraceConsumerInterceptor;
import cc.wang1.trace.kafka.TraceProducerInterceptor;
import cc.wang1.trace.properties.TraceProperties;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerInterceptor;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.lang.NonNull;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@AutoConfiguration
@ConditionalOnClass(ProducerInterceptor.class)
public class KafkaTraceAutoConfigure {

    @Bean
    public BeanPostProcessor kafkaProducerFactoryTracePostProcessor(TraceProperties traceProperties) {
        return new BeanPostProcessor() {
            @Override
            public Object postProcessAfterInitialization(@NonNull Object bean, @NonNull String beanName) throws BeansException {
                if (bean instanceof DefaultKafkaProducerFactory) {
                    DefaultKafkaProducerFactory<?, ?> factory = (DefaultKafkaProducerFactory<?, ?>) bean;
                    Map<String, Object> configs = new HashMap<>(factory.getConfigurationProperties());

                    String interceptorClass = TraceProducerInterceptor.class.getName();
                    String existing = Optional.ofNullable(configs.get(ProducerConfig.INTERCEPTOR_CLASSES_CONFIG))
                            .map(Object::toString)
                            .orElse("");
                    configs.put(ProducerConfig.INTERCEPTOR_CLASSES_CONFIG,
                            existing.isEmpty() ? interceptorClass : existing + "," + interceptorClass);
                    configs.put(TraceConstant.TRACE_ID_PROPERTIES, traceProperties);

                    factory.updateConfigs(configs);
                }
                return bean;
            }
        };
    }

    @Bean
    @ConditionalOnMissingBean
    public TraceConsumerInterceptor<Object, Object> traceConsumerInterceptor(TraceProperties traceProperties) {
        return new TraceConsumerInterceptor<>(traceProperties);
    }
}
