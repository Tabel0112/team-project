package view;

import java.awt.Color;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import javax.swing.*;

/** Shared typography and colors for the desktop workspace. */
public final class StudyStyle {
  /** The main colour, navy #0f1b5e, used for headings, the header bar and primary buttons. */
  static final Color INK = new Color(0x0f1b5e);
  /** Light navy tint for card backs and other soft backgrounds. */
  static final Color TINT = new Color(0xE4EBF7);
  /** Thin borders around panels and cards. */
  static final Color BORDER = new Color(0xC8D1E0);
  /** Pale text shown on the navy header. */
  static final Color ON_INK_MUTED = new Color(0xC8D6EE);

  /** Serif fonts to use, best first; Georgia ships with macOS and Windows. */
  private static final String[] SERIF_FAMILIES = {"Georgia", "Times New Roman", Font.SERIF};

  private StudyStyle() { }

  public static void install() {
    try {
      UIManager.setLookAndFeel(new javax.swing.plaf.nimbus.NimbusLookAndFeel());
    } catch (UnsupportedLookAndFeelException ignored) {
      // Swing still supplies its platform defaults.
    }
    UIManager.put("control", new Color(0xF5F7FA));
    UIManager.put("Button.background", new Color(0xD7E0F0));
    UIManager.put("Button.textForeground", INK);
    UIManager.put("nimbusBase", new Color(0x4F638C));
    UIManager.put("nimbusSelectionBackground", INK);
    UIManager.put("nimbusFocus", new Color(0x4A6FB5));
    // Nimbus builds every component's font from its own "defaultFont", so set it there.
    final Font serif = new Font(serifFamily(), Font.PLAIN, 14);
    UIManager.getLookAndFeelDefaults().put("defaultFont", serif);
    UIManager.put("defaultFont", serif);
  }

  /** Returns the first serif font installed on this computer. */
  static String serifFamily() {
    String[] installed;
    try {
      installed = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
    } catch (RuntimeException e) {
      return Font.SERIF;
    }
    for (String family : SERIF_FAMILIES) {
      if (Arrays.asList(installed).contains(family)) {
        return family;
      }
    }
    return Font.SERIF;
  }

  static JLabel heading(String text, int size) {
    JLabel label = new JLabel(text);
    label.setForeground(INK);
    label.setFont(label.getFont().deriveFont(Font.BOLD, (float) size));
    return label;
  }

  static void primary(JButton button) {
    button.setBackground(INK);
    button.setForeground(Color.WHITE);
  }

  static JTextArea statusArea(int columns) {
    JTextArea area = new JTextArea(2, columns);
    area.setOpaque(false);
    area.setEditable(false);
    area.setFocusable(false);
    area.setLineWrap(true);
    area.setWrapStyleWord(true);
    return area;
  }
}
