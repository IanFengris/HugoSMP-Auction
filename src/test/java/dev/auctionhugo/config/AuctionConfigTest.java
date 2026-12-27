package dev.auctionhugo.config;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.auctionhugo.lang.Language;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class AuctionConfigTest {
    @TempDir
    Path folder;

    private AuctionConfig load(String content) throws IOException {
        return AuctionConfig.load(Files.writeString(folder.resolve("config.json"), content));
    }

    @Test
    void savedValuesComeBack() {
        AuctionConfig config = new AuctionConfig();
        config.startingBid = 5_000;
        config.durationSeconds = 60;
        config.snipeWindowSeconds = 0;
        config.extensionSeconds = 3_600;
        config.language = Language.GERMAN;
        Path file = folder.resolve("sub/config.json");
        config.save(file);

        AuctionConfig loaded = AuctionConfig.load(file);

        assertEquals(config.toRules(), loaded.toRules());
        assertEquals(Language.GERMAN, loaded.language);
    }

    @Test
    void missingOrBrokenFileGivesDefaults() throws IOException {
        assertDefaults(AuctionConfig.load(folder.resolve("missing.json")));
        for (String content : new String[] {"", "null", "[]", "{\"startingBid\": 5", "}{"}) {
            assertDefaults(load(content));
        }
    }

    @Test
    void invalidValuesGiveDefaults() throws IOException {
        // 4294967596 would wrap around to 300 as an int
        assertDefaults(load("""
                {"startingBid": 0, "durationSeconds": 4294967596, "snipeWindowSeconds": -1,
                 "extensionSeconds": 3601, "language": "FRENCH"}"""));
        assertDefaults(load("""
                {"startingBid": null, "durationSeconds": "soon", "snipeWindowSeconds": 1.5,
                 "extensionSeconds": {}, "language": null}"""));
    }

    @Test
    void oneBadValueKeepsTheOthers() throws IOException {
        AuctionConfig config = load("{\"startingBid\": \"a lot\", \"durationSeconds\": 86400}");

        assertEquals(1_000, config.startingBid);
        assertEquals(86_400, config.durationSeconds);
    }

    private static void assertDefaults(AuctionConfig config) {
        assertEquals(new AuctionConfig().toRules(), config.toRules());
        assertEquals(Language.ENGLISH, config.language);
    }
}
