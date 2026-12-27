package dev.auctionhugo.auction;

import dev.auctionhugo.payment.Payment;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * One auction: collects payments, ranks them and runs the timer.
 * Contains no Minecraft code. Every method that depends on time gets the current time in milliseconds.
 */
public final class Auction {
    public enum State { IDLE, RUNNING, ENDED }

    /** The rules of one auction. A snipe window of 0 turns anti-snipe off. */
    public record Rules(long startingBid, int durationSeconds, int snipeWindowSeconds, int extensionSeconds) {
    }

    private final Map<String, Bid> bids = new HashMap<>();
    private State state = State.IDLE;
    private Rules rules;
    private long startedAt;
    private long endsAt;
    private long nextOrder;

    /** Clears old bids and starts the timer. */
    public void start(Rules rules, long now) {
        bids.clear();
        this.rules = rules;
        startedAt = now;
        endsAt = now + rules.durationSeconds() * 1000L;
        state = State.RUNNING;
    }

    /** Records a payment. Ignored unless the auction is running and its time is not up. */
    public void pay(Payment payment, long now) {
        long remaining = remainingMillis(now);
        if (remaining == 0) {
            return;
        }
        Bid old = bids.get(payment.player());
        long before = old == null ? 0 : old.total();
        long total = before > Long.MAX_VALUE - payment.amount() ? Long.MAX_VALUE : before + payment.amount();
        bids.put(payment.player(), new Bid(payment.player(), total, nextOrder++));
        if (total >= rules.startingBid() && remaining <= rules.snipeWindowSeconds() * 1000L) {
            endsAt += rules.extensionSeconds() * 1000L;
        }
    }

    /** Ends the auction when the time is up. Returns true only on the call that ended it. */
    public boolean tick(long now) {
        if (state != State.RUNNING || now < endsAt) {
            return false;
        }
        state = State.ENDED;
        return true;
    }

    /** Ends a running auction early; the leader wins. */
    public void stop() {
        if (state == State.RUNNING) {
            state = State.ENDED;
        }
    }

    /** Leaves the result and goes back to IDLE. Does nothing while running. */
    public void reset() {
        if (state != State.RUNNING) {
            bids.clear();
            state = State.IDLE;
        }
    }

    public State state() {
        return state;
    }

    /** Players whose total reaches the starting bid, best first. */
    public List<Bid> ranking() {
        return bids.values().stream()
                .filter(bid -> bid.total() >= rules.startingBid())
                .sorted(Comparator.comparingLong(Bid::total).reversed().thenComparingLong(Bid::order))
                .toList();
    }

    /** The leader once the auction has ended; empty before that or when nobody bid enough. */
    public Optional<Bid> winner() {
        return state == State.ENDED ? ranking().stream().findFirst() : Optional.empty();
    }

    /** Time left; 0 unless running. */
    public long remainingMillis(long now) {
        return state == State.RUNNING ? Math.max(0, endsAt - now) : 0;
    }

    /** Time left in full seconds, rounded up so that 0:00 means over. */
    public long remainingSeconds(long now) {
        return (remainingMillis(now) + 999) / 1000;
    }

    /** Remaining time as 0..1 of the full time including extensions, for the progress bar. */
    public float progress(long now) {
        long remaining = remainingMillis(now);
        return remaining == 0 ? 0 : (float) remaining / (endsAt - startedAt);
    }
}
