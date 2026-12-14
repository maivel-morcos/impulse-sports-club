package sportsclub.gui;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import sportsclub.model.SportType;

/**
 * The Impulse look: colours, styles, font and logo.
 *
 * Every style is a normal String that we give to setStyle(...), for example:
 *     label.setStyle(Theme.TITLE);
 */
public class Theme {

    // ----- colours (green palette that matches the Impulse logo) -----
    public static final String FOREST = "#0E2A22";      // sidebar, dark banners
    public static final String FOREST_2 = "#143529";
    public static final String FOREST_3 = "#1B4232";
    public static final String LIME = "#C6E86B";        // buttons, highlights
    public static final String OLIVE = "#55700F";
    public static final String GREEN = "#2FA04A";
    public static final String GREEN_DEEP = "#0D5C2E";
    public static final String PAPER = "#F3F1E7";       // page background
    public static final String LINE = "#E0DCCC";        // light borders
    public static final String INK = "#14201A";         // titles
    public static final String BODY = "#47544C";        // normal text
    public static final String MUTED = "#5F6C64";       // grey text

    // ----- page parts -----
    public static final String PAGE = "-fx-background-color: " + PAPER + "; -fx-font-family: 'Mulish'; "
            + "-fx-font-size: 15px;";
    public static final String SCROLL = "-fx-background: " + PAPER + "; -fx-background-color: transparent;";
    public static final String SIDEBAR = "-fx-background-color: " + FOREST + ";";
    public static final String BANNER = "-fx-background-color: linear-gradient(to right, " + FOREST + ", "
            + FOREST_3 + "); -fx-background-radius: 22;";
    public static final String CARD = "-fx-background-color: white; -fx-background-radius: 18; "
            + "-fx-border-color: " + LINE + "; -fx-border-radius: 18;";
    public static final String ROW = "-fx-background-color: #FAF9F4; -fx-background-radius: 12;";

    // ----- text -----
    public static final String TITLE = "-fx-font-size: 38px; -fx-font-weight: 800; -fx-text-fill: " + INK + ";";
    public static final String SUBTITLE = "-fx-font-size: 16px; -fx-text-fill: " + MUTED + ";";
    public static final String SECTION = "-fx-font-size: 22px; -fx-font-weight: 800; -fx-text-fill: " + INK + ";";
    public static final String CARD_TITLE = "-fx-font-size: 20px; -fx-font-weight: 800; -fx-text-fill: " + INK + ";";
    public static final String BOLD = "-fx-font-size: 16px; -fx-font-weight: 700; -fx-text-fill: " + INK + ";";
    public static final String PRICE = "-fx-font-size: 24px; -fx-font-weight: 800; -fx-text-fill: " + GREEN_DEEP + ";";
    public static final String BIG_NUMBER = "-fx-font-size: 26px; -fx-font-weight: 800; -fx-text-fill: " + INK + ";";
    public static final String FORM_LABEL = "-fx-font-size: 13px; -fx-font-weight: 700; -fx-text-fill: " + MUTED + ";";
    public static final String TEXT = "-fx-text-fill: " + BODY + ";";
    public static final String GREY = "-fx-text-fill: " + MUTED + ";";
    public static final String SMALL = "-fx-font-size: 13px; -fx-text-fill: " + MUTED + ";";
    public static final String LIGHT_TEXT = "-fx-font-size: 17px; -fx-text-fill: #D8D6CC;";
    public static final String HINT = "-fx-font-size: 13px; -fx-text-fill: " + OLIVE + "; "
            + "-fx-background-color: #F4F8E6; -fx-background-radius: 10; -fx-padding: 8 12;";

    // ----- messages at the top of a page -----
    public static final String MESSAGE_OK = "-fx-text-fill: " + GREEN_DEEP + "; -fx-font-weight: 700; "
            + "-fx-background-color: #E3F2BD; -fx-background-radius: 14; -fx-padding: 14 18;";
    public static final String MESSAGE_ERROR = "-fx-text-fill: #A8332E; -fx-font-weight: 700; "
            + "-fx-background-color: #F7E3E0; -fx-background-radius: 14; -fx-padding: 14 18;";

    // ----- buttons -----
    public static final String BUTTON = "-fx-background-color: " + LIME + "; -fx-text-fill: " + FOREST + "; "
            + "-fx-font-weight: 800; -fx-font-size: 14px; -fx-background-radius: 999; -fx-padding: 10 22; "
            + "-fx-cursor: hand;";
    public static final String BUTTON_HOVER = BUTTON + " -fx-background-color: #D3F083;";
    public static final String WHITE_BUTTON = BUTTON + " -fx-background-color: white; -fx-text-fill: " + INK + "; "
            + "-fx-border-color: " + LINE + "; -fx-border-radius: 999;";
    public static final String WHITE_BUTTON_HOVER = WHITE_BUTTON + " -fx-background-color: " + PAPER + ";";
    public static final String RED_BUTTON = BUTTON + " -fx-background-color: #F7E3E0; -fx-text-fill: #A8332E;";
    public static final String RED_BUTTON_HOVER = BUTTON + " -fx-background-color: #F2D2CD; -fx-text-fill: #A8332E;";
    public static final String NAV_BUTTON = "-fx-background-color: transparent; -fx-text-fill: #E3E1D7; "
            + "-fx-font-size: 15px; -fx-padding: 11 18; -fx-background-radius: 999; -fx-cursor: hand;";
    public static final String NAV_BUTTON_HOVER = NAV_BUTTON + " -fx-background-color: #1B3A2F;";
    public static final String NAV_BUTTON_ACTIVE = NAV_BUTTON + " -fx-background-color: " + LIME + "; "
            + "-fx-text-fill: " + FOREST + "; -fx-font-weight: 800;";

    // ----- text fields, combo boxes and check boxes -----
    public static final String FIELD = "-fx-background-color: white; -fx-background-radius: 10; "
            + "-fx-border-color: " + LINE + "; -fx-border-radius: 10; -fx-padding: 6 10;";

    /** Each sport has its own green (used for the coloured sport labels). */
    public static String sportColor(SportType type) {
        switch (type) {
            case SWIMMING:
                return GREEN;
            case TENNIS:
                return OLIVE;
            case FOOTBALL:
                return GREEN_DEEP;
            case BASKETBALL:
                return FOREST_3;
            case VOLLEYBALL:
                return "#3F8F6B";
            default:
                return FOREST_2;
        }
    }

    // =====================================================================
    // Small helper methods
    // =====================================================================

    /** Loads the Mulish font files from the fonts folder. */
    public static void loadFonts() {
        Font.loadFont(Theme.class.getResourceAsStream("fonts/Mulish-Regular.ttf"), 14);
        Font.loadFont(Theme.class.getResourceAsStream("fonts/Mulish-SemiBold.ttf"), 14);
        Font.loadFont(Theme.class.getResourceAsStream("fonts/Mulish-Bold.ttf"), 14);
        Font.loadFont(Theme.class.getResourceAsStream("fonts/Mulish-ExtraBold.ttf"), 14);
    }

    /** The Impulse logo image (the file is in the images folder). */
    public static Image logoImage() {
        return new Image("sportsclub/gui/images/impulse-logo.png");
    }

    /** The Impulse logo, ready to put on the screen, with the given height. */
    public static ImageView logo(double height) {
        ImageView imageView = new ImageView(logoImage());
        imageView.setFitHeight(height);
        imageView.setPreserveRatio(true);
        return imageView;
    }

    /** A label with a style. */
    public static Label label(String text, String style) {
        Label label = new Label(text);
        label.setStyle(style);
        label.setWrapText(true);
        return label;
    }

    /** A white box with rounded corners. */
    public static VBox card(Node... children) {
        VBox box = new VBox(12, children);
        box.setStyle(CARD + " -fx-padding: 20 22;");
        return box;
    }

    /** A lime button (the main button colour). */
    public static Button button(String text) {
        return makeButton(text, BUTTON, BUTTON_HOVER);
    }

    /** A white button (for "Back", "Details", ...). */
    public static Button whiteButton(String text) {
        return makeButton(text, WHITE_BUTTON, WHITE_BUTTON_HOVER);
    }

    /** A light red button (for "Cancel reservation"). */
    public static Button redButton(String text) {
        return makeButton(text, RED_BUTTON, RED_BUTTON_HOVER);
    }

    /** Makes a button that changes its colour when the mouse is over it. */
    private static Button makeButton(String text, String normalStyle, String hoverStyle) {
        Button button = new Button(text);
        button.setStyle(normalStyle);
        button.setMinWidth(Button.USE_PREF_SIZE);                       // never cut the text
        button.setOnMouseEntered(e -> button.setStyle(hoverStyle));     // mouse event (Lab 10)
        button.setOnMouseExited(e -> button.setStyle(normalStyle));
        return button;
    }

    /** A small rounded label with a background colour, e.g. PAID or RESERVED. */
    public static Label badge(String text, String background, String textColor) {
        Label label = new Label(text);
        label.setStyle("-fx-background-color: " + background + "; -fx-text-fill: " + textColor + "; "
                + "-fx-padding: 3 11; -fx-background-radius: 999; -fx-font-size: 11px; -fx-font-weight: 800;");
        label.setMinWidth(Label.USE_PREF_SIZE);
        return label;
    }

    /** The coloured label of a sport, e.g. "Football". */
    public static Label sportLabel(String text, SportType sport) {
        return badge(text, sportColor(sport), "white");
    }

    /** A dark label with lime text, e.g. RESERVED or YOUR COACH. */
    public static Label darkBadge(String text) {
        return badge(text, FOREST, LIME);
    }

    /** 1234.5 -> "1,234.50 EGP" */
    public static String money(double amount) {
        return String.format("%,.2f EGP", amount);
    }

    /** "CREDIT_CARD" -> "Credit card" */
    public static String pretty(String enumName) {
        String text = enumName.replace('_', ' ').toLowerCase();
        return text.substring(0, 1).toUpperCase() + text.substring(1);
    }
}
