package dev.auctionhugo.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

/** A clickable box with its own content: the item card and the picker slots. */
final class PanelButton extends AbstractButton {
    interface Content {
        void draw(GuiGraphics graphics, PanelButton button, int mouseX, int mouseY);
    }

    private final Content content;
    private final Runnable onPress;

    PanelButton(int x, int y, int width, int height, Component narration, Content content, Runnable onPress) {
        super(x, y, width, height, narration);
        this.content = content;
        this.onPress = onPress;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        onPress.run();
    }

    @Override
    protected void renderContents(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        boolean keyboardFocus = isFocused() && Minecraft.getInstance().getLastInputType().isKeyboard();
        boolean lit = active && (isHovered() || keyboardFocus);
        Theme.box(graphics, getX(), getY(), getWidth(), getHeight(),
                lit ? Theme.BORDER : Theme.PANEL, lit ? Theme.ACCENT_HOVER : Theme.BORDER);
        content.draw(graphics, this, mouseX, mouseY);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
