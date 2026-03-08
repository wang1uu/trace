package cc.wang1.trace.scheduled;

import cc.wang1.trace.annotation.TraceId;
import org.aopalliance.aop.Advice;
import org.springframework.aop.Pointcut;
import org.springframework.aop.support.AbstractPointcutAdvisor;
import org.springframework.aop.support.StaticMethodMatcherPointcut;
import org.springframework.scheduling.annotation.Scheduled;

import java.lang.reflect.Method;

public class TraceScheduledAdvisor extends AbstractPointcutAdvisor {

    private final TraceScheduledProcessor processor;

    public TraceScheduledAdvisor(TraceScheduledProcessor processor) {
        this.processor = processor;
    }

    private final StaticMethodMatcherPointcut pointcut = new StaticMethodMatcherPointcut() {
        @Override
        public boolean matches(Method method, Class<?> targetClass) {
            return method.isAnnotationPresent(Scheduled.class)
                    || method.isAnnotationPresent(TraceId.class);
        }
    };

    @Override
    public Pointcut getPointcut() {
        return pointcut;
    }

    @Override
    public Advice getAdvice() {
        return this.processor;
    }
}
