package io.github.rmkrdev.gateway.call;

import static org.assertj.core.api.Assertions.assertThat;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import io.github.rmkrdev.gateway.api.Usage;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.support.StaticListableBeanFactory;

class CallObserversTests {

    @Test
    void fansOutOutcomesAndSanitizesLoggedFields() {
        Logger logger = (Logger) LoggerFactory.getLogger(CallObservers.class);
        Level previous = logger.getLevel();
        logger.setLevel(Level.DEBUG);
        ListAppender<ILoggingEvent> appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        try {
            List<CallOutcome> seen = new ArrayList<>();
            StaticListableBeanFactory factory = new StaticListableBeanFactory();
            factory.addBean("failing", (CallObserver) outcome -> {
                throw new IllegalStateException("observer boom");
            });
            factory.addBean("recording", (CallObserver) seen::add);
            CallObservers observers = new CallObservers(factory.getBeanProvider(CallObserver.class));

            observers.completed(new CallOutcome("id\r\n1", Instant.now(), "client", "model\nforged",
                    "provider\r2", "pm", false, List.of(), new Usage(1, 2), "stop", Duration.ofMillis(5),
                    Duration.ofMillis(10), "err\nline"));

            assertThat(seen).hasSize(1);
            assertThat(appender.list).hasSize(2);
            assertThat(appender.list.get(0).getFormattedMessage())
                    .contains("id=id__1")
                    .contains("model=model_forged")
                    .contains("provider=provider_2")
                    .contains("error=err_line")
                    .doesNotContain("\r", "\n");
            assertThat(appender.list.get(1).getFormattedMessage())
                    .contains("failed for call id__1")
                    .doesNotContain("\r", "\n");
        } finally {
            logger.detachAppender(appender);
            logger.setLevel(previous);
        }
    }
}
