package dev.auctionhugo.auction;

/**
 * Everything one player has paid in the current auction.
 *
 * @param order counts up with every payment; on equal totals the lower order (reached first) ranks higher
 */
public record Bid(String player, long total, long order) {
}
