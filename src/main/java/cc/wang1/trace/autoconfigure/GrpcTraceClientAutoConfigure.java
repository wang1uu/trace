package cc.wang1.trace.autoconfigure;

import cc.wang1.trace.grpc.TraceGrpcInterceptor;
import cc.wang1.trace.properties.TraceProperties;
import io.grpc.ClientInterceptor;
import net.devh.boot.grpc.client.interceptor.GrpcGlobalClientInterceptor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;

@AutoConfiguration
@ConditionalOnClass(GrpcGlobalClientInterceptor.class)
public class GrpcTraceClientAutoConfigure {

    @Bean
    @GrpcGlobalClientInterceptor
    public ClientInterceptor traceGrpcClientInterceptor(TraceProperties traceProperties) {
        return new TraceGrpcInterceptor(traceProperties);
    }
}
