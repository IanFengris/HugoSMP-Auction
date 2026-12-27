package dev.auctionhugo.auction;

import java.util.Locale;
import java.util.OptionalInt;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Reads and writes durations for the menu. */
public final class TimeText {
    private static final int MAX_SECONDS = 24 * 60 * 60;
    // At most 5 leading digits, so neither parseInt nor the arithmetic below can overflow an int.
    private static final Pattern CLOCK = Pattern.compile("(?:(\\d{1,5}):([0-5]\\d)|(\\d{1,5})):([0-5]\\d)");
    private static final Pattern UNIT = Pattern.compile("(\\d{1,5})\\s*([smhSMH])?");

    private TimeText() {
    }

    /** Parses "5:00", "1:30:00", "90", "90s", "5m" or "1h" to seconds. A plain number means seconds. */
    public static OptionalInt parseSeconds(String text) {
        String input = text.strip();
        Matcher unit = UNIT.matcher(input);
        if (unit.matches()) {
            return limited(Integer.parseInt(unit.group(1)) * secondsPer(unit.group(2)));
        }
        Matcher clock = CLOCK.matcher(input);
        if (!clock.matches()) {
            return OptionalInt.empty();
        }
        int seconds = Integer.parseInt(clock.group(4));
        if (clock.group(1) != null) { // h:mm:ss
            return limited(Integer.parseInt(clock.group(1)) * 3600 + Integer.parseInt(clock.group(2)) * 60 + seconds);
        }
        return limited(Integer.parseInt(clock.group(3)) * 60 + seconds);
    }

    private static int secondsPer(String unit) {
        if (unit == null || unit.equalsIgnoreCase("s")) {
            return 1;
        }
        return unit.equalsIgnoreCase("m") ? 60 : 3600;
    }

    private static OptionalInt limited(int seconds) {
        return seconds <= MAX_SECONDS ? OptionalInt.of(seconds) : OptionalInt.empty();
    }

    /** Formats 300 as "5:00" and 5400 as "1:30:00". */
    public static String format(long seconds) {
        long hours = seconds / 3600;
        long minutes = seconds / 60 % 60;
        if (hours > 0) {
            return String.format(Locale.ROOT, "%d:%02d:%02d", hours, minutes, seconds % 60);
        }
        return String.format(Locale.ROOT, "%d:%02d", minutes, seconds % 60);
    }
}
