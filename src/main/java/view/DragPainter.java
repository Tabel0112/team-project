package view;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * Draws the parts of a drag-to-reorder animation that every draggable list shares:
 * the empty slot where the dragged row will land, and the dragged row itself, lifted
 * off the list with a shadow.
 */
final class DragPainter {
  /** How far each animation frame moves a row towards its place, as a share of the distance. */
  static final double EASING = 0.35;
  /** How far the mouse must move before a press becomes a drag, in pixels. */
  static final int DRAG_THRESHOLD = 4;
  /** Time between animation frames, in milliseconds. */
  static final int FRAME_MILLIS = 15;

  private static final Color SLOT_COLOR = new Color(225, 236, 255);
  private static final Color OUTLINE = new Color(120, 160, 230);
  private static final Color SHADOW = new Color(0, 0, 0, 45);
  private static final int ARC = 10;

  private DragPainter() { }

  /** Draws the empty, dashed slot a dragged row will land in. */
  static void paintSlot(Graphics2D g, int x, int y, int width, int height) {
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setColor(SLOT_COLOR);
    g.fillRoundRect(x + 3, y + 2, width - 6, height - 4, ARC, ARC);
    g.setColor(OUTLINE);
    g.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND,
        1f, new float[] {5f, 4f}, 0f));
    g.drawRoundRect(x + 3, y + 2, width - 7, height - 5, ARC, ARC);
  }

  /** Draws a picture of the dragged row, lifted slightly off the list with a shadow. */
  static void paintLifted(Graphics2D g, BufferedImage picture, int x, int y) {
    paintLifted(g, picture, x, y, picture.getWidth(), picture.getHeight());
  }

  /**
   * Draws a picture of the dragged row, lifted slightly off the list with a shadow,
   * scaled to a size on screen. Used for pictures taken at a high-resolution screen's scale.
   */
  static void paintLifted(Graphics2D g, BufferedImage picture, int x, int y, int width,
                          int height) {
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
        RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    final int top = y - 2;
    g.setColor(SHADOW);
    g.fillRoundRect(x + 3, top + 5, width, height, ARC, ARC);
    g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.95f));
    g.drawImage(picture, x, top, width, height, null);
    g.setComposite(AlphaComposite.SrcOver);
    g.setStroke(new BasicStroke(1.5f));
    g.setColor(OUTLINE);
    g.drawRoundRect(x, top, width - 1, height - 1, ARC, ARC);
  }

  /**
   * Returns how many image pixels make up one point on the screen showing a component,
   * such as 2 on a Retina display, so pictures of it stay sharp.
   */
  static double screenScale(java.awt.Component component) {
    final java.awt.GraphicsConfiguration screen = component.getGraphicsConfiguration();
    return screen == null ? 1.0 : Math.max(1.0, screen.getDefaultTransform().getScaleX());
  }

  /** Returns a blank picture with rounded corners clipped, ready to draw a row into. */
  static Graphics2D roundedCanvas(BufferedImage image) {
    final Graphics2D g = image.createGraphics();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setClip(new java.awt.geom.RoundRectangle2D.Float(0, 0, image.getWidth(),
        image.getHeight(), ARC, ARC));
    return g;
  }

  /** Moves a sliding offset one frame closer to zero; returns 0 once it is close enough. */
  static double ease(double offset) {
    final double next = offset * (1 - EASING);
    return Math.abs(next) < 0.5 ? 0.0 : next;
  }
}
