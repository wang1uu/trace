package cc.wang1.trace.autoconfigure;

import cc.wang1.trace.properties.TraceProperties;
import cc.wang1.trace.websocket.TraceChannelInterceptor;
import cc.wang1.trace.websocket.TraceStompEventListener;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.messaging.simp.config.ChannelRegistration;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@AutoConfiguration
@ConditionalOnClass({WebSocketMessageBrokerConfigurer.class, StompCommand.class})
public class StompTraceAutoConfigure implements WebSocketMessageBrokerConfigurer {

    private final TraceProperties traceProperties;

    public StompTraceAutoConfigure(TraceProperties traceProperties) {
        this.traceProperties = traceProperties;
    }

    @Bean
    @ConditionalOnMissingBean
    public TraceChannelInterceptor traceChannelInterceptor() {
        return new TraceChannelInterceptor(traceProperties);
    }

    @Bean
    @ConditionalOnMissingBean
    public TraceStompEventListener traceStompEventListener() {
        return new TraceStompEventListener(traceProperties);
    }

    @Override
    public void configureClientInboundChannel(ChannelRegistration registration) {
        registration.interceptors(traceChannelInterceptor());
    }

    @Override
    public void configureClientOutboundChannel(ChannelRegistration registration) {
        registration.interceptors(traceChannelInterceptor());
    }
}
