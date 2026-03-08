package cc.wang1.trace.autoconfigure;

import cc.wang1.trace.grpc.TraceGrpcInterceptor;
import cc.wang1.trace.properties.TraceProperties;
import io.grpc.ServerInterceptor;
import net.devh.boot.grpc.server.interceptor.GrpcGlobalServerInterceptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnClass(GrpcGlobalServerInterceptor.class)
public class GrpcTraceServerAutoConfigure {

    @Bean
    @GrpcGlobalServerInterceptor
    public ServerInterceptor traceGrpcServerInterceptor(TraceProperties traceProperties) {
        return new TraceGrpcInterceptor(traceProperties);
    }
}
