package dev.babygipsn.vronly.permission;

import java.time.Duration;
import java.time.Instant;

/**
 * Represents a temporary bypass expiration.
 */
public record BypassDuration(Duration duration, Instant expiresAt) {
    public static BypassDuration infinite() {
        return new BypassDuration(Duration.ZERO, null);
    }

    public boolean isInfinite() {
        return expiresAt == null && duration.isZero();
    }

    public long toSeconds() {
        return isInfinite() ? Long.MAX_VALUE : duration.getSeconds();
    }

    public boolean isActiveAt(Instant instant) {
        return isInfinite() || expiresAt == null || !instant.isAfter(expiresAt);
    }
}
