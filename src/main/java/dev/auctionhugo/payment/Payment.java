package dev.auctionhugo.payment;

/** Money another player sent to us. */
public record Payment(String player, long amount) {
}
