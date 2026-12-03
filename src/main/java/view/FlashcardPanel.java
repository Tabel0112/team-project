package view;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * A clickable flashcard that shows one side at a time: the question or the answer.
 * The text is wrapped, centred and sized to fit whatever size the card is given.
 */
public class FlashcardPanel extends JPanel {
  private static final Color QUESTION_COLOR = new Color(255, 255, 255);
  private static final Color ANSWER_COLOR = new Color(226, 243, 236);
  private static final int MIN_FONT = 10;
  private static final int MAX_FONT = 56;

  private final float originalFontSize = getFont().getSize2D();

  private int scaled(int value) {
    return Math.round(value * getFont().getSize2D() / originalFontSize);
  }

  @Override public java.awt.Dimension getPreferredSize() {
    return new java.awt.Dimension(scaled(480), scaled(320));
  }

  @Override public java.awt.Dimension getMinimumSize() {
    return new java.awt.Dimension(scaled(240), scaled(160));
  }

  private int layoutWidth;
  private int layoutHeight;
  private Font layoutFont;
  private String layoutText;
  private Font bodyFont;
  private List<String> bodyLines;

  private String sideText = " ";
  private String text = " ";

  /**
   * Builds an empty card.
   *
   * @param onClick run when the user clicks anywhere on the card
   */
  public FlashcardPanel(Runnable onClick) {
    setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(new Color(181, 202, 196), 1, true),
        BorderFactory.createEmptyBorder(16, 24, 16, 24)));
    setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        onClick.run();
      }
    });
  }

  /**
   * Shows one side of a flashcard.
   *
   * @param text          the question or answer to show
   * @param answerShowing true to show it as the answer side, false as the question side
   */
  public void showSide(String text, boolean answerShowing) {
    this.sideText = answerShowing ? "ANSWER" : "QUESTION";
    this.text = text == null ? "" : text;
    setBackground(answerShowing ? ANSWER_COLOR : QUESTION_COLOR);
    repaint();
  }

  @Override
  protected void paintComponent(Graphics g) {
    super.paintComponent(g);
    final Graphics2D g2 = (Graphics2D) g.create();
    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
        RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

    final Insets in = getInsets();
    final int areaX = in.left;
    final int areaW = getWidth() - in.left - in.right;
    final int areaTop = in.top;
    final int areaH = getHeight() - in.top - in.bottom;
    if (areaW <= 0 || areaH <= 0) {
      g2.dispose();
      return;
    }

    // "QUESTION" / "ANSWER" label, centred at the top
    final int sideSize = scaled(18);
    g2.setFont(getFont().deriveFont(Font.BOLD, (float) sideSize));
    final FontMetrics sideMetrics = g2.getFontMetrics();
    g2.setColor(StudyStyle.TEAL);
    g2.drawString(sideText, areaX + (areaW - sideMetrics.stringWidth(sideText)) / 2,
        areaTop + sideMetrics.getAscent());
    final int sideHeight = sideMetrics.getHeight() + 8;

    // Largest font whose wrapped text fits in the remaining space
    final int textTop = areaTop + sideHeight;
    final int textAreaH = areaH - sideHeight;
    if (areaW != layoutWidth || textAreaH != layoutHeight
        || !getFont().equals(layoutFont) || !text.equals(layoutText)) {
      fitBody(g2, areaW, textAreaH);
    }
    g2.setFont(bodyFont);
    FontMetrics fm = g2.getFontMetrics();
    // Draw each line centred horizontally, the block centred vertically
    g2.setColor(getForeground());
    final int blockH = bodyLines.size() * fm.getHeight();
    int y = textTop + Math.max(0, (textAreaH - blockH) / 2) + fm.getAscent();
    for (String line : bodyLines) {
      g2.drawString(line, areaX + (areaW - fm.stringWidth(line)) / 2, y);
      y += fm.getHeight();
    }
    g2.dispose();
  }

  private void fitBody(Graphics2D g2, int areaW, int textAreaH) {
    int low = scaled(MIN_FONT);
    int high = scaled(MAX_FONT);
    while (low < high) {
      int candidate = (low + high + 1) / 2;
      FontMetrics metrics = g2.getFontMetrics(getFont().deriveFont(Font.PLAIN, (float) candidate));
      if (wrap(text, metrics, areaW).size() * metrics.getHeight() <= textAreaH) {
        low = candidate;
      } else {
        high = candidate - 1;
      }
    }
    bodyFont = getFont().deriveFont(Font.PLAIN, (float) low);
    FontMetrics fm = g2.getFontMetrics(bodyFont);
    bodyLines = wrap(text, fm, areaW);
    layoutWidth = areaW;
    layoutHeight = textAreaH;
    layoutFont = getFont();
    layoutText = text;
  }

  /** Greedy word wrap; words wider than the card are split by character. */
  private static List<String> wrap(String text, FontMetrics fm, int maxWidth) {
    final List<String> lines = new ArrayList<>();
    for (String paragraph : text.split("\n", -1)) {
      StringBuilder line = new StringBuilder();
      for (String word : paragraph.split(" ")) {
        String candidate = line.length() == 0 ? word : line + " " + word;
        if (fm.stringWidth(candidate) <= maxWidth) {
          line = new StringBuilder(candidate);
          continue;
        }
        if (line.length() > 0) {
          lines.add(line.toString());
          line = new StringBuilder();
        }
        // a single word too long for one line: break it up
        for (char c : word.toCharArray()) {
          if (line.length() > 0 && fm.stringWidth(line.toString() + c) > maxWidth) {
            lines.add(line.toString());
            line = new StringBuilder();
          }
          line.append(c);
        }
      }
      lines.add(line.toString());
    }
    return lines;
  }
}