package view;

import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;

/** Only the displayed screen determines whether its workspace needs scrolling. */
public final class ActiveCardLayout extends CardLayout {
  @Override public Dimension minimumLayoutSize(Container parent) {
    for (Component card : parent.getComponents()) {
      if (card.isVisible()) {
        Insets insets = parent.getInsets();
        Dimension minimum = card.getMinimumSize();
        return new Dimension(minimum.width + insets.left + insets.right,
            minimum.height + insets.top + insets.bottom);
      }
    }
    return super.minimumLayoutSize(parent);
  }
}
