package dev.auctionhugo.gui;

import dev.auctionhugo.AuctionHugoClient;
import dev.auctionhugo.auction.Auction;
import dev.auctionhugo.gui.widget.FlatButton;
import dev.auctionhugo.gui.widget.FlatTextField;
import dev.auctionhugo.lang.Language;
import dev.auctionhugo.lang.Text;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** The main menu. */
public final class AuctionScreen extends Screen {
    private static final Setting[] SETTINGS = Setting.values();

    // What the player typed, also if invalid. Kept here so it survives resizing and the item picker.
    private final String[] typed = new String[SETTINGS.length];
    private final FlatTextField[] fields = new FlatTextField[SETTINGS.length];
    private AuctionLayout layout;
    private PanelButton card;
    private FlatButton mainButton;
    private FlatButton languageButton;
    private Auction.State shownState;

    public AuctionScreen() {
        super(Component.literal(Text.TITLE.get()));
        for (Setting setting : SETTINGS) {
            typed[setting.ordinal()] = setting.show(AuctionHugoClient.config());
        }
    }

    @Override
    protected void init() {
        layout = AuctionLayout.of(width, height);
        languageButton = addRenderableWidget(new FlatButton(layout.x() + layout.width() - 52, layout.y() + 4, 46, 14,
                Component.empty(), FlatButton.Style.SECONDARY, this::switchLanguage));
        card = addRenderableWidget(new PanelButton(layout.leftX(), layout.top(), layout.leftWidth(),
                AuctionLayout.CARD_HEIGHT, Component.empty(),
                (graphics, button, mouseX, mouseY) -> AuctionPanels.itemCard(graphics, font, button, mouseX, mouseY),
                () -> minecraft.setScreen(new ItemPickerScreen(this))));
        for (int i = 0; i < SETTINGS.length; i++) {
            fields[i] = addRenderableWidget(createField(i));
        }
        mainButton = addRenderableWidget(new FlatButton(layout.leftX(), layout.buttonY(), layout.leftWidth(),
                AuctionLayout.BUTTON_HEIGHT, Component.empty(), FlatButton.Style.PRIMARY, this::pressMainButton));
        // Only now, because a responder updates the other widgets.
        for (int i = 0; i < SETTINGS.length; i++) {
            int index = i;
            fields[i].setResponder(ignored -> {
                typed[index] = fields[index].getValue();
                refresh();
            });
        }
        refresh();
    }

    private FlatTextField createField(int index) {
        FlatTextField field = new FlatTextField(font,
                layout.leftX() + layout.leftWidth() - AuctionLayout.FIELD_WIDTH,
                layout.settingsY() + index * layout.settingPitch(),
                AuctionLayout.FIELD_WIDTH, AuctionLayout.FIELD_HEIGHT, Component.empty());
        field.setValue(typed[index]);
        return field;
    }

    /** Brings labels and enabled states up to date without creating new widgets. */
    private void refresh() {
        shownState = AuctionHugoClient.auction().state();
        boolean idle = shownState == Auction.State.IDLE;
        boolean valid = true;
        for (Setting setting : SETTINGS) {
            FlatTextField field = fields[setting.ordinal()];
            if (idle) {
                boolean accepted = setting.apply(typed[setting.ordinal()], AuctionHugoClient.config());
                field.setInvalid(!accepted);
                valid &= accepted;
            } else if (getFocused() == field) {
                clearFocus();
            }
            field.active = idle;
            field.setEditable(idle);
            field.setMessage(Component.literal(setting.label.get()));
        }
        card.active = idle;
        card.visible = shownState != Auction.State.ENDED;
        card.setMessage(AuctionHugoClient.item().isEmpty()
                ? Component.literal(Text.PICK_ITEM.get())
                : AuctionHugoClient.item().getHoverName());
        mainButton.active = !idle || valid && !AuctionHugoClient.item().isEmpty();
        mainButton.setMessage(Component.literal(switch (shownState) {
            case IDLE -> Text.START.get();
            case RUNNING -> Text.STOP.get();
            case ENDED -> Text.NEW_AUCTION.get();
        }));
        languageButton.setMessage(languageLabel());
    }

    private static Component languageLabel() {
        boolean german = AuctionHugoClient.config().language == Language.GERMAN;
        MutableComponent label = Component.empty();
        label.append(Component.literal(Text.LANGUAGE_GERMAN.get())
                .withColor(german ? Theme.TEXT : Theme.TEXT_MUTED));
        label.append(Component.literal(" | ").withColor(Theme.BORDER));
        label.append(Component.literal(Text.LANGUAGE_ENGLISH.get())
                .withColor(german ? Theme.TEXT_MUTED : Theme.TEXT));
        return label;
    }

    private void switchLanguage() {
        boolean german = AuctionHugoClient.config().language == Language.GERMAN;
        AuctionHugoClient.setLanguage(german ? Language.ENGLISH : Language.GERMAN);
        refresh();
    }

    // Acts on the state the button was showing: if the timer ended just now, "END NOW" must not reset.
    private void pressMainButton() {
        Auction auction = AuctionHugoClient.auction();
        switch (shownState) {
            case IDLE -> {
                AuctionHugoClient.saveConfig();
                auction.start(AuctionHugoClient.config().toRules(), AuctionHugoClient.now());
            }
            case RUNNING -> auction.stop();
            case ENDED -> auction.reset();
        }
        refresh();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        // The main button changes its meaning on click, so a double click would end or discard an auction.
        if (doubleClick && mainButton.isMouseOver(event.x(), event.y())) {
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (shownState != AuctionHugoClient.auction().state()) {
            refresh();
        }
        Theme.window(graphics, layout.x(), layout.y(), layout.width(), layout.height());
        AuctionPanels.title(graphics, font, layout);
        if (shownState == Auction.State.ENDED) {
            AuctionPanels.winner(graphics, font, layout, mouseX, mouseY);
        } else {
            AuctionPanels.countdown(graphics, font, layout);
        }
        AuctionPanels.settingLabels(graphics, font, layout);
        AuctionPanels.ranking(graphics, font, layout);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    // No blur: the world stays visible behind the violet overlay.
    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, Theme.OVERLAY);
        minecraft.gui.renderDeferredSubtitles();
    }

    // Opening with a key counts as keyboard input, which would light up the first widget.
    @Override
    protected void setInitialFocus() {
    }

    @Override
    public void removed() {
        AuctionHugoClient.saveConfig();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
