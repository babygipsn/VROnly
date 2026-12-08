package dev.babygipsn.vronly.permission;

import java.time.Duration;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses simple human-readable duration values for temporary bypasses.
 */
public final class BypassDurationParser {
    private static final Pattern TOKEN_PATTERN = Pattern.compile("(?i)(\\d+)(\\s*)(seconds?|minutes?|hours?|days?|weeks?|months?|mths?|years?|yrs?|s|m|h|d|w|mo|y)");

    public BypassDuration parse(String value) {
        if (value == null || value.isBlank()) {
            return BypassDuration.infinite();
        }

        var normalized = value.trim().toLowerCase(Locale.ROOT);
        if (normalized.equals("inf") || normalized.equals("infinity") || normalized.equals("infinite")) {
            return BypassDuration.infinite();
        }

        var duration = Duration.ZERO;
        var matcher = TOKEN_PATTERN.matcher(normalized);
        if (!matcher.find()) {
            try {
                var hours = Long.parseLong(normalized);
                duration = Duration.ofHours(hours);
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Unsupported bypass duration: " + value, exception);
            }
        } else {
            do {
                var amount = Long.parseLong(matcher.group(1));
                var unit = matcher.group(3);
                duration = duration.plus(toDuration(amount, unit));
            } while (matcher.find());
        }

        return new BypassDuration(duration, null);
    }

    private Duration toDuration(long amount, String unit) {
        var normalized = unit.toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "s", "sec", "secs", "second", "seconds" -> Duration.ofSeconds(amount);
            case "m", "min", "mins", "minute", "minutes" -> Duration.ofMinutes(amount);
            case "h", "hr", "hrs", "hour", "hours" -> Duration.ofHours(amount);
            case "d", "day", "days" -> Duration.ofDays(amount);
            case "w", "week", "weeks" -> Duration.ofDays(amount * 7);
            case "mo", "month", "months", "mth", "mths" -> Duration.ofDays(amount * 30);
            case "y", "yr", "yrs", "year", "years" -> Duration.ofDays(amount * 365);
            default -> throw new IllegalArgumentException("Unsupported unit: " + unit);
        };
    }
}
