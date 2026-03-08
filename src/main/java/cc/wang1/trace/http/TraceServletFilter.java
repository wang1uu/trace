package cc.wang1.trace.http;

import cc.wang1.trace.properties.TraceProperties;
import cc.wang1.trace.util.TraceIds;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;

public class TraceServletFilter implements Filter {

    private final TraceProperties traceProperties;

    public TraceServletFilter(TraceProperties traceProperties) {
        this.traceProperties = traceProperties;
    }

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain)
            throws IOException, ServletException {
        try {
            if (servletRequest instanceof HttpServletRequest) {
                HttpServletRequest request = (HttpServletRequest) servletRequest;
                String traceId = request.getHeader(traceProperties.getTraceIdField());
                TraceIds.set(traceId != null ? traceId : TraceIds.random());
            }
        } catch (Exception ignored) {
        }
        try {
            filterChain.doFilter(servletRequest, servletResponse);
        } finally {
            TraceIds.clear();
        }
    }
}
