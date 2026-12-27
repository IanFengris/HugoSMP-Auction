package dev.auctionhugo.gui;

import dev.auctionhugo.auction.TimeText;
import dev.auctionhugo.config.AuctionConfig;
import dev.auctionhugo.lang.Text;
import dev.auctionhugo.payment.Money;
import java.util.OptionalInt;
import java.util.OptionalLong;

/** The four settings of the menu: how each one is shown, checked and stored. */
enum Setting {
    STARTING_BID(Text.STARTING_BID) {
        @Override
        String show(AuctionConfig config) {
            return Money.format(config.startingBid);
        }

        @Override
        boolean apply(String input, AuctionConfig config) {
            OptionalLong amount = Money.parse(input);
            amount.ifPresent(value -> config.startingBid = value);
            return amount.isPresent();
        }
    },
    DURATION(Text.DURATION) {
        @Override
        String show(AuctionConfig config) {
            return TimeText.format(config.durationSeconds);
        }

        @Override
        boolean apply(String input, AuctionConfig config) {
            OptionalInt seconds = seconds(input, 1, 24 * 60 * 60);
            seconds.ifPresent(value -> config.durationSeconds = value);
            return seconds.isPresent();
        }
    },
    SNIPE_WINDOW(Text.SNIPE_WINDOW) {
        @Override
        String show(AuctionConfig config) {
            return TimeText.format(config.snipeWindowSeconds);
        }

        @Override
        boolean apply(String input, AuctionConfig config) {
            OptionalInt seconds = seconds(input, 0, 60 * 60);
            seconds.ifPresent(value -> config.snipeWindowSeconds = value);
            return seconds.isPresent();
        }
    },
    EXTENSION(Text.EXTENSION) {
        @Override
        String show(AuctionConfig config) {
            return TimeText.format(config.extensionSeconds);
        }

        @Override
        boolean apply(String input, AuctionConfig config) {
            OptionalInt seconds = seconds(input, 0, 60 * 60);
            seconds.ifPresent(value -> config.extensionSeconds = value);
            return seconds.isPresent();
        }
    };

    final Text label;

    Setting(Text label) {
        this.label = label;
    }

    /** The stored value as text for the input field. */
    abstract String show(AuctionConfig config);

    /** Stores the input if it is valid. Returns false and changes nothing if not. */
    abstract boolean apply(String input, AuctionConfig config);

    private static OptionalInt seconds(String input, int min, int max) {
        OptionalInt parsed = TimeText.parseSeconds(input);
        boolean valid = parsed.isPresent() && parsed.getAsInt() >= min && parsed.getAsInt() <= max;
        return valid ? parsed : OptionalInt.empty();
    }
}
