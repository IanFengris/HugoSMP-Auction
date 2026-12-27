package dev.auctionhugo.gui;

import dev.auctionhugo.AuctionHugoClient;
import dev.auctionhugo.gui.widget.FlatButton;
import dev.auctionhugo.lang.Text;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Lets the player choose the auctioned item. Only reads the inventory, nothing is moved. */
final class ItemPickerScreen extends Screen {
    // Rows as in the vanilla inventory: main inventory, hotbar, then head to feet and offhand.
    private static final int[][] ROWS = {
        {9, 10, 11, 12, 13, 14, 15, 16, 17},
        {18, 19, 20, 21, 22, 23, 24, 25, 26},
        {27, 28, 29, 30, 31, 32, 33, 34, 35},
        {0, 1, 2, 3, 4, 5, 6, 7, 8},
        {39, 38, 37, 36, Inventory.SLOT_OFFHAND},
    };
    private static final int SLOT = 20;
    private static final int PITCH = 22;
    private static final int ROW_GAP = 4;
    private static final int WIDTH = 9 * PITCH - 2 + 16;
    private static final int HEIGHT = 176;

    private final Screen parent;
    private boolean empty;
    private int x;
    private int y;

    ItemPickerScreen(Screen parent) {
        super(Component.literal(Text.PICKER_TITLE.get()));
        this.parent = parent;
    }

    @Override
    protected void init() {
        x = (width - WIDTH) / 2;
        y = (height - HEIGHT) / 2;
        empty = inventory().isEmpty();
        if (!empty) {
            addSlots();
        }
        addRenderableWidget(new FlatButton(x + 8, y + HEIGHT - 26, WIDTH - 16, 20,
                Component.literal(Text.BACK.get()), FlatButton.Style.SECONDARY, this::onClose));
    }

    private void addSlots() {
        int slotY = y + Theme.TITLE_HEIGHT + 6;
        for (int row = 0; row < ROWS.length; row++) {
            if (row >= 3) {
                slotY += ROW_GAP;
            }
            for (int column = 0; column < ROWS[row].length; column++) {
                addSlot(ROWS[row][column], x + 8 + column * PITCH, slotY);
            }
            slotY += PITCH;
        }
    }

    // The stack is read on every use, because the game goes on while the picker is open.
    private void addSlot(int index, int slotX, int slotY) {
        ItemStack stack = inventory().getItem(index);
        PanelButton slot = new PanelButton(slotX, slotY, SLOT, SLOT, stack.getHoverName(),
                (graphics, button, mouseX, mouseY) -> {
                    ItemStack current = inventory().getItem(index);
                    button.active = !current.isEmpty();
                    Theme.item(graphics, font, current, button.getX() + 2, button.getY() + 2, 1);
                    if (button.isHovered() && !current.isEmpty()) {
                        graphics.setTooltipForNextFrame(font, current, mouseX, mouseY);
                    }
                },
                () -> select(inventory().getItem(index)));
        slot.active = !stack.isEmpty();
        addRenderableWidget(slot);
    }

    private Inventory inventory() {
        return minecraft.player.getInventory();
    }

    private void select(ItemStack stack) {
        if (!stack.isEmpty()) {
            AuctionHugoClient.setItem(stack);
            onClose();
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (empty != inventory().isEmpty()) {
            rebuildWidgets();
        }
        Theme.window(graphics, x, y, WIDTH, HEIGHT);
        graphics.drawCenteredString(font, title, x + WIDTH / 2, y + 7, Theme.TEXT);
        if (empty) {
            graphics.drawCenteredString(font, Text.PICKER_EMPTY.get(), x + WIDTH / 2, y + HEIGHT / 2 - 4,
                    Theme.TEXT_MUTED);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, Theme.OVERLAY);
        minecraft.gui.renderDeferredSubtitles();
    }

    @Override
    protected void setInitialFocus() {
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
