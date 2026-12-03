package view;

import java.awt.Component;
import java.awt.Container;
import java.awt.Font;
import java.awt.event.ContainerAdapter;
import java.awt.event.ContainerEvent;
import javax.swing.JComponent;

/** Applies a percentage to original Swing fonts, including newly added components. */
final class ComponentFontScaler {
  private static final String BASE_FONT = "study.zoom.baseFont";
  private int percent;
  private final ContainerAdapter additions = new ContainerAdapter() {
    @Override public void componentAdded(ContainerEvent event) {
      scaleTree(event.getChild());
    }
  };


  void apply(Container root, int newPercent) {
    percent = newPercent;
    scaleTree(root);
  }

  private void scaleTree(Component component) {
    if (component instanceof JComponent && component.getFont() != null) {
      JComponent widget = (JComponent) component;
      Font base = (Font) widget.getClientProperty(BASE_FONT);
      if (base == null) {
        base = widget.getFont();
        widget.putClientProperty(BASE_FONT, base);
      }
      widget.setFont(percent == 100 ? base
          : base.deriveFont(base.getSize2D() * percent / 100f));
    }
    if (component instanceof Container) {
      Container container = (Container) component;
      container.removeContainerListener(additions);
      container.addContainerListener(additions);
      for (Component child : container.getComponents()) {
        scaleTree(child);
      }
    }
  }
}

