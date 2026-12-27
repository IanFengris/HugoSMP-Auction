package dev.auctionhugo;

import com.mojang.blaze3d.platform.InputConstants;
import dev.auctionhugo.auction.Auction;
import dev.auctionhugo.config.AuctionConfig;
import dev.auctionhugo.gui.AuctionHud;
import dev.auctionhugo.gui.AuctionScreen;
import dev.auctionhugo.lang.Language;
import dev.auctionhugo.lang.Text;
import dev.auctionhugo.payment.Money;
import dev.auctionhugo.payment.Payment;
import dev.auctionhugo.payment.PaymentParser;
import java.nio.file.Path;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

/** Entry point: owns the auction and connects it to the key, the client tick and the chat. */
public final class AuctionHugoClient implements ClientModInitializer {
    private static final Auction AUCTION = new Auction();
    private static AuctionConfig config = new AuctionConfig();
    private static ItemStack item = ItemStack.EMPTY;

    private KeyMapping openKey;
    private Payment lastPayment;
    private boolean lastWasCanceled;

    @Override
    public void onInitializeClient() {
        config = AuctionConfig.load(configFile());
        Text.setLanguage(config.language);
        registerKey();
        registerChat();
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("auctionhugo", "auction"), AuctionHud::render);
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    public static Auction auction() {
        return AUCTION;
    }

    public static AuctionConfig config() {
        return config;
    }

    public static void saveConfig() {
        config.save(configFile());
    }

    /** Switches the mod language and saves it. */
    public static void setLanguage(Language language) {
        Text.setLanguage(language);
        config.language = language;
        saveConfig();
    }

    /** The item being auctioned, or an empty stack. */
    public static ItemStack item() {
        return item;
    }

    /** Remembers a copy, so the shown item stays even when the original moves. */
    public static void setItem(ItemStack stack) {
        item = stack.copy();
    }

    /** What bidders have to type to pay us. */
    public static String payCommand() {
        return "/pay " + Minecraft.getInstance().getUser().getName();
    }

    /** The clock for every auction call, in milliseconds. */
    public static long now() {
        return net.minecraft.util.Util.getMillis();
    }

    private static Path configFile() {
        return FabricLoader.getInstance().getConfigDir().resolve("auctionhugo.json");
    }

    private void registerKey() {
        KeyMapping.Category category =
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("auctionhugo", "main"));
        openKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.auctionhugo.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J, category));
    }

    private void tick(Minecraft client) {
        lastPayment = null;
        while (openKey.consumeClick()) {
            if (client.screen == null) {
                client.setScreen(new AuctionScreen());
            }
        }
        if (AUCTION.tick(now())) {
            // Only added to the local chat window, nothing goes to the server.
            client.gui.getChat().addMessage(Component.literal(resultLine()));
        }
    }

    private static String resultLine() {
        return AUCTION.winner()
                .map(winner -> Text.CHAT_WINNER.get(winner.player(), Money.format(winner.total())))
                .orElseGet(Text.CHAT_NO_WINNER::get);
    }

    // CHAT messages with a sender are written by players and could be fake payments.
    private void registerChat() {
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) {
                receive(message, false);
            }
        });
        ClientReceiveMessageEvents.GAME_CANCELED.register((message, overlay) -> {
            if (!overlay) {
                receive(message, true);
            }
        });
        ClientReceiveMessageEvents.CHAT.register((message, signed, sender, params, time) -> {
            if (sender == null) {
                receive(message, false);
            }
        });
        ClientReceiveMessageEvents.CHAT_CANCELED.register((message, signed, sender, params, time) -> {
            if (sender == null) {
                receive(message, true);
            }
        });
    }

    private void receive(Component message, boolean canceled) {
        PaymentParser.parse(message.getString()).ifPresent(payment -> {
            // A mod that hides a line and shows it again fires both kinds of event for one payment.
            if (payment.equals(lastPayment) && canceled != lastWasCanceled) {
                lastPayment = null;
                return;
            }
            lastPayment = payment;
            lastWasCanceled = canceled;
            AUCTION.pay(payment, now());
        });
    }
}
