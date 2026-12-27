package dev.auctionhugo.lang;

/** Every text the mod shows, in English and German. To change a wording, edit it here. */
public enum Text {
    TITLE("AUCTION HUGO", "AUCTION HUGO"),
    LANGUAGE_GERMAN("DE", "DE"),
    LANGUAGE_ENGLISH("EN", "EN"),
    STATE_IDLE("READY", "BEREIT"),
    STATE_RUNNING("RUNNING", "LÄUFT"),
    STATE_ENDED("ENDED", "BEENDET"),
    TOP_BIDDERS("TOP BIDDERS", "TOP-BIETER"),
    NO_BIDS("No bids yet", "Noch keine Gebote"),
    PICK_ITEM("Click to choose an item", "Klicken, um ein Item zu wählen"),
    ITEM_COUNT("x%s", "x%s"),
    CHANGE_ITEM("Click to change", "Klicken zum Ändern"),
    PICKER_TITLE("CHOOSE AN ITEM", "ITEM AUSWÄHLEN"),
    PICKER_EMPTY("Your inventory is empty", "Dein Inventar ist leer"),
    BACK("Back", "Zurück"),
    STARTING_BID("Starting bid", "Mindestgebot"),
    DURATION("Duration", "Dauer"),
    SNIPE_WINDOW("Snipe window", "Snipe-Fenster"),
    EXTENSION("Extension", "Verlängerung"),
    START("START AUCTION", "AUKTION STARTEN"),
    STOP("END NOW", "JETZT BEENDEN"),
    NEW_AUCTION("NEW AUCTION", "NEUE AUKTION"),
    WINNER("WINNER", "GEWINNER"),
    NO_WINNER("No winner", "Kein Gewinner"),
    CHAT_WINNER("Auction over! %s wins with %s.", "Auktion vorbei! %s gewinnt mit %s."),
    CHAT_NO_WINNER("Auction over! Nobody bid enough.", "Auktion vorbei! Niemand hat genug geboten.");

    private static Language language = Language.ENGLISH;

    private final String english;
    private final String german;

    Text(String english, String german) {
        this.english = english;
        this.german = german;
    }

    public static void setLanguage(Language newLanguage) {
        language = newLanguage;
    }

    /** The text in the current language, with %s placeholders filled in. */
    public String get(Object... args) {
        return (language == Language.GERMAN ? german : english).formatted(args);
    }
}
