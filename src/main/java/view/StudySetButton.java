package view;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JButton;

/** A bordered study-set action with a lightweight background for wide rows. */
final class StudySetButton extends JButton {
  private static final Color OUTLINE = new Color(126, 157, 153);
  private static final Color DISABLED_OUTLINE = new Color(177, 190, 188);
  private static final Color HIGHLIGHT = new Color(255, 255, 255, 160);

  StudySetButton(String name) {
    super(name);
    setContentAreaFilled(false);
    setRolloverEnabled(true);
  }

  @Override protected void paintComponent(Graphics graphics) {
    Graphics2D g = (Graphics2D) graphics.create();
    try {
      g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      boolean pressed = isEnabled() && getModel().isArmed() && getModel().isPressed();
      boolean hovered = isEnabled() && getModel().isRollover();
      Color fill = getBackground();
      if (pressed) {
        fill = fill.darker();
      } else if (hovered) {
        fill = fill.brighter();
      }

      int width = getWidth() - 5;
      int height = getHeight() - 5;
      g.setColor(fill);
      g.fillRoundRect(2, 2, width, height, 8, 8);
      g.setColor(isEnabled() ? OUTLINE : DISABLED_OUTLINE);
      g.drawRoundRect(2, 2, width, height, 8, 8);
      if (isEnabled() && !pressed) {
        g.setColor(HIGHLIGHT);
        g.drawLine(7, 3, getWidth() - 8, 3);
      }
      if (isFocusOwner() && isFocusPainted()) {
        g.setColor(StudyStyle.TEAL);
        g.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
      }
    } finally {
      g.dispose();
    }
    super.paintComponent(graphics);
  }
}
