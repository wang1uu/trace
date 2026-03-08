package cc.wang1.trace.decorator;

import org.slf4j.MDC;
import org.springframework.core.task.TaskDecorator;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class MdcTaskDecorator implements TaskDecorator {

    @Override
    public Runnable decorate(@NonNull Runnable runnable) {
        Map<String, String> contextMap = Optional.ofNullable(MDC.getCopyOfContextMap())
                .orElse(new HashMap<>());
        return () -> {
            try {
                MDC.setContextMap(contextMap);
            } catch (Exception ignored) {
            }
            try {
                runnable.run();
            } finally {
                MDC.clear();
            }
        };
    }

}
