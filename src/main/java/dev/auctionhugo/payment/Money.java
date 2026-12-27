package dev.auctionhugo.payment;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.OptionalLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads and writes money amounts the way Hugo SMP shows them. */
public final class Money {
    // Groups of three share one separator, and cents after them must use the other one.
    private static final String GROUPED =
            "\\d{1,3}(?<sep>[.,])\\d{3}(?:\\k<sep>\\d{3})*(?:(?!\\k<sep>)[.,]\\d{1,2})?";
    private static final String UNGROUPED = "\\d+(?:[.,]\\d{1,2})?";
    private static final Pattern PLAIN =
            Pattern.compile("\\s*\\$?\\s*(?<number>" + GROUPED + "|" + UNGROUPED + ")\\s*");
    private static final Pattern SUFFIXED = Pattern.compile(
            "\\s*\\$?\\s*(\\d+(?:[.,]\\d{1,3})?)\\s*([KMBTkmbt])\\s*");

    private Money() {
    }

    /** Parses "500.000", "$1,5M" or "500k". Empty when the text is not a valid positive amount. */
    public static OptionalLong parse(String text) {
        Matcher suffixed = SUFFIXED.matcher(text);
        if (suffixed.matches()) {
            int zeros = 3 * ("KMBT".indexOf(suffixed.group(2).toUpperCase(Locale.ROOT)) + 1);
            return toAmount(new BigDecimal(suffixed.group(1).replace(',', '.')).scaleByPowerOfTen(zeros));
        }
        Matcher plain = PLAIN.matcher(text);
        if (!plain.matches()) {
            return OptionalLong.empty();
        }
        // Drop the cents, then the grouping separators.
        String whole = plain.group("number").replaceFirst("[.,]\\d{1,2}$", "").replaceAll("[.,]", "");
        return toAmount(new BigDecimal(whole));
    }

    private static OptionalLong toAmount(BigDecimal value) {
        boolean valid = value.signum() > 0 && value.compareTo(BigDecimal.valueOf(Long.MAX_VALUE)) <= 0;
        return valid ? OptionalLong.of(value.longValue()) : OptionalLong.empty();
    }

    /** Formats 500000 as "$500.000". */
    public static String format(long amount) {
        return String.format(Locale.ROOT, "$%,d", amount).replace(',', '.');
    }
}
