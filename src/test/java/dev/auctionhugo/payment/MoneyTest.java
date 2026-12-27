package dev.auctionhugo.payment;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.OptionalLong;
import org.junit.jupiter.api.Test;

class MoneyTest {
    private static void parses(long expected, String text) {
        assertEquals(OptionalLong.of(expected), Money.parse(text), text);
    }

    private static void rejects(String text) {
        assertEquals(OptionalLong.empty(), Money.parse(text), text);
    }

    @Test
    void plainAndGroupedNumbers() {
        parses(500000, "500000");
        parses(500000, "$500.000");
        parses(500000, " $ 500,000 ");
        parses(1234567, "1.234.567");
    }

    @Test
    void centsAreDropped() {
        parses(1234, "1.234,50");
        parses(1234, "1,234.5");
        parses(12, "12,50");
        parses(1234, "1234,50");
        rejects("0,50");
    }

    @Test
    void suffixes() {
        parses(500000, "500k");
        parses(1500000, "$1.5M");
        parses(1500000, "1,5 m");
        parses(1234000, "1.234M");
        parses(2_000_000_000L, "2B");
        parses(3_000_000_000_000L, "3t");
    }

    @Test
    void garbageZeroAndOverflow() {
        String[] bad = {"", "$", "abc", "0", "$0", "0k", "-5", "5.", ".5", "1.234.50", "1.234,567",
            "1234.567", "1.23.456", "1.2345M", "1.234.567K", "5X", "$$5"};
        for (String text : bad) {
            rejects(text);
        }
        parses(Long.MAX_VALUE, "9223372036854775807");
        rejects("9223372036854775808");
        rejects("10000000T");
        rejects("9".repeat(100));
    }

    @Test
    void formatsWithDots() {
        assertEquals("$1.234.567", Money.format(1234567));
        assertEquals("$5", Money.format(5));
    }
}
