package io.github.motazdarawsha.netra.core;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RateLimitServiceTest {
    @Test void allowsConfiguredBurstThenRejectsUntilTokensRefill() {
        RateLimitService limiter = new RateLimitService(1, 2);
        assertTrue(limiter.tryAcquire());
        assertTrue(limiter.tryAcquire());
        assertFalse(limiter.tryAcquire());
    }

    @Test void rejectsNonPositiveConfiguration() {
        assertThrows(IllegalArgumentException.class, () -> new RateLimitService(0, 1));
        assertThrows(IllegalArgumentException.class, () -> new RateLimitService(1, 0));
    }
}
