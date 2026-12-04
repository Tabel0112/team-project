package view;

import java.awt.Dimension;
import javax.swing.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class ZoomLayoutTest {
  @Test
  public void zoomScalesOnlyVisibleRowsIncludingAfterScrolling() throws Exception {

    SwingUtilities.invokeAndWait(() -> {
      StudySetListPanel rows = new StudySetListPanel();

      rows.setSize(300, 20000);
      JViewport viewport = new JViewport();
      viewport.setSize(300, 100);
      viewport.setView(rows);
      for (int index = 0; index < 500; index++) {
        JButton button = new JButton("Study set " + index);
        button.setBounds(0, index * 40, 300, 40);
        rows.add(button);
      }
      JButton first = (JButton) rows.getComponent(0);
      JButton last = (JButton) rows.getComponent(499);
      float original = last.getFont().getSize2D();
      ComponentFontScaler scaler = new ComponentFontScaler();
      scaler.apply(rows, 200);
      assertEquals(original * 2, first.getFont().getSize2D(), 0);
      assertEquals(original, last.getFont().getSize2D(), 0);
      scaler.apply(rows, 150);
      assertEquals(original * 1.5f, first.getFont().getSize2D(), 0);
      rows.setSize(300, rows.getPreferredSize().height);
      rows.doLayout();
      assertEquals(original, last.getFont().getSize2D(), 0);
      java.awt.image.BufferedImage image = new java.awt.image.BufferedImage(300, 100, 2);
      java.awt.Graphics g = image.getGraphics();
      g.translate(0, -last.getY());
      g.setClip(0, last.getY(), 300, 100);
      rows.paint(g);
      g.dispose();
      assertEquals(original * 1.5f, last.getFont().getSize2D(), 0);
      assertEquals(original, rows.getComponent(250).getFont().getSize2D(), 0);
    });
  }
  @Test
  public void studySetScrollSpeedFollowsZoomInBothDirections() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      StudySetScrollPane pane = new StudySetScrollPane(new JPanel());
      JScrollBar bar = pane.getVerticalScrollBar();
      int initial = bar.getUnitIncrement(1);
      ComponentFontScaler scaler = new ComponentFontScaler();
      scaler.apply(pane, 200);
      assertTrue(bar.getUnitIncrement(1) > initial);
      assertEquals(bar.getUnitIncrement(1), bar.getUnitIncrement(-1));
      scaler.apply(pane, 100);
      assertEquals(initial, bar.getUnitIncrement(1));
    });
  }
  @Test
  public void practiceCardKeepsReadingSpaceAtDoubleZoomInShortWindow() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      PracticeStudySetView view = new PracticeStudySetView(
          new interface_adapter.practice_study_set.PracticeStudySetViewModel());
      new ComponentFontScaler().apply(view, 200);
      view.setSize(1100, 300);
      view.doLayout();
      JScrollPane scroll = (JScrollPane) view.getComponent(0);
      scroll.doLayout();
      scroll.getViewport().doLayout();
      JPanel page = (JPanel) scroll.getViewport().getView();
      page.doLayout();
      JPanel content = (JPanel) page.getComponent(0);
      content.doLayout();
      JPanel holder = (JPanel) ((java.awt.BorderLayout) content.getLayout())
          .getLayoutComponent(java.awt.BorderLayout.CENTER);
      holder.doLayout();
      assertTrue(holder.getComponent(0).getHeight() >= 320);
      assertTrue(scroll.getVerticalScrollBar().isVisible());
      assertFalse(scroll.getHorizontalScrollBar().isVisible());
    });
  }
  @Test
  public void scrollbarsFollowTheVisibleCardsMinimumOnEachAxis() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      ActiveCardLayout layout = new ActiveCardLayout();
      JPanel cards = new JPanel(layout);
      JPanel compact = new JPanel();
      compact.setMinimumSize(new Dimension(240, 180));
      compact.setPreferredSize(new Dimension(1000, 900));
      JPanel tall = new JPanel();
      tall.setMinimumSize(new Dimension(240, 700));
      cards.add(compact, "compact");
      cards.add(tall, "tall");
      PageScrollPane pane = new PageScrollPane(cards);
      pane.setSize(400, 300);
      pane.doLayout();
      assertFalse(pane.getVerticalScrollBar().isVisible());
      assertFalse(pane.getHorizontalScrollBar().isVisible());
      layout.show(cards, "tall");
      pane.doLayout();
      assertTrue(pane.getVerticalScrollBar().isVisible());
      assertFalse(pane.getHorizontalScrollBar().isVisible());
    });
  }
  @Test
  public void extraFlashcardsScrollInsideListAndKeepDetailsInPlace() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      ViewFlashcardsView view = new ViewFlashcardsView(
          new interface_adapter.view_flashcards.ViewFlashcardsViewModel(), new JPanel(),
          (item, index) -> { }, () -> "set");
      java.awt.BorderLayout layout = (java.awt.BorderLayout) view.getLayout();
      JScrollPane listScroll = (JScrollPane) layout.getLayoutComponent(java.awt.BorderLayout.CENTER);
      JLayer<?> layer = (JLayer<?>) listScroll.getViewport().getView();
      JList<?> list = (JList<?>) layer.getView();
      DefaultListModel<?> model = (DefaultListModel<?>) list.getModel();
      view.setSize(500, 450);
      view.doLayout();
      int detailsTop = layout.getLayoutComponent(java.awt.BorderLayout.SOUTH).getY();
      Dimension minimum = view.getMinimumSize();
      model.setSize(100);
      view.doLayout();
      listScroll.doLayout();
      assertTrue(listScroll.getVerticalScrollBar().isVisible());
      assertEquals(minimum.height, view.getMinimumSize().height);
      assertEquals(detailsTop, layout.getLayoutComponent(java.awt.BorderLayout.SOUTH).getY());
    });
  }
  @Test
  public void rendererKeepsListFontWhenMovedIntoDragPainterAtDoubleZoom() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      JList<String> list = new JList<>(new String[]{"First", "Second"});
      CellRendererPane dragPainter = new CellRendererPane();
      list.add(dragPainter);
      new ComponentFontScaler().apply(list, 200);
      DefaultListCellRenderer renderer = new DefaultListCellRenderer();
      renderer.getListCellRendererComponent(list, "First", 0, true, false);
      dragPainter.add(renderer);
      assertEquals(list.getFont(), renderer.getFont());
    });
  }

  @Test
  public void smallWindowCanScrollToBottomOfLargePage() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      JPanel page = new JPanel();
      page.setMinimumSize(new Dimension(800, 900));
      PageScrollPane scroll = new PageScrollPane(page);
      scroll.setSize(400, 300);
      scroll.doLayout();
      scroll.getViewport().doLayout();
      assertTrue(scroll.getVerticalScrollBar().isVisible());
      scroll.getVerticalScrollBar().setValue(900);
      assertEquals(900, scroll.getViewport().getViewRect().getMaxY(), 0);
    });
  }
}
