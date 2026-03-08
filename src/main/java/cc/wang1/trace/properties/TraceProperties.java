package cc.wang1.trace.properties;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.util.CollectionUtils;

import java.util.HashSet;
import java.util.Set;

@Getter
@Setter
@ToString
@ConfigurationProperties(prefix = "trace")
public class TraceProperties {

    private Set<String> customFields;

    private String traceIdField = "traceId";

    public Set<String> getCustomFields() {
        if (CollectionUtils.isEmpty(customFields)) {
            customFields = new HashSet<>();
        }
        return customFields;
    }
}
