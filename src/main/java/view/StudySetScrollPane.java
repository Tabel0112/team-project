package view;

import java.awt.Component;
import java.awt.Dimension;
import javax.swing.JScrollPane;

/** Reserves readable space for the study-set list as the surrounding controls grow. */
final class StudySetScrollPane extends JScrollPane {
  StudySetScrollPane(Component rows) {
    super(rows);
    updateScrollSpeed();
    addPropertyChangeListener("font", event -> updateScrollSpeed());
  }

  private void updateScrollSpeed() {
    getVerticalScrollBar().setUnitIncrement(getFontMetrics(getFont()).getHeight());
  }

  @Override public Dimension getMinimumSize() {
    Dimension minimum = super.getMinimumSize();
    minimum.height = Math.max(minimum.height, 4 * getFontMetrics(getFont()).getHeight());
    return minimum;
  }
}
