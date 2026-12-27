package dev.auctionhugo.gui;

/**
 * Where everything in the main menu goes, computed once from the screen size.
 * The left column is card, countdown, four setting rows and the main button; the right one is the ranking.
 */
record AuctionLayout(int x, int y, int width, int height, int leftX, int leftWidth, int rightX, int rightWidth,
        int top, int contentHeight, int countdownY, int settingsY, int settingPitch, int buttonY, int rowHeight) {
    static final int PAD = 6;
    static final int CARD_HEIGHT = 36;
    static final int COUNTDOWN_HEIGHT = 36;
    static final int FIELD_WIDTH = 84;
    static final int FIELD_HEIGHT = 16;
    static final int BUTTON_HEIGHT = 22;
    static final int RANKING_HEADER = 18;
    static final int RANKS = 10;

    private static final int MAX_WIDTH = 480;
    private static final int MAX_HEIGHT = 272;
    private static final int MIN_CONTENT_HEIGHT = 198;

    static AuctionLayout of(int screenWidth, int screenHeight) {
        int width = Math.min(screenWidth - 8, MAX_WIDTH);
        int height = Math.min(screenHeight - 8, MAX_HEIGHT);
        int x = (screenWidth - width) / 2;
        int y = (screenHeight - height) / 2;
        int leftWidth = Math.clamp(width * 2 / 5, 172, 200);
        int leftX = x + PAD;
        int rightX = leftX + leftWidth + PAD;
        int rightWidth = x + width - PAD - rightX;
        int top = y + Theme.TITLE_HEIGHT + PAD;
        int content = y + height - PAD - top;

        // Extra height on big windows goes into the setting rows and the gaps between the blocks.
        int pitch = 18 + Math.max(0, content - MIN_CONTENT_HEIGHT) / 10;
        int gap = (content - CARD_HEIGHT - COUNTDOWN_HEIGHT - 4 * pitch - BUTTON_HEIGHT) / 3;
        int countdownY = top + CARD_HEIGHT + gap;
        int settingsY = countdownY + COUNTDOWN_HEIGHT + gap;
        int buttonY = top + content - BUTTON_HEIGHT;
        int rowHeight = Math.min(19, (content - RANKING_HEADER - 4) / RANKS);
        return new AuctionLayout(x, y, width, height, leftX, leftWidth, rightX, rightWidth,
                top, content, countdownY, settingsY, pitch, buttonY, rowHeight);
    }

    /** Height of the winner panel, which takes the place of card and countdown. */
    int winnerHeight() {
        return countdownY + COUNTDOWN_HEIGHT - top;
    }
}
