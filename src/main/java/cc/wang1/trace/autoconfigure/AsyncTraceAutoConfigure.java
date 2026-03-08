package cc.wang1.trace.autoconfigure;

import cc.wang1.trace.decorator.MdcTaskDecorator;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.task.TaskDecorator;
import org.springframework.lang.NonNull;

@AutoConfiguration
public class AsyncTraceAutoConfigure {

    @Bean
    @ConditionalOnMissingBean(TaskDecorator.class)
    public MdcTaskDecorator mdcTaskDecorator() {
        return new MdcTaskDecorator();
    }

    @Bean
    public static BeanPostProcessor taskDecoratorMdcPostProcessor() {
        return new BeanPostProcessor() {
            @Override
            public Object postProcessAfterInitialization(@NonNull Object bean, @NonNull String beanName) throws BeansException {
                if (bean instanceof TaskDecorator original && !(bean instanceof MdcTaskDecorator)) {
                    MdcTaskDecorator mdcDecorator = new MdcTaskDecorator();
                    return (TaskDecorator) runnable -> mdcDecorator.decorate(original.decorate(runnable));
                }
                return bean;
            }
        };
    }
}
