package view;

import java.awt.Component;
import java.awt.Dimension;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Rectangle;

/** Fits the page to the viewport until the controls reach their minimum layout size. */
final class PageScrollPane extends JScrollPane {
  PageScrollPane(Component page) {
    super(new Page(page));
    setBorder(null);
  }

  private static final class Page extends JPanel implements Scrollable {
    Page(Component content) {
      super(new BorderLayout());
      add(content);
    }

    @Override public Dimension getPreferredSize() {
      return getMinimumSize();
    }

    @Override public Dimension getPreferredScrollableViewportSize() { return super.getPreferredSize(); }
    @Override public boolean getScrollableTracksViewportWidth() {
      return getParent().getWidth() >= getMinimumSize().width;
    }
    @Override public boolean getScrollableTracksViewportHeight() {
      return getParent().getHeight() >= getMinimumSize().height;
    }
    @Override public int getScrollableUnitIncrement(Rectangle visible, int axis, int direction) { return 24; }
    @Override public int getScrollableBlockIncrement(Rectangle visible, int axis, int direction) {
      return Math.max(24, (axis == javax.swing.SwingConstants.VERTICAL ? visible.height : visible.width) - 24);
    }
  }
}
