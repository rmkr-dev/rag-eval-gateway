package io.github.rmkrdev.gateway.call;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class LogSanitizerTests {

    @Test
    void returnsNullForNullInput() {
        assertThat(LogSanitizer.sanitize(null)).isNull();
    }

    @Test
    void leavesSafeValuesUnchanged() {
        assertThat(LogSanitizer.sanitize("billing-api_v1.0:chat-default")).isEqualTo("billing-api_v1.0:chat-default");
    }

    @Test
    void replacesLineBreaksAndControlCharacters() {
        assertThat(LogSanitizer.sanitize("acme\r\nWARN forged=true\t\u0000\u001b[31m"))
                .isEqualTo("acme__WARN forged=true___[31m")
                .doesNotContain("\r", "\n", "\t", "\u0000", "\u001b");
    }
}
