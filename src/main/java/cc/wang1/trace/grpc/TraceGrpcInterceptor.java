package cc.wang1.trace.grpc;

import cc.wang1.trace.context.TraceContext;
import cc.wang1.trace.properties.TraceProperties;
import cc.wang1.trace.util.TraceIds;
import io.grpc.*;

import java.util.Set;

public class TraceGrpcInterceptor implements ServerInterceptor, ClientInterceptor {

    private final TraceProperties traceProperties;

    public TraceGrpcInterceptor(TraceProperties traceProperties) {
        this.traceProperties = traceProperties;
    }

    @Override
    public <ReqT, RespT> ClientCall<ReqT, RespT> interceptCall(MethodDescriptor<ReqT, RespT> method,
                                                               CallOptions callOptions, Channel next) {
        return new ForwardingClientCall.SimpleForwardingClientCall<>(next.newCall(method, callOptions)) {
            @Override
            public void start(Listener<RespT> responseListener, Metadata headers) {
                try {
                    String traceIdField = traceProperties.getTraceIdField();
                    headers.put(Metadata.Key.of(traceIdField, Metadata.ASCII_STRING_MARSHALLER), TraceIds.getOrRandom());

                    Set<String> fields = traceProperties.getCustomFields();
                    for (String field : fields) {
                        String value = TraceContext.get(field);
                        if (value != null) {
                            headers.put(Metadata.Key.of(field, Metadata.ASCII_STRING_MARSHALLER), value);
                        }
                    }
                } catch (Exception ignored) {
                }
                super.start(responseListener, headers);
            }
        };
    }

    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(ServerCall<ReqT, RespT> call, Metadata headers,
                                                                 ServerCallHandler<ReqT, RespT> next) {
        try {
            String traceIdField = traceProperties.getTraceIdField();
            String traceId = headers.get(Metadata.Key.of(traceIdField, Metadata.ASCII_STRING_MARSHALLER));
            TraceIds.set(traceId != null ? traceId : TraceIds.random());

            Set<String> fields = traceProperties.getCustomFields();
            for (String field : fields) {
                String value = headers.get(Metadata.Key.of(field, Metadata.ASCII_STRING_MARSHALLER));
                if (value != null) {
                    TraceContext.set(field, value);
                }
            }
        } catch (Exception ignored) {
        }

        return new ForwardingServerCallListener.SimpleForwardingServerCallListener<>(next.startCall(call, headers)) {
            @Override
            public void onComplete() {
                try {
                    super.onComplete();
                } finally {
                    TraceIds.clear();
                    TraceContext.clear(traceProperties.getCustomFields());
                }
            }

            @Override
            public void onCancel() {
                try {
                    super.onCancel();
                } finally {
                    TraceIds.clear();
                    TraceContext.clear(traceProperties.getCustomFields());
                }
            }
        };
    }
}
