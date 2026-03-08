package cc.wang1.trace.http;

import cc.wang1.trace.context.TraceContext;
import cc.wang1.trace.properties.TraceProperties;
import org.springframework.lang.NonNull;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;

public class CustomFieldServletFilter extends OncePerRequestFilter {

    private final TraceProperties traceProperties;

    public CustomFieldServletFilter(TraceProperties traceProperties) {
        this.traceProperties = traceProperties;
    }

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull FilterChain chain)
            throws IOException, ServletException {
        try {
            Set<String> fields = traceProperties.getCustomFields();
            for (String field : fields) {
                String value = request.getHeader(field);
                if (value != null) {
                    TraceContext.set(field, value);
                }
            }
        } catch (Exception ignored) {
        }
        try {
            chain.doFilter(request, response);
        } finally {
            TraceContext.clear(traceProperties.getCustomFields());
        }
    }
}
