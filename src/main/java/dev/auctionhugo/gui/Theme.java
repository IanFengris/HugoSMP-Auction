package dev.auctionhugo.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ResolvableProfile;

/** Colors and shared drawing of the amethyst design. */
public final class Theme {
    public static final int OVERLAY = 0xB00A0612;
    public static final int WINDOW = 0xF2160F22;
    public static final int TITLE_BAR = 0xFF2C1C43;
    public static final int PANEL = 0xFF21172F;
    public static final int FIELD = 0xFF120B1C;
    public static final int BORDER = 0xFF4B3568;
    public static final int ACCENT = 0xFF9966CC;
    public static final int ACCENT_HOVER = 0xFFB68AE6;
    public static final int HIGHLIGHT = 0x559966CC;
    public static final int TEXT = 0xFFF3ECFB;
    public static final int TEXT_MUTED = 0xFFA594BC;
    public static final int SUCCESS = 0xFF74D9A8;
    public static final int ERROR = 0xFFE0607E;
    public static final int GOLD = 0xFFFFD35C;
    public static final int SILVER = 0xFFD3D8E3;
    public static final int BRONZE = 0xFFD9925B;

    public static final int TITLE_HEIGHT = 22;

    private Theme() {
    }

    /** Filled box with a 1 px border and cut corners. */
    public static void box(GuiGraphics graphics, int x, int y, int width, int height, int fill, int border) {
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, fill);
        graphics.fill(x + 1, y, x + width - 1, y + 1, border);
        graphics.fill(x + 1, y + height - 1, x + width - 1, y + height, border);
        graphics.fill(x, y + 1, x + 1, y + height - 1, border);
        graphics.fill(x + width - 1, y + 1, x + width, y + height - 1, border);
    }

    /** Window with a title bar, underlined in the accent color. The title text is drawn by the caller. */
    public static void window(GuiGraphics graphics, int x, int y, int width, int height) {
        box(graphics, x, y, width, height, WINDOW, BORDER);
        graphics.fillGradient(x + 1, y + 1, x + width - 1, y + TITLE_HEIGHT, TITLE_BAR, PANEL);
        graphics.fill(x + 1, y + TITLE_HEIGHT, x + width - 1, y + TITLE_HEIGHT + 1, ACCENT);
    }

    /** Text enlarged by a whole factor, with its top left corner at x, y. */
    public static void scaledText(GuiGraphics graphics, Font font, String text, int x, int y, int scale, int color) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        graphics.drawString(font, text, 0, 0, color);
        graphics.pose().popMatrix();
    }

    /** An item with its count and durability bar, enlarged by a whole factor. */
    public static void item(GuiGraphics graphics, Font font, ItemStack stack, int x, int y, int scale) {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        graphics.renderItem(stack, 0, 0);
        graphics.renderItemDecorations(font, stack, 0, 0);
        graphics.pose().popMatrix();
    }

    /** The head of a player. Shows a default skin until the real one is loaded or if there is none. */
    public static void playerHead(GuiGraphics graphics, String player, int x, int y, int size) {
        Minecraft client = Minecraft.getInstance();
        PlayerInfo online = client.getConnection().getPlayerInfo(player);
        // Bidders may have left the server, so their skin is then looked up by name. Minecraft caches the result.
        PlayerSkin skin = online != null
                ? online.getSkin()
                : client.playerSkinRenderCache().getOrDefault(ResolvableProfile.createUnresolved(player)).playerSkin();
        PlayerFaceRenderer.draw(graphics, skin, x, y, size);
    }

    /** Like the other clip, but keeps colors and styles, e.g. of custom item names. */
    public static FormattedCharSequence clip(Font font, Component text, int maxWidth) {
        return font.width(text) <= maxWidth
                ? text.getVisualOrderText()
                : StringWidget.clipText(text, font, maxWidth);
    }

    /** The text, cut with an ellipsis if it is wider than maxWidth. */
    public static String clip(Font font, String text, int maxWidth) {
        if (font.width(text) <= maxWidth) {
            return text;
        }
        String ellipsis = CommonComponents.ELLIPSIS.getString();
        return font.plainSubstrByWidth(text, Math.max(0, maxWidth - font.width(ellipsis))) + ellipsis;
    }
}
