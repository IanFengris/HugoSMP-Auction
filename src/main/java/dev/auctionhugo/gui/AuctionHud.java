package dev.auctionhugo.gui;

import dev.auctionhugo.AuctionHugoClient;
import dev.auctionhugo.auction.Auction;
import dev.auctionhugo.auction.TimeText;
import dev.auctionhugo.lang.Text;
import dev.auctionhugo.payment.Money;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

/** Small panel at the left screen edge while an auction runs, so stream viewers see the starting bid and whom to pay. */
public final class AuctionHud {
    private static final int X = 4;
    private static final int WIDTH = 136;
    private static final int HEIGHT = 72;
    /** Room for the chat and the hotbar below the panel. */
    private static final int CHAT_SPACE = 134;

    private AuctionHud() {
    }

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        Auction auction = AuctionHugoClient.auction();
        // The menu shows the same values itself.
        if (auction.state() != Auction.State.RUNNING || client.screen instanceof AuctionScreen) {
            return;
        }
        Font font = client.font;
        int y = Math.min((graphics.guiHeight() - HEIGHT) / 2, graphics.guiHeight() - CHAT_SPACE - HEIGHT);
        Theme.box(graphics, X, y, WIDTH, HEIGHT, Theme.WINDOW, Theme.ACCENT);

        ItemStack item = AuctionHugoClient.item();
        Theme.item(graphics, font, item, X + 5, y + 4, 1);
        graphics.drawString(font, Theme.clip(font, item.getHoverName(), WIDTH - 32), X + 26, y + 8, Theme.TEXT);

        graphics.drawString(font, Text.STARTING_BID.get(), X + 6, y + 25, Theme.TEXT_MUTED);
        String time = TimeText.format(auction.remainingSeconds(AuctionHugoClient.now()));
        graphics.drawString(font, time, X + WIDTH - 6 - font.width(time), y + 25, Theme.TEXT);

        String bid = Money.format(AuctionHugoClient.config().startingBid);
        int scale = font.width(bid) * 2 <= WIDTH - 12 ? 2 : 1;
        Theme.scaledText(graphics, font, bid, X + 6, y + (scale == 2 ? 37 : 41), scale, Theme.GOLD);
        graphics.drawString(font, AuctionHugoClient.payCommand(), X + 6, y + 58, Theme.ACCENT_HOVER);
    }
}
