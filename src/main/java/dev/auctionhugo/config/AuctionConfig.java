package dev.auctionhugo.config;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.auctionhugo.auction.Auction;
import dev.auctionhugo.lang.Language;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The settings from the menu, stored as config/auctionhugo.json. */
public final class AuctionConfig {
    private static final Logger LOGGER = LoggerFactory.getLogger("auctionhugo");
    private static final int HOUR = 60 * 60;

    public long startingBid = 1_000;
    public int durationSeconds = 300;
    public int snipeWindowSeconds = 5;
    public int extensionSeconds = 10;
    public Language language = Language.ENGLISH;

    /** Reads the file. Missing or broken files and invalid values give the defaults. */
    public static AuctionConfig load(Path file) {
        AuctionConfig config = new AuctionConfig();
        try {
            config.read(JsonParser.parseString(Files.readString(file)).getAsJsonObject());
        } catch (NoSuchFileException e) {
            // first start
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Could not read {}, using the defaults", file, e);
        }
        return config;
    }

    public void save(Path file) {
        try {
            Files.createDirectories(file.toAbsolutePath().getParent());
            Files.writeString(file, new GsonBuilder().setPrettyPrinting().create().toJson(this));
        } catch (IOException e) {
            LOGGER.error("Could not save {}", file, e);
        }
    }

    public Auction.Rules toRules() {
        return new Auction.Rules(startingBid, durationSeconds, snipeWindowSeconds, extensionSeconds);
    }

    // Field by field, so one bad value does not reset the others.
    private void read(JsonObject json) {
        startingBid = number(json, "startingBid", 1, Long.MAX_VALUE, startingBid);
        durationSeconds = (int) number(json, "durationSeconds", 1, 24 * HOUR, durationSeconds);
        snipeWindowSeconds = (int) number(json, "snipeWindowSeconds", 0, HOUR, snipeWindowSeconds);
        extensionSeconds = (int) number(json, "extensionSeconds", 0, HOUR, extensionSeconds);
        for (Language known : Language.values()) {
            if (json.has("language") && json.get("language").toString().equals('"' + known.name() + '"')) {
                language = known;
            }
        }
    }

    private static long number(JsonObject json, String key, long min, long max, long fallback) {
        if (!json.has(key)) {
            return fallback;
        }
        try {
            long value = json.get(key).getAsBigDecimal().longValueExact();
            return value < min || value > max ? fallback : value;
        } catch (RuntimeException e) {
            return fallback; // not a whole number
        }
    }
}
