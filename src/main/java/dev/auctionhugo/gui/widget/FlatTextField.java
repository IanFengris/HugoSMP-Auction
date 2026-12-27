package dev.auctionhugo.gui.widget;

import dev.auctionhugo.gui.Theme;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

/** EditBox in the amethyst design. Position and size mean the outer box. */
public final class FlatTextField extends EditBox {
    private static final int TEXT_PADDING = 4;

    private boolean invalid;

    public FlatTextField(Font font, int x, int y, int width, int height, Component label) {
        super(font, x, y, width, height, label);
        setTextColorUneditable(Theme.TEXT_MUTED);
    }

    public void setInvalid(boolean invalid) {
        this.invalid = invalid;
    }

    // Returning false hides the vanilla texture. EditBox still keeps its own padding and
    // vertical centering, because those read the private field and not this method.
    @Override
    public boolean isBordered() {
        return false;
    }

    @Override
    public int getInnerWidth() {
        return getWidth() - 2 * TEXT_PADDING;
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Theme.box(graphics, getX(), getY(), getWidth(), getHeight(), Theme.FIELD, borderColor());
        setTextColor(active ? Theme.TEXT : Theme.TEXT_MUTED);
        super.renderWidget(graphics, mouseX, mouseY, partialTick);
    }

    private int borderColor() {
        if (invalid) {
            return Theme.ERROR;
        }
        return active && isFocused() ? Theme.ACCENT : Theme.BORDER;
    }
}
