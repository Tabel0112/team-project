package view;

import org.junit.Test;

import javax.swing.DefaultListModel;
import javax.swing.JList;
import javax.swing.SwingUtilities;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.InputEvent;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class DragToReorderTest {
  private DefaultListModel<String> model;
  private JList<String> list;
  private DragToReorder<String> drag;
  private final List<int[]> drops = new ArrayList<>();

  private void setUpList() {
    model = new DefaultListModel<>();
    for (String question : List.of("Q1", "Q2", "Q3", "Q4")) {
      model.addElement(question);
    }
    list = new JList<>(model);
    list.setFixedCellHeight(20);
    list.setSize(200, 80);
    drag = DragToReorder.install(list, model, (from, to) -> drops.add(new int[] {from, to}));
  }

  @Test public void draggingDownMovesTheRowLiveAndReportsTheDrop() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      setUpList();
      press(0);
      dragTo(1);
      assertEquals(1, drag.getDraggedIndex());
      assertEquals(List.of("Q2", "Q1", "Q3", "Q4"), rows());
      dragTo(3);
      assertEquals(List.of("Q2", "Q3", "Q4", "Q1"), rows());
      assertEquals(3, list.getSelectedIndex());
      release(3);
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
      setUpList();
      press(3);
      dragTo(2);
      dragTo(1);
      release(1);
      drag.finishAnimations();
      assertEquals(List.of("Q1", "Q4", "Q2", "Q3"), rows());
      assertEquals(1, drops.size());
      assertEquals(3, drops.get(0)[0]);
      assertEquals(1, drops.get(0)[1]);
    });
  }

  @Test public void droppingInTheSamePlaceReportsNothing() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      setUpList();
      press(1);
      dragTo(2);
      dragTo(1);
      release(1);
      drag.finishAnimations();
      assertEquals(List.of("Q1", "Q2", "Q3", "Q4"), rows());
      assertTrue(drops.isEmpty());
    });
  }

  @Test public void clickingWithoutDraggingReportsNothing() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      setUpList();
      press(2);
      release(2);
      assertEquals(List.of("Q1", "Q2", "Q3", "Q4"), rows());
      assertTrue(drops.isEmpty());
    });
  }

  @Test public void smallWobbleDuringAClickIsNotADrag() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      setUpList();
      press(0);
      send(MouseEvent.MOUSE_DRAGGED, list.getCellBounds(0, 0).x + 12,
          list.getCellBounds(0, 0).y + 12);
      assertEquals(-1, drag.getDraggedIndex());
      release(0);
      drag.finishAnimations();
      assertTrue(drops.isEmpty());
    });
  }

  @Test public void listCanBeDrawnWhileARowIsDragged() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      setUpList();
      drag.getComponent().setSize(200, 80);
      press(0);
      dragTo(2);
      final BufferedImage image = new BufferedImage(200, 80, BufferedImage.TYPE_INT_ARGB);
      final Graphics2D g = image.createGraphics();
      drag.getComponent().paint(g);
      g.dispose();
      assertEquals(2, drag.getDraggedIndex());
      release(2);
      drag.finishAnimations();
      assertEquals(1, drops.size());
    });
  }

  @Test public void disabledListCannotBeDragged() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      setUpList();
      list.setEnabled(false);
      press(0);
      dragTo(2);
      release(2);
      assertEquals(List.of("Q1", "Q2", "Q3", "Q4"), rows());
      assertTrue(drops.isEmpty());
    });
  }

  private List<String> rows() {
    final List<String> rows = new ArrayList<>();
    for (int i = 0; i < model.size(); i++) {
      rows.add(model.get(i));
    }
    return rows;
  }

  private void press(int row) { send(MouseEvent.MOUSE_PRESSED, row); }
  private void dragTo(int row) { send(MouseEvent.MOUSE_DRAGGED, row); }
  private void release(int row) { send(MouseEvent.MOUSE_RELEASED, row); }

  private void send(int id, int row) {
    final Rectangle cell = list.getCellBounds(row, row);
    send(id, cell.x + 10, cell.y + cell.height / 2);
  }

  private void send(int id, int x, int y) {
    final MouseEvent event = new MouseEvent(list, id, System.currentTimeMillis(),
        InputEvent.BUTTON1_DOWN_MASK, x, y, 1, false, MouseEvent.BUTTON1);
    if (id == MouseEvent.MOUSE_DRAGGED) {
      drag.mouseDragged(event);
    } else if (id == MouseEvent.MOUSE_PRESSED) {
      drag.mousePressed(event);
    } else {
      drag.mouseReleased(event);
    }
  }
}
