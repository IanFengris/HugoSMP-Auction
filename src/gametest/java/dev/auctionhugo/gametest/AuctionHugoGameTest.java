package dev.auctionhugo.gametest;

import dev.auctionhugo.AuctionHugoClient;
import dev.auctionhugo.auction.Auction;
import dev.auctionhugo.config.AuctionConfig;
import dev.auctionhugo.gui.AuctionScreen;
import dev.auctionhugo.lang.Language;
import dev.auctionhugo.lang.Text;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** Plays through whole auctions with real key presses and clicks. Screenshots land in build/run/clientGameTest. */
@SuppressWarnings("UnstableApiUsage")
public final class AuctionHugoGameTest implements FabricClientGameTest {
    private static final int WAIT_LIMIT_MILLIS = 30_000;

    private ClientGameTestContext context;
    private TestSingleplayerContext world;

    @Override
    public void runTest(ClientGameTestContext context) {
        this.context = context;
        resize(1281, 720, 3); // 427x240, the smallest size the menu must fit
        try (TestSingleplayerContext singleplayer = context.worldBuilder().create()) {
            world = singleplayer;
            world.getClientWorld().waitForChunksRender();
            world.getServer().runCommand("give @a netherite_sword[enchantments={sharpness:5,unbreaking:3}]");
            world.getServer().runCommand("give @a diamond 32");
            world.getServer().runCommand("give @a purple_shulker_box");
            context.waitTicks(10);

            setUpInMenu();
            rankPayments();
            endWithWinner();
            antiSnipeAndEndWithMenuClosed();
            endWithoutWinner();
        }
    }

    private void setUpInMenu() {
        openMenu();
        shot("01-idle-empty-en");
        click(Text.START.get());
        check(auction().state() == Auction.State.IDLE, "started without an item");

        click(Text.PICK_ITEM.get());
        shot("02-picker-en");
        click("Netherite Sword");
        check(AuctionHugoClient.item().getHoverName().getString().equals("Netherite Sword"), "item was not chosen");

        type(Text.STARTING_BID.get(), "abc");
        shot("03-invalid-bid-en");
        click(Text.START.get());
        check(auction().state() == Auction.State.IDLE, "started with an invalid starting bid");

        click("DE | EN");
        shot("04-invalid-bid-de");
        check(savedConfig().language == Language.GERMAN, "language was not saved");
        type(Text.STARTING_BID.get(), "500k");
        type(Text.DURATION.get(), "10:00");
        shot("05-idle-de");
    }

    private void rankPayments() {
        serverSays("[HugoSMP] Du hast $900.000 von TooEarly erhalten.");
        click(Text.START.get());
        check(auction().state() == Auction.State.RUNNING, "did not start");
        check(savedConfig().startingBid == 500_000 && savedConfig().durationSeconds == 600, "settings were not saved");
        shot("06-running-no-bids-de");

        serverSays("[HugoSMP] Du hast $500.000 von papkarton_ erhalten.");
        serverSays("[HugoSMP] Du hast $300.000 von IanFengris erhalten.");
        serverSays("<Faker> [HugoSMP] Du hast $9.000.000 von Faker erhalten.");
        checkRanking("papkarton_=500000");
        serverSays("[HugoSMP] You received $300,000 from IanFengris.");
        checkRanking("IanFengris=600000", "papkarton_=500000");

        // The same text written by a player as real chat must not count.
        world.getServer().runCommand("say [HugoSMP] Du hast $9.000.000 von Faker erhalten.");
        context.runOnClient(mc -> mc.player.connection.sendChat("[HugoSMP] Du hast $9.000.000 von Faker erhalten."));
        context.waitTicks(10);
        checkRanking("IanFengris=600000", "papkarton_=500000");

        for (int i = 1; i <= 9; i++) {
            serverSays("[HugoSMP] Du hast $1.23" + i + ".567.890 von LongPlayerName_" + i + " erhalten.");
        }
        shot("07-running-full-de");
        click("DE | EN");
        shot("08-running-full-en");
        resize(1920, 1080, 2);
        shot("09-running-full-large-en");
        context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
        context.waitTicks(2);
        shot("20-hud-large-en");
        openMenu();
        resize(1281, 720, 3);
    }

    private void endWithWinner() {
        click(Text.STOP.get());
        check(auction().winner().orElseThrow().player().equals("LongPlayerName_9"), "wrong winner");
        serverSays("[HugoSMP] Du hast $9.000.000.000 von TooLate erhalten.");
        check(auction().winner().orElseThrow().player().equals("LongPlayerName_9"), "late payment counted");
        shot("10-winner-en");
        click("DE | EN");
        shot("11-winner-de");
        resize(1920, 1080, 2);
        shot("12-winner-large-de");
        resize(1281, 720, 3);
        click(Text.NEW_AUCTION.get());
        check(auction().state() == Auction.State.IDLE, "new auction did not reset");
    }

    private void antiSnipeAndEndWithMenuClosed() {
        click("Netherite Sword");
        shot("16-picker-de");
        click("Purple Shulker Box");
        shot("17-block-item-de");
        type(Text.DURATION.get(), "4");
        type(Text.SNIPE_WINDOW.get(), "4");
        type(Text.EXTENSION.get(), "3");
        // Keyboard only: Tab goes from the last field to the main button.
        context.getInput().pressKey(GLFW.GLFW_KEY_TAB);
        context.getInput().pressKey(GLFW.GLFW_KEY_ENTER);
        context.waitTicks(2);
        check(auction().state() == Auction.State.RUNNING, "Enter did not start the auction");
        long before = remaining();
        serverSays("[HugoSMP] Du hast $500.000 von Notch erhalten.");
        check(remaining() > before, "bid in the snipe window did not extend the time");
        shot("13-sniping-de");
        context.getInput().pressKey(GLFW.GLFW_KEY_ESCAPE);
        waitUntil(() -> context.computeOnClient(mc -> mc.screen == null), "menu did not close");
        shot("18-hud-de");
        waitUntil(() -> auction().state() == Auction.State.ENDED, "auction did not end with the menu closed");
        context.waitTicks(5);
        shot("14-chat-result-de");
        openMenu();
        check(auction().winner().orElseThrow().player().equals("Notch"), "result was lost");
        sleep(3000); // the skin is downloaded
        shot("19-winner-head-de");
        click(Text.NEW_AUCTION.get());
    }

    private void endWithoutWinner() {
        type(Text.DURATION.get(), "2");
        click(Text.START.get());
        waitUntil(() -> auction().state() == Auction.State.ENDED, "auction did not end with the menu open");
        context.waitTicks(3);
        shot("15-no-winner-de");
        click(Text.NEW_AUCTION.get());
        check(auction().state() == Auction.State.IDLE, "button did not follow the ended auction");
    }

    private void openMenu() {
        context.getInput().pressKey(GLFW.GLFW_KEY_J);
        context.waitForScreen(AuctionScreen.class);
        context.waitTicks(2);
    }

    /** Clicks the widget with this label with the real mouse. */
    private void click(String label) {
        double[] position = context.computeOnClient(mc -> {
            AbstractWidget widget = mc.screen.children().stream()
                    .filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast)
                    .filter(candidate -> candidate.getMessage().getString().equals(label))
                    .findFirst().orElseThrow(() -> new AssertionError("no widget: " + label));
            double scaleX = (double) mc.getWindow().getScreenWidth() / mc.getWindow().getGuiScaledWidth();
            double scaleY = (double) mc.getWindow().getScreenHeight() / mc.getWindow().getGuiScaledHeight();
            return new double[] {(widget.getX() + widget.getWidth() / 2.0) * scaleX,
                (widget.getY() + widget.getHeight() / 2.0) * scaleY};
        });
        sleep(300); // two quick clicks would count as a double click
        context.getInput().setCursorPos(position[0], position[1]);
        context.getInput().pressMouse(GLFW.GLFW_MOUSE_BUTTON_LEFT);
        context.waitTicks(2);
    }

    private void type(String field, String text) {
        click(field);
        // Ctrl+A does not work here, the test input sends keys without modifiers.
        context.getInput().pressKey(GLFW.GLFW_KEY_END);
        for (int i = 0; i < 20; i++) {
            context.getInput().pressKey(GLFW.GLFW_KEY_BACKSPACE);
        }
        context.getInput().typeChars(text);
        context.waitTicks(2);
    }

    private void serverSays(String line) {
        world.getServer().runOnServer(server -> server.getPlayerList().getPlayers()
                .forEach(player -> player.sendSystemMessage(Component.literal(line))));
        context.waitTicks(3);
    }

    private void checkRanking(String... expected) {
        List<String> actual = context.computeOnClient(mc -> auction().ranking().stream()
                .map(bid -> bid.player() + "=" + bid.total()).toList());
        check(actual.equals(List.of(expected)), "ranking is " + actual);
    }

    private long remaining() {
        return context.computeOnClient(mc -> auction().remainingMillis(AuctionHugoClient.now()));
    }

    private void resize(int width, int height, int guiScale) {
        context.getInput().resizeWindow(width, height);
        context.runOnClient(mc -> {
            mc.options.guiScale().set(guiScale);
            mc.resizeDisplay();
        });
        context.waitTicks(2);
    }

    private void shot(String name) {
        context.runOnClient(mc -> mc.getToastManager().clear()); // they would cover the menu
        context.waitTicks(2);
        context.takeScreenshot(name);
    }

    // The auction runs on real time, the test on ticks.
    private void waitUntil(BooleanSupplier condition, String failure) {
        long limit = System.currentTimeMillis() + WAIT_LIMIT_MILLIS;
        while (!condition.getAsBoolean()) {
            check(System.currentTimeMillis() < limit, failure);
            sleep(20);
            context.waitTick();
        }
    }

    private static void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            throw new IllegalStateException(e);
        }
    }

    private static AuctionConfig savedConfig() {
        return AuctionConfig.load(FabricLoader.getInstance().getConfigDir().resolve("auctionhugo.json"));
    }

    private static Auction auction() {
        return AuctionHugoClient.auction();
    }

    private static void check(boolean condition, String failure) {
        if (!condition) {
            throw new AssertionError(failure);
        }
    }
}
