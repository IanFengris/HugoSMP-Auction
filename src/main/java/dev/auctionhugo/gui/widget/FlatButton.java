package dev.auctionhugo.gui.widget;

import dev.auctionhugo.gui.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

/** Button in the amethyst design. Click sound, Enter and Space come from AbstractButton. */
public final class FlatButton extends AbstractButton {
    public enum Style { PRIMARY, SECONDARY }

    private static final float FADE_MILLIS = 120;
    private static final int TEXT_PADDING = 4;

    private final Style style;
    private final Runnable onPress;
    private float fade;
    private long lastFrame = Util.getMillis();

    public FlatButton(int x, int y, int width, int height, Component label, Style style, Runnable onPress) {
        super(x, y, width, height, label);
        this.style = style;
        this.onPress = onPress;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        onPress.run();
    }

    @Override
    protected void renderContents(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        updateFade();
        if (!active) {
            Theme.box(graphics, getX(), getY(), getWidth(), getHeight(), Theme.FIELD, Theme.PANEL);
        } else if (style == Style.PRIMARY) {
            drawPrimary(graphics);
        } else {
            drawSecondary(graphics);
        }
        drawLabel(graphics);
    }

    private void updateFade() {
        // A mouse click also focuses the button, which must not keep it lit.
        boolean keyboardFocus = isFocused() && Minecraft.getInstance().getLastInputType().isKeyboard();
        boolean lit = active && (isHovered() || keyboardFocus);
        long now = Util.getMillis();
        float step = (now - lastFrame) / FADE_MILLIS;
        lastFrame = now;
        fade = Mth.clamp(lit ? fade + step : fade - step, 0, 1);
    }

    private void drawPrimary(GuiGraphics graphics) {
        int color = ARGB.srgbLerp(fade, Theme.ACCENT, Theme.ACCENT_HOVER);
        Theme.box(graphics, getX(), getY(), getWidth(), getHeight(), color, color);
        graphics.fillGradient(getX() + 1, getY() + 1, getRight() - 1, getBottom() - 1,
                color, ARGB.scaleRGB(color, 0.75f));
    }

    private void drawSecondary(GuiGraphics graphics) {
        int fill = ARGB.srgbLerp(fade, Theme.PANEL, Theme.BORDER);
        int border = ARGB.srgbLerp(fade, Theme.BORDER, Theme.ACCENT);
        Theme.box(graphics, getX(), getY(), getWidth(), getHeight(), fill, border);
    }

    private void drawLabel(GuiGraphics graphics) {
        // getMessage() is vanilla gray while disabled, so color the raw message instead.
        Component label = message.copy().withColor(active ? Theme.TEXT : Theme.TEXT_MUTED);
        // Centers the text and scrolls it if it is too long.
        renderScrollingStringOverContents(
                graphics.textRendererForWidget(this, GuiGraphics.HoveredTextEffects.NONE), label, TEXT_PADDING);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
