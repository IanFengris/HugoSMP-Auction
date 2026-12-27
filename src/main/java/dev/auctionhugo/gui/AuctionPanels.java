package dev.auctionhugo.gui;

import dev.auctionhugo.AuctionHugoClient;
import dev.auctionhugo.auction.Auction;
import dev.auctionhugo.auction.Bid;
import dev.auctionhugo.auction.TimeText;
import dev.auctionhugo.config.AuctionConfig;
import dev.auctionhugo.lang.Text;
import dev.auctionhugo.payment.Money;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

/** Draws everything in the main menu that is not an input widget. */
final class AuctionPanels {
    private AuctionPanels() {
    }

    static void title(GuiGraphics graphics, Font font, AuctionLayout layout) {
        String title = Text.TITLE.get();
        graphics.drawString(font, title, layout.x() + 8, layout.y() + 7, Theme.TEXT);

        Auction.State state = AuctionHugoClient.auction().state();
        String badge = switch (state) {
            case IDLE -> Text.STATE_IDLE.get();
            case RUNNING -> Text.STATE_RUNNING.get();
            case ENDED -> Text.STATE_ENDED.get();
        };
        int color = switch (state) {
            case IDLE -> Theme.TEXT_MUTED;
            case RUNNING -> Theme.SUCCESS;
            case ENDED -> Theme.GOLD;
        };
        int x = layout.x() + 16 + font.width(title);
        Theme.box(graphics, x, layout.y() + 4, font.width(badge) + 10, 14, Theme.FIELD, color);
        graphics.drawString(font, badge, x + 5, layout.y() + 7, color);

        String pay = "/pay " + AuctionHugoClient.playerName();
        int payWidth = font.width(pay) + 10;
        int payX = layout.x() + layout.width() - 58 - payWidth; // left of the language switch
        Theme.box(graphics, payX, layout.y() + 4, payWidth, 14, Theme.ACCENT, Theme.ACCENT_HOVER);
        graphics.drawString(font, pay, payX + 5, layout.y() + 7, Theme.TEXT);
    }

    static void itemCard(GuiGraphics graphics, Font font, PanelButton card, int mouseX, int mouseY) {
        ItemStack item = AuctionHugoClient.item();
        int x = card.getX();
        int y = card.getY();
        int textX = x + 42;
        int textWidth = card.getWidth() - 46;
        if (item.isEmpty()) {
            Theme.box(graphics, x + 6, y + 4, 28, 28, Theme.FIELD, Theme.BORDER);
            graphics.fill(x + 15, y + 17, x + 25, y + 19, Theme.ACCENT);
            graphics.fill(x + 19, y + 13, x + 21, y + 23, Theme.ACCENT);
            List<FormattedCharSequence> lines = font.split(Component.literal(Text.PICK_ITEM.get()), textWidth);
            int textY = y + (card.getHeight() - lines.size() * 10) / 2 + 1;
            for (FormattedCharSequence line : lines) {
                graphics.drawString(font, line, textX, textY, card.active ? Theme.TEXT : Theme.TEXT_MUTED);
                textY += 10;
            }
            return;
        }
        Theme.item(graphics, font, item, x + 4, y + 2, 2);
        graphics.drawString(font, Theme.clip(font, item.getStyledHoverName(), textWidth), textX, y + 4, Theme.TEXT);
        graphics.drawString(font, Text.ITEM_COUNT.get(item.getCount()), textX, y + 15, Theme.ACCENT_HOVER);
        if (card.active) {
            String hint = Theme.clip(font, Text.CHANGE_ITEM.get(), textWidth);
            graphics.drawString(font, hint, textX, y + 25, Theme.TEXT_MUTED);
        }
        if (card.isHovered()) {
            graphics.setTooltipForNextFrame(font, item, mouseX, mouseY);
        }
    }

    static void countdown(GuiGraphics graphics, Font font, AuctionLayout layout) {
        Auction auction = AuctionHugoClient.auction();
        AuctionConfig config = AuctionHugoClient.config();
        long seconds = config.durationSeconds;
        float progress = 1;
        int textColor = Theme.TEXT;
        int barColor = Theme.BORDER;
        if (auction.state() == Auction.State.RUNNING) {
            long now = AuctionHugoClient.now();
            long remaining = auction.remainingMillis(now);
            seconds = auction.remainingSeconds(now);
            progress = auction.progress(now);
            boolean sniping = remaining <= config.snipeWindowSeconds * 1000L;
            textColor = sniping ? Theme.ERROR : Theme.TEXT;
            barColor = sniping ? Theme.ERROR : Theme.ACCENT;
        }
        String time = TimeText.format(seconds);
        int x = layout.leftX();
        int y = layout.countdownY();
        int width = layout.leftWidth();
        Theme.scaledText(graphics, font, time, x + (width - font.width(time) * 3) / 2, y + 1, 3, textColor);
        Theme.box(graphics, x, y + 29, width, 7, Theme.FIELD, Theme.BORDER);
        graphics.fill(x + 1, y + 30, x + 1 + Math.round((width - 2) * progress), y + 35, barColor);
    }

    static void winner(GuiGraphics graphics, Font font, AuctionLayout layout, int mouseX, int mouseY) {
        int x = layout.leftX();
        int y = layout.top();
        int width = layout.leftWidth();
        int height = layout.winnerHeight();
        int center = x + width / 2;
        Optional<Bid> winner = AuctionHugoClient.auction().winner();
        int accent = winner.isPresent() ? Theme.GOLD : Theme.BORDER;
        Theme.box(graphics, x, y, width, height, Theme.PANEL, accent);
        Theme.box(graphics, x + 2, y + 2, width - 4, height - 4, Theme.PANEL, accent);

        // The 68 px of content are centered in the panel.
        int lineY = y + (height - 68) / 2;
        if (winner.isPresent()) {
            graphics.drawCenteredString(font, Text.WINNER.get(), center, lineY, Theme.GOLD);
            String name = winner.get().player();
            int scale = font.width(name) * 2 <= width - 32 ? 2 : 1;
            int nameY = lineY + (scale == 2 ? 12 : 17);
            int headX = center - (20 + font.width(name) * scale) / 2;
            Theme.playerHead(graphics, name, headX, lineY + 12, 16);
            Theme.scaledText(graphics, font, name, headX + 20, nameY, scale, Theme.TEXT);
            String amount = Theme.clip(font, Money.format(winner.get().total()), width - 12);
            graphics.drawCenteredString(font, amount, center, lineY + 33, Theme.GOLD);
        } else {
            graphics.drawCenteredString(font, Text.NO_WINNER.get(), center, lineY + 19, Theme.TEXT_MUTED);
        }

        ItemStack item = AuctionHugoClient.item();
        Component itemName = item.getStyledHoverName();
        int itemX = center - (20 + Math.min(width - 34, font.width(itemName))) / 2;
        int itemY = lineY + 50;
        Theme.item(graphics, font, item, itemX, itemY, 1);
        graphics.drawString(font, Theme.clip(font, itemName, width - 34), itemX + 20, itemY + 4, Theme.TEXT_MUTED);
        if (mouseX >= itemX && mouseX < itemX + 16 && mouseY >= itemY && mouseY < itemY + 16) {
            graphics.setTooltipForNextFrame(font, item, mouseX, mouseY);
        }
    }

    static void settingLabels(GuiGraphics graphics, Font font, AuctionLayout layout) {
        int y = layout.settingsY() + 4;
        for (Setting setting : Setting.values()) {
            String label = Theme.clip(font, setting.label.get(), layout.leftWidth() - AuctionLayout.FIELD_WIDTH - 4);
            graphics.drawString(font, label, layout.leftX(), y, Theme.TEXT_MUTED);
            y += layout.settingPitch();
        }
    }

    static void ranking(GuiGraphics graphics, Font font, AuctionLayout layout) {
        int x = layout.rightX();
        int y = layout.top();
        int width = layout.rightWidth();
        Theme.box(graphics, x, y, width, layout.contentHeight(), Theme.PANEL, Theme.BORDER);
        graphics.drawString(font, Text.TOP_BIDDERS.get(), x + 8, y + 6, Theme.ACCENT_HOVER);
        graphics.fill(x + 6, y + 16, x + width - 6, y + 17, Theme.BORDER);

        List<Bid> ranking = AuctionHugoClient.auction().ranking();
        if (ranking.isEmpty()) {
            graphics.drawCenteredString(font, Text.NO_BIDS.get(), x + width / 2, y + layout.contentHeight() / 2,
                    Theme.TEXT_MUTED);
            return;
        }
        int rowY = y + AuctionLayout.RANKING_HEADER;
        for (int i = 0; i < Math.min(AuctionLayout.RANKS, ranking.size()); i++) {
            row(graphics, font, ranking.get(i), i, x + 3, rowY, width - 6, layout.rowHeight());
            rowY += layout.rowHeight();
        }
    }

    private static void row(GuiGraphics graphics, Font font, Bid bid, int index, int x, int y, int width, int height) {
        if (index == 0) {
            graphics.fill(x, y, x + width, y + height - 1, Theme.HIGHLIGHT);
            graphics.fill(x, y, x + 2, y + height - 1, Theme.GOLD);
        }
        int color = switch (index) {
            case 0 -> Theme.GOLD;
            case 1 -> Theme.SILVER;
            case 2 -> Theme.BRONZE;
            default -> Theme.TEXT_MUTED;
        };
        int textY = y + (height - 8) / 2;
        String rank = String.valueOf(index + 1);
        graphics.drawString(font, rank, x + 17 - font.width(rank), textY, color);
        String total = Money.format(bid.total());
        int totalX = x + width - 5 - font.width(total);
        graphics.drawString(font, total, totalX, textY, index < 3 ? color : Theme.TEXT);
        String name = Theme.clip(font, bid.player(), totalX - x - 40);
        Theme.playerHead(graphics, bid.player(), x + 21, y + (height - 13) / 2, 12);
        graphics.drawString(font, name, x + 37, textY, Theme.TEXT);
    }
}
