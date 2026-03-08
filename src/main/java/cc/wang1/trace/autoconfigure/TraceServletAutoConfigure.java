package cc.wang1.trace.autoconfigure;

import cc.wang1.trace.constant.TraceConstant;
import cc.wang1.trace.http.CustomFieldServletFilter;
import cc.wang1.trace.http.TraceServletFilter;
import cc.wang1.trace.properties.TraceProperties;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;

import jakarta.servlet.Filter;

@AutoConfiguration
@ConditionalOnClass(Filter.class)
public class TraceServletAutoConfigure {

    @Bean
    @ConditionalOnMissingBean
    public TraceServletFilter traceServletFilter(TraceProperties traceProperties) {
        return new TraceServletFilter(traceProperties);
    }

    @Bean
    public FilterRegistrationBean<TraceServletFilter> traceServletFilterRegistration(TraceServletFilter traceServletFilter) {
        FilterRegistrationBean<TraceServletFilter> registration = new FilterRegistrationBean<>(traceServletFilter);
        registration.addUrlPatterns("/*");
        registration.setName("traceServletFilter");
        registration.setOrder(TraceConstant.TRACE_FILTER_ORDER);
        return registration;
    }

    @Bean
    @ConditionalOnMissingBean
    public CustomFieldServletFilter customFieldServletFilter(TraceProperties traceProperties) {
        return new CustomFieldServletFilter(traceProperties);
    }

    @Bean
    @ConditionalOnMissingBean(name = "customFieldServletFilterRegistration")
    public FilterRegistrationBean<CustomFieldServletFilter> customFieldServletFilterRegistration(CustomFieldServletFilter customFieldServletFilter) {
        FilterRegistrationBean<CustomFieldServletFilter> registration = new FilterRegistrationBean<>(customFieldServletFilter);
        registration.addUrlPatterns("/*");
        registration.setName("customFieldServletFilter");
        registration.setOrder(TraceConstant.CUSTOM_FIELD_FILTER_ORDER);
        return registration;
    }
}
