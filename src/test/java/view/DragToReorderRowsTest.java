package view;

import org.junit.Test;

import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class DragToReorderRowsTest {
  private JPanel rows;
  private DragToReorderRows drag;
  private final List<JLabel> handles = new ArrayList<>();
  private final List<int[]> drops = new ArrayList<>();

  private void setUpRows() {
    rows = new JPanel();
    rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
    drag = new DragToReorderRows(rows, (from, to) -> drops.add(new int[] {from, to}));
    for (String name : List.of("Biology", "Chemistry", "History", "Physics")) {
      final JLabel handle = new JLabel("☰");
      final JPanel row = new JPanel(new BorderLayout());
      row.setName(name);
      row.add(handle, BorderLayout.WEST);
      row.add(new JLabel(name), BorderLayout.CENTER);
      row.setPreferredSize(new Dimension(200, 20));
      row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
      rows.add(row);
      drag.attach(handle);
      handles.add(handle);
    }
    drag.getComponent().setSize(200, 80);
    layOut(drag.getComponent());
  }

  @Test public void draggingDownSlidesTheRowAndReportsTheDrop() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      setUpRows();
      final JLabel biology = handles.get(0);
      press(biology);
      dragTo(biology, 1);
      assertEquals(1, drag.getDraggedIndex());
      assertEquals(List.of("Chemistry", "Biology", "History", "Physics"), order());
      dragTo(biology, 3);
      assertEquals(List.of("Chemistry", "History", "Physics", "Biology"), order());
      release(biology);
      assertTrue(drops.isEmpty());          // reported once the row has glided into place
      drag.finishAnimations();
      assertEquals(-1, drag.getDraggedIndex());
      assertEquals(1, drops.size());
      assertEquals(0, drops.get(0)[0]);
      assertEquals(3, drops.get(0)[1]);
    });
  }

  @Test public void draggingUpReportsTheOriginalAndFinalPositions() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      setUpRows();
      final JLabel physics = handles.get(3);
      press(physics);
      dragTo(physics, 2);
      dragTo(physics, 0);
      release(physics);
      drag.finishAnimations();
      assertEquals(List.of("Physics", "Biology", "Chemistry", "History"), order());
      assertEquals(1, drops.size());
      assertEquals(3, drops.get(0)[0]);
      assertEquals(0, drops.get(0)[1]);
    });
  }

  @Test public void droppingInTheSamePlaceReportsNothing() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      setUpRows();
      final JLabel chemistry = handles.get(1);
      press(chemistry);
      dragTo(chemistry, 2);
      dragTo(chemistry, 1);
      release(chemistry);
      drag.finishAnimations();
      assertEquals(List.of("Biology", "Chemistry", "History", "Physics"), order());
      assertTrue(drops.isEmpty());
    });
  }

  @Test public void smallWobbleDuringAClickIsNotADrag() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      setUpRows();
      final JLabel history = handles.get(2);
      press(history);
      send(history, MouseEvent.MOUSE_DRAGGED, new Point(3, 12));
      assertEquals(-1, drag.getDraggedIndex());
      release(history);
      drag.finishAnimations();
      assertTrue(drops.isEmpty());
    });
  }

  @Test public void disabledHandleCannotBeDragged() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      setUpRows();
      final JLabel biology = handles.get(0);
      biology.setEnabled(false);
      press(biology);
      dragTo(biology, 2);
      release(biology);
      drag.finishAnimations();
      assertEquals(List.of("Biology", "Chemistry", "History", "Physics"), order());
      assertTrue(drops.isEmpty());
    });
  }

  @Test public void rowsCanBeDrawnWhileOneIsDragged() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      setUpRows();
      final JLabel biology = handles.get(0);
      press(biology);
      dragTo(biology, 2);
      final BufferedImage image = new BufferedImage(200, 80, BufferedImage.TYPE_INT_ARGB);
      final Graphics2D g = image.createGraphics();
      drag.getComponent().paint(g);
      g.dispose();
      release(biology);
      drag.finishAnimations();
      assertEquals(1, drops.size());
    });
  }

  /** Lays out a component and everything inside it, as showing it in a window would. */
  private static void layOut(Component component) {
    if (component instanceof java.awt.Container) {
      final java.awt.Container container = (java.awt.Container) component;
      container.doLayout();
      for (Component child : container.getComponents()) {
        layOut(child);
      }
    }
  }

    @Test public void draggingDrawsPicturesOfTheRowsNotTheLiveRows() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      // On a real screen Swing draws a live row at its real position, so a row drawn at a
      // sliding position showed another row's name. The drag must only draw pictures.
      final int[] livePaints = {0};
      rows = new JPanel();
      rows.setLayout(new BoxLayout(rows, BoxLayout.Y_AXIS));
      drag = new DragToReorderRows(rows, (from, to) -> drops.add(new int[] {from, to}));
      for (String name : List.of("Biology", "Chemistry", "History")) {
        final JLabel handle = new JLabel("\u2630");
        final JPanel row = new JPanel(new BorderLayout()) {
          @Override public void paint(java.awt.Graphics g) {
            livePaints[0]++;
            super.paint(g);
          }
        };
        row.setName(name);
        row.add(handle, BorderLayout.WEST);
        row.add(new JLabel(name), BorderLayout.CENTER);
        row.setPreferredSize(new Dimension(200, 20));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        rows.add(row);
        drag.attach(handle);
        handles.add(handle);
      }
      drag.getComponent().setSize(200, 60);
      layOut(drag.getComponent());
      final JLabel biology = handles.get(0);
      press(biology);
      dragTo(biology, 1);                   // pictures of the rows are taken here
      final int afterLift = livePaints[0];
      dragTo(biology, 2);
      final BufferedImage image = new BufferedImage(200, 60, BufferedImage.TYPE_INT_ARGB);
      final Graphics2D g = image.createGraphics();
      drag.getComponent().paint(g);
      g.dispose();
      assertEquals(afterLift, livePaints[0]);
      release(biology);
      drag.finishAnimations();
      assertEquals(List.of("Chemistry", "History", "Biology"), order());
    });
  }

  private List<String> order() {
    final List<String> names = new ArrayList<>();
    for (Component row : rows.getComponents()) {
      names.add(row.getName());
    }
    return names;
  }

  /** Presses the middle of a handle. */
  private void press(JLabel handle) {
    send(handle, MouseEvent.MOUSE_PRESSED, new Point(5, 10));
  }

  /** Drags a handle so the mouse is over the middle of a row, in the rows' current order. */
  private void dragTo(JLabel handle, int row) {
    final Point inRows = new Point(5, row * 20 + 10);
    send(handle, MouseEvent.MOUSE_DRAGGED, SwingUtilities.convertPoint(rows, inRows, handle));
  }

  private void release(JLabel handle) {
    send(handle, MouseEvent.MOUSE_RELEASED, new Point(5, 10));
  }

  private void send(JLabel handle, int id, Point point) {
    final MouseEvent event = new MouseEvent(handle, id, System.currentTimeMillis(),
        InputEvent.BUTTON1_DOWN_MASK, point.x, point.y, 1, false, MouseEvent.BUTTON1);
    for (java.awt.event.MouseListener listener : handle.getMouseListeners()) {
      if (id == MouseEvent.MOUSE_PRESSED) {
        listener.mousePressed(event);
      } else if (id == MouseEvent.MOUSE_RELEASED) {
        listener.mouseReleased(event);
      }
    }
    if (id == MouseEvent.MOUSE_DRAGGED) {
      for (java.awt.event.MouseMotionListener listener : handle.getMouseMotionListeners()) {
        listener.mouseDragged(event);
      }
    }
  }
}
