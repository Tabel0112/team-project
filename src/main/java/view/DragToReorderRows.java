package view;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

/**
 * Lets the user drag the rows of a panel, one component per row stacked top to
 * bottom, to new positions using a drag handle in each row. It animates the same way
 * as {@link DragToReorder}: the grabbed row lifts and follows the mouse, an empty slot
 * shows where it will land, the other rows slide out of its way, and on release it
 * glides into its slot before its original and final positions are reported.
 *
 * <p>Add {@link #getComponent()} to the window instead of the panel itself, so the
 * animation can be drawn over the panel.
 */
public final class DragToReorderRows {
  private final JPanel rows;
  private final BiConsumer<Integer, Integer> onDrop;
  private final JPanel layer;
  private final Timer timer = new Timer(DragPainter.FRAME_MILLIS, e -> animate());
  private final List<Double> offsets = new ArrayList<>();   // how far each row still has to slide
  private Point pressPoint;
  private JComponent pressedHandle;
  private int fromIndex = -1;
  private int draggedIndex = -1;
  private int grabOffset;
  private int contentX;
  private double ghostY;
  private boolean settling;
  private BufferedImage ghost;
  private int ghostWidth;
  private int ghostHeight;
  // Pictures of every row, taken when the drag starts. The animation draws these instead
  // of the live rows: Swing paints a live row through its own screen buffer at the row's
  // real position, so a row drawn at a sliding position would show another row's name.
  private final Map<Component, BufferedImage> rowPictures = new IdentityHashMap<>();

  /**
   * Makes the rows of a panel draggable by their handles.
   *
   * @param rows   the panel whose child components are the rows, top to bottom
   * @param onDrop called with a row's original and new positions, starting at 0,
   *               when it is dropped somewhere new
   */
  public DragToReorderRows(JPanel rows, BiConsumer<Integer, Integer> onDrop) {
    this.rows = rows;
    this.onDrop = onDrop;
    layer = new StretchToViewport(rows) {
      @Override protected void paintChildren(Graphics graphics) {
        if (isAnimating()) {
          paintRows(graphics);
        } else {
          super.paintChildren(graphics);
        }
      }
    };
  }

  /**
   * Returns the component to show in place of the panel. It shows the panel and draws
   * the dragged row over it.
   *
   * @return the panel wrapped so the drag can be drawn over it
   */
  public JComponent getComponent() { return layer; }

  /**
   * Lets the user drag the row containing a handle by pressing on the handle.
   * Call this for each row's handle after the row is added to the panel.
   *
   * @param handle the part of a row the user grabs to drag it
   */
  public void attach(JComponent handle) {
    final MouseAdapter drag = new MouseAdapter() {
      @Override public void mousePressed(MouseEvent e) { press(handle, e); }
      @Override public void mouseDragged(MouseEvent e) { dragTo(handle, e); }
      @Override public void mouseReleased(MouseEvent e) { release(); }
    };
    handle.addMouseListener(drag);
    handle.addMouseMotionListener(drag);
  }

  /**
   * Returns the position of the row being dragged.
   *
   * @return the dragged row's current position, or -1 when nothing is being dragged
   */
  public int getDraggedIndex() { return draggedIndex; }

  /** Finishes any running animation straight away. Used by tests. */
  void finishAnimations() {
    if (settling) {
      finishDrop();
    }
    offsets.clear();
    rowPictures.clear();
    timer.stop();
  }

  private void press(JComponent handle, MouseEvent e) {
    if (settling || !handle.isEnabled() || !SwingUtilities.isLeftMouseButton(e)) {
      return;
    }
    final int index = rowIndexOf(handle);
    if (index >= 0) {
      fromIndex = index;
      pressedHandle = handle;
      pressPoint = SwingUtilities.convertPoint(handle, e.getPoint(), rows);
    }
  }

  private void dragTo(JComponent handle, MouseEvent e) {
    if (fromIndex < 0 || settling || handle != pressedHandle) {
      return;
    }
    final Point point = SwingUtilities.convertPoint(handle, e.getPoint(), rows);
    if (draggedIndex < 0) {
      if (pressPoint.distance(point) < DragPainter.DRAG_THRESHOLD) {
        return;   // a small wobble during a click is not a drag
      }
      lift();
    }
    final Rectangle slot = rows.getComponent(draggedIndex).getBounds();
    ghostY = Math.max(0, Math.min(point.y - grabOffset, rows.getHeight() - slot.height));
    final int target = rowIndexAt((int) Math.round(ghostY) + slot.height / 2);
    if (target != draggedIndex) {
      moveSlot(target, slot.height);
    }
    layer.repaint();
  }

  private void release() {
    if (draggedIndex < 0) {
      fromIndex = -1;
      pressPoint = null;
      pressedHandle = null;
      return;
    }
    if (!settling) {
      settling = true;            // the row glides into its slot, then the drop is reported
      timer.start();
    }
  }

  /** Picks up the pressed row: takes a picture of it to drag and leaves a slot behind. */
  private void lift() {
    draggedIndex = fromIndex;
    final Component row = rows.getComponent(fromIndex);
    final Rectangle bounds = row.getBounds();
    grabOffset = pressPoint.y - bounds.y;
    ghostY = bounds.y;
    contentX = contentStart(row, pressedHandle);
    rowPictures.clear();
    for (Component each : rows.getComponents()) {
      rowPictures.put(each, picture(each, 0, each.getWidth(), false));
    }
    ghostWidth = Math.max(1, row.getWidth() - contentX - 8);
    ghostHeight = Math.max(1, row.getHeight());
    ghost = picture(row, contentX + 4, ghostWidth, true);
    offsets.clear();
    offsets.addAll(Collections.nCopies(rows.getComponentCount(), 0.0));
    timer.start();
  }

  /**
   * Moves the empty slot to a new position. The rows it passes start where they were
   * drawn and slide one place towards where the slot used to be.
   */
  private void moveSlot(int target, int rowHeight) {
    timer.start();
    final int step = target > draggedIndex ? 1 : -1;
    for (int i = draggedIndex + step; i != target + step; i += step) {
      offsets.set(i, offsets.get(i) + step * rowHeight);
    }
    // Reordering without removing keeps the grabbed handle receiving mouse events.
    rows.setComponentZOrder(rows.getComponent(draggedIndex), target);
    offsets.add(target, offsets.remove(draggedIndex));
    draggedIndex = target;
    rows.invalidate();
    rows.doLayout();
    rows.scrollRectToVisible(rows.getComponent(target).getBounds());
  }

  /** Moves every sliding row, and the settling row, a step closer to its place. */
  private void animate() {
    boolean moving = false;
    for (int i = 0; i < offsets.size(); i++) {
      offsets.set(i, DragPainter.ease(offsets.get(i)));
      moving |= offsets.get(i) != 0.0;
    }
    if (settling) {
      final double slotY = rows.getComponent(draggedIndex).getY();
      ghostY += (slotY - ghostY) * DragPainter.EASING;
      if (Math.abs(slotY - ghostY) < 0.5) {
        finishDrop();
      } else {
        moving = true;
      }
    }
    if (!moving) {
      timer.stop();
    }
    layer.repaint();
  }

  /** Puts the dragged row down and reports where it moved. */
  private void finishDrop() {
    final int from = fromIndex;
    final int to = draggedIndex;
    fromIndex = -1;
    draggedIndex = -1;
    pressPoint = null;
    pressedHandle = null;
    contentX = 0;
    ghost = null;
    settling = false;
    offsets.clear();
    rowPictures.clear();
    layer.repaint();
    if (to != from) {
      onDrop.accept(from, to);
    }
  }

  private boolean isAnimating() {
    if (draggedIndex >= 0) {
      return true;
    }
    for (double offset : offsets) {
      if (offset != 0.0) {
        return true;
      }
    }
    return false;
  }

  /** Draws the rows at their sliding positions, the empty slot, and the dragged row. */
  private void paintRows(Graphics graphics) {
    final Graphics2D g = (Graphics2D) graphics.create();
    g.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION,
        java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
    g.setColor(rows.getBackground());
    g.fillRect(0, 0, rows.getWidth(), rows.getHeight());
    for (int i = 0; i < rows.getComponentCount(); i++) {
      final Component row = rows.getComponent(i);
      final Rectangle b = row.getBounds();
      final int y = b.y + (int) Math.round(i < offsets.size() ? offsets.get(i) : 0.0);
      if (!g.hitClip(b.x, y, b.width, b.height)) { continue; }
      if (i == draggedIndex) {
        DragPainter.paintSlot(g, b.x + contentX, y, b.width - contentX, b.height);
      } else {
        final BufferedImage picture = rowPictures.get(row);
        if (picture != null) {
          g.drawImage(picture, b.x, y, b.width, b.height, null);
        }
      }
    }
    if (ghost != null) {
      DragPainter.paintLifted(g, ghost, contentX + 4, (int) Math.round(ghostY), ghostWidth,
          ghostHeight);
    }
    g.dispose();
  }

  /**
   * Takes a picture of part of a row, starting {@code fromX} points in and {@code width}
   * points wide, at the screen's resolution so it stays sharp on high-resolution screens.
   * It must be taken outside of painting, when Swing draws the row straight into the picture.
   */
  private static BufferedImage picture(Component row, int fromX, int width, boolean rounded) {
    final double scale = DragPainter.screenScale(row);
    final int height = Math.max(1, row.getHeight());
    final BufferedImage image = new BufferedImage((int) Math.ceil(Math.max(1, width) * scale),
        (int) Math.ceil(height * scale), BufferedImage.TYPE_INT_ARGB);
    final Graphics2D g = rounded ? DragPainter.roundedCanvas(image) : image.createGraphics();
    g.scale(scale, scale);
    g.translate(-fromX, 0);
    row.paint(g);
    g.dispose();
    return image;
  }

  /** Returns the horizontal point after the handle within its row. */
  private static int contentStart(Component row, Component handle) {
    final Point handleOrigin = SwingUtilities.convertPoint(handle, 0, 0, row);
    return Math.max(0, Math.min(row.getWidth(), handleOrigin.x + handle.getWidth()));
  }

  /** Returns the position of the row containing a component, or -1 if it is in none. */
  private int rowIndexOf(Component component) {
    Component row = component;
    while (row != null && row.getParent() != rows) {
      row = row.getParent();
    }
    if (row == null) {
      return -1;
    }
    for (int i = 0; i < rows.getComponentCount(); i++) {
      if (rows.getComponent(i) == row) {
        return i;
      }
    }
    return -1;
  }

  /**
   * Holds the rows so that, inside a scroll pane, they still stretch to fill its width
   * and height the way a plain panel does. Scrolling steps are the same as a plain panel's.
   */
  private static class StretchToViewport extends JPanel implements Scrollable {
    StretchToViewport(JPanel rows) {
      super(new BorderLayout());
      setOpaque(true);
      setBackground(rows.getBackground());
      add(rows, BorderLayout.CENTER);
    }

    @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    @Override public int getScrollableUnitIncrement(Rectangle r, int orientation, int direction) {
      return 1;
    }
    @Override public int getScrollableBlockIncrement(Rectangle r, int orientation, int direction) {
      return orientation == javax.swing.SwingConstants.VERTICAL ? r.height : r.width;
    }
    @Override public boolean getScrollableTracksViewportWidth() {
      final JViewport viewport = viewport();
      return viewport != null && viewport.getWidth() > getPreferredSize().width;
    }
    @Override public boolean getScrollableTracksViewportHeight() {
      final JViewport viewport = viewport();
      return viewport != null && viewport.getHeight() > getPreferredSize().height;
    }

    private JViewport viewport() {
      return (JViewport) SwingUtilities.getAncestorOfClass(JViewport.class, this);
    }
  }

  /** Returns the row at a height in the panel, clamped to the first and last rows. */
  private int rowIndexAt(int y) {
    final int count = rows.getComponentCount();
    for (int i = 0; i < count; i++) {
      final Component row = rows.getComponent(i);
      if (y < row.getY() + row.getHeight()) {
        return i;
      }
    }
    return count - 1;
  }
}
