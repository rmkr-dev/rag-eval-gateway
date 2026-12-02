package io.github.rmkrdev.gateway.call;

/**
 * Neutralizes line breaks and control characters in values written to SLF4J logs so
 * caller-supplied identifiers or provider error messages cannot forge log lines.
 */
public final class LogSanitizer {

    private LogSanitizer() {
    }

    /** Returns {@code value} with CR, LF, and other ASCII control characters replaced by {@code _}. */
    public static String sanitize(String value) {
        if (value == null) {
            return null;
        }
        return value.replace('\r', '_').replace('\n', '_').replaceAll("[\\p{Cntrl}]", "_");
    }
}
