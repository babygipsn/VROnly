package dev.babygipsn.vronly.permission;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BypassDurationParserTest {
    @Test
    void parsesInfiniteDuration() {
        var parser = new BypassDurationParser();
        assertTrue(parser.parse("inf").isInfinite());
        assertTrue(parser.parse("infinity").isInfinite());
    }

    @Test
    void parsesHoursAndCompositeUnits() {
        var parser = new BypassDurationParser();
        assertEquals(3 * 60 * 60, parser.parse("3h").toSeconds());
        assertEquals(2 * 24 * 60 * 60 + 3 * 60 * 60, parser.parse("2d 3h").toSeconds());
        assertEquals(90 * 60, parser.parse("1h 30m").toSeconds());
        assertEquals(30L * 30 * 24 * 60 * 60, parser.parse("30mth").toSeconds());
    }
}
