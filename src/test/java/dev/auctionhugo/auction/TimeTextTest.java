package dev.auctionhugo.auction;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

class TimeTextTest {
    private static void parses(int expected, String text) {
        assertEquals(OptionalInt.of(expected), TimeText.parseSeconds(text), text);
    }

    @Test
    void acceptedForms() {
        parses(300, "5:00");
        parses(5400, "1:30:00");
        parses(5400, "90:00");
        parses(90, "90");
        parses(90, " 90s ");
        parses(300, "5m");
        parses(3600, "1H");
        parses(0, "0");
        parses(86400, "24h");
        parses(86400, "24:00:00");
    }

    @Test
    void everythingElseIsEmpty() {
        String[] bad = {"", "abc", "-1", "1.5m", "5d", "1:5", "5:60", "1:60:00", "86401", "25h",
            "24:00:01", "99999h", "99999999999", ":30", "1:00:00:00"};
        for (String text : bad) {
            assertEquals(OptionalInt.empty(), TimeText.parseSeconds(text), text);
        }
    }

    @Test
    void formats() {
        assertEquals("0:00", TimeText.format(0));
        assertEquals("5:00", TimeText.format(300));
        assertEquals("59:59", TimeText.format(3599));
        assertEquals("1:00:00", TimeText.format(3600));
        assertEquals("1:30:00", TimeText.format(5400));
    }
}
