package maze;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

/**
 * Central UI theme for A MAZE ING.
 * <p>
 * One palette, one type scale, and semantic label/button factories so every
 * screen uses text the same way:
 * <ul>
 *   <li>{@link #FONT_TITLE} (32 bold, {@link #TEXT}) — screen titles only</li>
 *   <li>{@link #FONT_HEADING} (24 bold, {@link #TEXT}) — card/overlay titles</li>
 *   <li>{@link #FONT_SECTION} (17 bold, {@link #TEXT}) — section headings</li>
 *   <li>{@link #FONT_BODY} (15 plain, {@link #TEXT_MUT}) — subtitles &amp; body</li>
 *   <li>{@link #FONT_LABEL} (13 bold, {@link #TEXT_DIM}) — field/eyebrow labels</li>
 *   <li>{@link #FONT_SMALL} (13 plain, {@link #TEXT_DIM}/{@link #TEXT_MUT}) — hints</li>
 * </ul>
 * Accent color ({@link #PRIMARY}) is used sparingly: primary buttons, the
 * level indicator, focus rings, and selection — not as a border on everything.
 */
public final class UITheme {
    // Palette — "Pac-Dungeon": warm dark dungeon, Pac yellow accent ---------
    public static final Color BG          = new Color(23, 18, 32);   // deep dungeon plum
    public static final Color SURFACE     = new Color(36, 26, 51);   // card surface
    public static final Color SURFACE2    = new Color(50, 35, 71);   // raised surface
    public static final Color SURFACE_HOV = new Color(66, 46, 94);   // hover surface
    public static final Color BORDER      = new Color(91, 74, 117);  // muted plum border
    public static final Color PRIMARY     = new Color(255, 216, 74); // Pac yellow
    public static final Color PRIMARY_DK  = new Color(222, 166, 0);  // deep Pac gold (hover)
    public static final Color ACCENT      = new Color(255, 143, 171); // ghost pink (legacy)
    public static final Color GOAL        = new Color(255, 179, 0);  // exit amber
    public static final Color START       = new Color(77, 208, 225); // ghost cyan (start pad)
    public static final Color SUCCESS     = new Color(52, 211, 153); // emerald-400
    public static final Color SUCCESS_DK  = new Color(16, 185, 129);
    public static final Color DANGER      = new Color(248, 113, 113); // red-400
    public static final Color DANGER_DK   = new Color(220, 38, 38);
    public static final Color WALL        = new Color(108, 91, 143);  // dungeon stone plum
    public static final Color WALL_HI     = new Color(140, 120, 178); // wall highlight
    public static final Color FLOOR       = new Color(30, 22, 43);   // dungeon floor
    public static final Color FLOOR_ALT   = new Color(27, 20, 39);   // checker floor alt

    // Pac-Dungeon game colors ------------------------------------------------
    public static final Color PAC         = new Color(255, 216, 74);  // hero yellow
    public static final Color PAC_DK      = new Color(201, 138, 0);
    public static final Color PELLET      = new Color(255, 233, 184); // warm pellet cream
    public static final Color POWER       = new Color(255, 255, 255); // power pellet white
    public static final Color HAZARD      = new Color(255, 90, 78);   // ember trap red
    public static final Color HAZARD_DK   = new Color(146, 32, 24);
    public static final Color GHOST_RED   = new Color(255, 82, 82);
    public static final Color GHOST_PINK  = new Color(255, 143, 213);
    public static final Color GHOST_CYAN  = new Color(77, 208, 225);
    public static final Color GHOST_BLUE  = new Color(36, 56, 255);   // frightened body
    public static final Color GHOST_FACE  = new Color(255, 214, 196); // frightened face
    public static final Color PONCHO      = new Color(192, 57, 43);   // hero's red poncho
    public static final Color PONCHO_DK   = new Color(146, 43, 33);
    public static final Color HAT_BROWN   = new Color(139, 90, 43);   // cowboy hat
    public static final Color SKIN        = new Color(232, 184, 138);
    public static final Color SPIDER_BODY = new Color(51, 32, 77);
    public static final Color BONE        = new Color(237, 230, 214);
    public static final Color REAPER_CLOAK = new Color(23, 19, 31);
    public static final Color REAPER_FACE  = new Color(232, 224, 200);

    public static final Color TEXT        = Color.WHITE;             // primary text
    public static final Color TEXT_MUT    = new Color(216, 207, 224);// warm muted secondary
    public static final Color TEXT_DIM    = new Color(160, 148, 184);// warm dim hints/labels
    public static final Color INK         = new Color(42, 26, 0);    // text on Pac yellow

    // Type scale (use the semantic helpers below, not raw combinations) ----
    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 32);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FONT_SECTION = new Font("Segoe UI", Font.BOLD, 17);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 15);
    public static final Font FONT_BUTTON  = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_HUD     = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_LABEL   = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_VALUE   = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_MONO    = new Font("Consolas", Font.PLAIN, 14);

    private UITheme() {
    }

    // Spacing helpers --------------------------------------------------------
    public static Insets pad(int all) {
        return new Insets(all, all, all, all);
    }

    public static Insets pad(int top, int right, int bottom, int left) {
        return new Insets(top, right, bottom, left);
    }

    // Labels -----------------------------------------------------------------
    public static JLabel label(String text, Font font, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font);
        l.setForeground(color);
        return l;
    }

    /** A label horizontally centered in whatever space it is given. */
    public static JLabel centeredLabel(String text, Font font, Color color) {
        JLabel l = label(text, font, color);
        l.setHorizontalAlignment(JLabel.CENTER);
        return l;
    }

    /** Screen title: 32 bold white. */
    public static JLabel titleLabel(String text) {
        return label(text, FONT_TITLE, TEXT);
    }

    /** Card/overlay title: 24 bold white. */
    public static JLabel headingLabel(String text) {
        return label(text, FONT_HEADING, TEXT);
    }

    /** Centered card/overlay title. */
    public static JLabel centeredHeadingLabel(String text) {
        return centeredLabel(text, FONT_HEADING, TEXT);
    }

    /** Subtitle under a title: 15 regular muted. */
    public static JLabel subtitleLabel(String text) {
        return label(text, FONT_BODY, TEXT_MUT);
    }

    /** Centered subtitle. */
    public static JLabel centeredSubtitleLabel(String text) {
        return centeredLabel(text, FONT_BODY, TEXT_MUT);
    }

    /** Section/eyebrow label: 13 bold dim (pass upper-case text). */
    public static JLabel sectionLabel(String text) {
        return label(text, FONT_LABEL, TEXT_DIM);
    }

    /** Small hint/caption text: 13 regular dim. */
    public static JLabel hintLabel(String text) {
        return label(text, FONT_SMALL, TEXT_DIM);
    }

    /** Centered small hint/caption text. */
    public static JLabel centeredHintLabel(String text) {
        return centeredLabel(text, FONT_SMALL, TEXT_DIM);
    }

    // Buttons ------------------------------------------------------------------
    private static JButton styledButton(String text, Color bg, Color fg, Color hover, Color borderColor) {
        final JButton b = new JButton(text);
        b.setFont(FONT_BUTTON);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setBorderPainted(true);
        b.setOpaque(true);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setMargin(new Insets(10, 24, 10, 24));
        final javax.swing.border.Border normalBorder = new CompoundBorder(
                new LineBorder(borderColor, 1, true),
                new EmptyBorder(8, 20, 8, 20));
        final javax.swing.border.Border focusBorder = new CompoundBorder(
                new LineBorder(PRIMARY, 2, true),
                new EmptyBorder(7, 19, 7, 19));
        b.setBorder(normalBorder);
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (b.isEnabled()) {
                    b.setBackground(hover);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (b.isEnabled()) {
                    b.setBackground(bg);
                }
            }
        });
        b.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                b.setBorder(focusBorder);
            }

            @Override
            public void focusLost(FocusEvent e) {
                b.setBorder(normalBorder);
            }
        });
        return b;
    }

    /** Default button style (secondary). */
    public static JButton button(String text) {
        return secondaryButton(text);
    }

    public static JButton primaryButton(String text) {
        return styledButton(text, PRIMARY, INK, PRIMARY_DK, PRIMARY_DK);
    }

    public static JButton secondaryButton(String text) {
        return styledButton(text, SURFACE2, TEXT, SURFACE_HOV, BORDER);
    }

    public static JButton dangerButton(String text) {
        return styledButton(text, DANGER, INK, DANGER_DK, DANGER_DK);
    }

    public static JButton successButton(String text) {
        return styledButton(text, SUCCESS, INK, SUCCESS_DK, SUCCESS_DK);
    }
}
