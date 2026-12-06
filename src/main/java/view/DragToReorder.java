package view;

import javax.swing.CellRendererPane;
import javax.swing.DefaultListModel;
import javax.swing.JComponent;
import javax.swing.JLayer;
import javax.swing.JList;
import javax.swing.ListCellRenderer;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.plaf.LayerUI;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiConsumer;

/**
 * Lets the user drag a row of a list to a new position. The grabbed row lifts off the
 * list and follows the mouse, an empty slot shows where it will land, and the other
 * rows slide out of its way. When it is let go, the row glides into its slot and its
 * original and final positions are reported.
 *
 * <p>Add {@link #getComponent()} to the window instead of the list itself, so the
 * animation can be drawn over the list.
 *
 * @param <T> the type of the list's rows
 */
public final class DragToReorder<T> extends MouseAdapter {
  private final JList<T> list;
  private final DefaultListModel<T> model;
  private final BiConsumer<Integer, Integer> onDrop;
  private final JLayer<JList<T>> layer;
  private final CellRendererPane rendererPane = new CellRendererPane();
  private final Timer timer = new Timer(DragPainter.FRAME_MILLIS, e -> animate());
  private final List<Double> offsets = new ArrayList<>();   // how far each row still has to slide
  private Point pressPoint;
  private int fromIndex = -1;
  private int draggedIndex = -1;
  private int grabOffset;
  private double ghostY;
  private boolean settling;
  private BufferedImage ghost;

  private DragToReorder(JList<T> list, DefaultListModel<T> model,
                        BiConsumer<Integer, Integer> onDrop) {
    this.list = list;
    this.model = model;
    this.onDrop = onDrop;
    list.add(rendererPane);
    layer = new JLayer<>(list, new LayerUI<JList<T>>() {
      @Override
      public void paint(Graphics g, JComponent c) {
        if (isAnimating()) {
          paintRows(g);
        } else {
          super.paint(g, c);
        }
      }
    });
  }

  /**
   * Makes the rows of a list draggable.
   *
   * @param list   the list to drag rows in
   * @param model  the list's model, which is changed while a row is dragged
   * @param onDrop called with a row's original and new positions, starting at 0,
   *               when it is dropped somewhere new
   * @param <T>    the type of the list's rows
   * @return the installed drag handler
   */
  public static <T> DragToReorder<T> install(JList<T> list, DefaultListModel<T> model,
                                             BiConsumer<Integer, Integer> onDrop) {
    final DragToReorder<T> drag = new DragToReorder<>(list, model, onDrop);
    list.addMouseListener(drag);
    list.addMouseMotionListener(drag);
    return drag;
  }

  /**
   * Returns the component to show in place of the list. It shows the list and draws
   * the dragged row over it.
   *
   * @return the list wrapped so the drag can be drawn over it
   */
  public JComponent getComponent() { return layer; }

  /**
   * Returns the position of the row being dragged.
   *
   * @return the dragged row's current position, or -1 when nothing is being dragged
   */
  public int getDraggedIndex() { return draggedIndex; }

  @Override
  public void mousePressed(MouseEvent e) {
    if (settling || !list.isEnabled() || !SwingUtilities.isLeftMouseButton(e)) {
      return;
    }
    final int index = list.locationToIndex(e.getPoint());
    final Rectangle bounds = index < 0 ? null : list.getCellBounds(index, index);
    if (bounds != null && bounds.contains(e.getPoint())) {
      fromIndex = index;
      pressPoint = e.getPoint();
    }
  }

  @Override
  public void mouseDragged(MouseEvent e) {
    if (fromIndex < 0 || settling) {
      return;
    }
    if (draggedIndex < 0) {
      if (pressPoint.distance(e.getPoint()) < DragPainter.DRAG_THRESHOLD) {
        return;   // a small wobble during a click is not a drag
      }
      lift();
    }
    final Rectangle slot = list.getCellBounds(draggedIndex, draggedIndex);
    ghostY = Math.max(0, Math.min(e.getY() - grabOffset, list.getHeight() - slot.height));
    final int target = list.locationToIndex(
        new Point(slot.x + 1, (int) Math.round(ghostY) + slot.height / 2));
    if (target >= 0 && target != draggedIndex) {
      moveSlot(target, slot.height);
    }
    layer.repaint();
  }

  @Override
  public void mouseReleased(MouseEvent e) {
    if (draggedIndex < 0) {
      fromIndex = -1;
      pressPoint = null;
      return;
    }
    if (!settling) {
      settling = true;            // the row glides into its slot, then the drop is reported
      list.setCursor(Cursor.getDefaultCursor());
      timer.start();
    }
  }

  /** Finishes any running animation straight away. Used by tests. */
  void finishAnimations() {
    if (settling) {
      finishDrop();
    }
    offsets.clear();
    timer.stop();
  }

  /** Picks up the pressed row: takes a picture of it to drag and leaves a slot behind. */
  private void lift() {
    draggedIndex = fromIndex;
    final Rectangle bounds = list.getCellBounds(fromIndex, fromIndex);
    grabOffset = pressPoint.y - bounds.y;
    ghostY = bounds.y;
    ghost = picture(fromIndex, bounds);
    offsets.clear();
    offsets.addAll(Collections.nCopies(model.size(), 0.0));
    list.setSelectedIndex(fromIndex);
    list.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
    timer.start();
  }

  /**
   * Moves the empty slot to a new position. The rows it passes start where they were
   * drawn and slide one place towards where the slot used to be.
   */
  private void moveSlot(int target, int rowHeight) {
    final int step = target > draggedIndex ? 1 : -1;
    for (int i = draggedIndex + step; i != target + step; i += step) {
      offsets.set(i, offsets.get(i) + step * rowHeight);
    }
    model.add(target, model.remove(draggedIndex));
    offsets.add(target, offsets.remove(draggedIndex));
    draggedIndex = target;
    list.setSelectedIndex(target);
    list.ensureIndexIsVisible(target);
  }

  /** Moves every sliding row, and the settling row, a step closer to its place. */
  private void animate() {
    boolean moving = false;
    for (int i = 0; i < offsets.size(); i++) {
      offsets.set(i, DragPainter.ease(offsets.get(i)));
      moving |= offsets.get(i) != 0.0;
    }
    if (settling) {
      final double slotY = list.getCellBounds(draggedIndex, draggedIndex).y;
      ghostY += (slotY - ghostY) * DragPainter.EASING;
      if (Math.abs(slotY - ghostY) < 0.5) {
        finishDrop();
      } else {
        moving = true;
      }
    }
    if (!moving && draggedIndex < 0) {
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
    ghost = null;
    settling = false;
    offsets.clear();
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
    g.setColor(list.getBackground());
    g.fillRect(0, 0, list.getWidth(), list.getHeight());
    final ListCellRenderer<? super T> renderer = list.getCellRenderer();
    for (int i = 0; i < model.size(); i++) {
      final Rectangle b = list.getCellBounds(i, i);
      if (b == null) {
        continue;
      }
      final int y = b.y + (int) Math.round(i < offsets.size() ? offsets.get(i) : 0.0);
      if (i == draggedIndex) {
        DragPainter.paintSlot(g, b.x, y, b.width, b.height);
      } else {
        final Component cell = renderer.getListCellRendererComponent(list, model.get(i), i,
            false, false);
        rendererPane.paintComponent(g, cell, list, b.x, y, b.width, b.height, true);
      }
    }
    if (ghost != null) {
      DragPainter.paintLifted(g, ghost, 4, (int) Math.round(ghostY));
    }
    g.dispose();
    rendererPane.removeAll();
  }

  /** Takes a picture of a row, drawn as selected, to drag around. */
  private BufferedImage picture(int index, Rectangle bounds) {
    final int width = Math.max(1, bounds.width - 8);
    final int height = Math.max(1, bounds.height);
    final BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    final Graphics2D g = DragPainter.roundedCanvas(image);
    final Component cell = list.getCellRenderer().getListCellRendererComponent(list,
        model.get(index), index, true, false);
    rendererPane.paintComponent(g, cell, list, 0, 0, width, height, true);
    g.dispose();
    rendererPane.removeAll();
    return image;
  }
}
