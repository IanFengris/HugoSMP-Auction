package dev.auctionhugo.payment;

import java.util.Optional;
import java.util.OptionalLong;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Recognises the server's "you received money" chat line. */
public final class PaymentParser {
    private static final String PREFIX = "(?:\\[HugoSMP\\] )?";
    // The $ is required: the same sentence without it would be about something other than money.
    private static final String AMOUNT = "(?<amount>\\$\\S+)";
    private static final String PLAYER = "(?<player>[A-Za-z0-9_.*]{2,17})";
    private static final Pattern GERMAN =
            Pattern.compile(PREFIX + "Du hast " + AMOUNT + " von " + PLAYER + " erhalten\\.");
    private static final Pattern ENGLISH =
            Pattern.compile(PREFIX + "You received " + AMOUNT + " from " + PLAYER + "\\.");
    private static final Pattern COLOR_CODE = Pattern.compile("\u00A7.");

    private PaymentParser() {
    }

    /** Returns the payment when the whole line is a payment message, otherwise empty. */
    public static Optional<Payment> parse(String line) {
        String plain = COLOR_CODE.matcher(line).replaceAll("").strip();
        Matcher match = GERMAN.matcher(plain);
        if (!match.matches()) {
            match = ENGLISH.matcher(plain);
            if (!match.matches()) {
                return Optional.empty();
            }
        }
        OptionalLong amount = Money.parse(match.group("amount"));
        if (amount.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new Payment(match.group("player"), amount.getAsLong()));
    }
}
