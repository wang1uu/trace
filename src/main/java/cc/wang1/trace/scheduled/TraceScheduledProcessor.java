package cc.wang1.trace.scheduled;

import cc.wang1.trace.util.TraceIds;
import org.aopalliance.intercept.MethodInterceptor;
import org.aopalliance.intercept.MethodInvocation;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class TraceScheduledProcessor implements MethodInterceptor {

    @Nullable
    @Override
    public Object invoke(@Nonnull MethodInvocation invocation) throws Throwable {
        try {
            TraceIds.set(TraceIds.random());
        } catch (Exception ignored) {
        }
        try {
            return invocation.proceed();
        } finally {
            TraceIds.clear();
        }
    }
}
