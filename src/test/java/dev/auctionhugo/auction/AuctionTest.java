package dev.auctionhugo.auction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.auctionhugo.payment.Payment;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class AuctionTest {
    private final Auction auction = new Auction();

    // starting bid 100, 60 s, anti-snipe window 10 s, extension 15 s
    private void start() {
        auction.start(new Auction.Rules(100, 60, 10, 15), 0);
    }

    private void pay(String player, long amount, long now) {
        auction.pay(new Payment(player, amount), now);
    }

    private List<String> names() {
        return auction.ranking().stream().map(Bid::player).toList();
    }

    @Test
    void idleBeforeStart() {
        pay("ab", 500, 0);
        assertEquals(Auction.State.IDLE, auction.state());
        assertEquals(List.of(), auction.ranking());
        assertEquals(0, auction.remainingMillis(0));
        assertEquals(0, auction.progress(0));
        assertFalse(auction.tick(0));
    }

    @Test
    void sumsPaymentsAndRanksOnlyFromStartingBid() {
        start();
        pay("low", 60, 1);
        pay("high", 150, 2);
        assertEquals(List.of("high"), names());
        pay("low", 100, 3);
        assertEquals(List.of("low", "high"), names());
        assertEquals(160, auction.ranking().get(0).total());
        assertThrows(UnsupportedOperationException.class, () -> auction.ranking().clear());
    }

    @Test
    void equalTotalGoesToWhoReachedItFirst() {
        start();
        pay("second", 100, 1);
        pay("first", 200, 2);
        pay("second", 100, 3);
        assertEquals(List.of("first", "second"), names());
    }

    @Test
    void totalsAreCapped() {
        start();
        pay("ab", Long.MAX_VALUE, 1);
        pay("ab", Long.MAX_VALUE, 2);
        assertEquals(Long.MAX_VALUE, auction.ranking().get(0).total());
    }

    @Test
    void antiSnipeExtendsAtTheWindowAndRepeats() {
        start();
        pay("ab", 100, 49_999);
        assertEquals(10_001, auction.remainingMillis(49_999));
        pay("ab", 1, 50_000);
        assertEquals(25_000, auction.remainingMillis(50_000));
        pay("cd", 100, 70_000);
        assertEquals(20_000, auction.remainingMillis(70_000));
        assertEquals(20f / 90, auction.progress(70_000), 0.0001f);
    }

    @Test
    void onlyRankedPlayersExtend() {
        start();
        pay("ab", 40, 55_000);
        assertEquals(5_000, auction.remainingMillis(55_000));
        pay("ab", 60, 55_000);
        assertEquals(20_000, auction.remainingMillis(55_000));
    }

    @Test
    void windowZeroIsOff() {
        auction.start(new Auction.Rules(1, 60, 0, 15), 0);
        pay("ab", 5, 59_999);
        assertEquals(1, auction.remainingMillis(59_999));
    }

    @Test
    void paymentAtTheEndDoesNotCountAndTickEndsOnce() {
        start();
        pay("ab", 100, 60_000);
        assertEquals(List.of(), auction.ranking());
        assertEquals(0, auction.remainingMillis(61_000));
        assertEquals(0, auction.progress(61_000));
        assertFalse(auction.tick(59_999));
        assertTrue(auction.tick(60_000));
        assertFalse(auction.tick(60_001));
        assertEquals(Auction.State.ENDED, auction.state());
        assertEquals(Optional.empty(), auction.winner());
    }

    @Test
    void stopKeepsTheResultUntilResetOrStart() {
        start();
        pay("ab", 100, 1);
        assertEquals(Optional.empty(), auction.winner());
        auction.reset();
        assertEquals(Auction.State.RUNNING, auction.state());
        auction.stop();
        pay("cd", 500, 2);
        assertEquals("ab", auction.winner().orElseThrow().player());
        assertEquals(0, auction.remainingMillis(2));
        auction.reset();
        assertEquals(Auction.State.IDLE, auction.state());
        assertEquals(List.of(), auction.ranking());
        start();
        pay("ab", 100, 1);
        auction.stop();
        start();
        assertEquals(List.of(), auction.ranking());
    }
}
