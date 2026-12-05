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
  private final java.util.Set<Container> observed = java.util.Collections.newSetFromMap(
      new java.util.WeakHashMap<>());
  private final java.util.Map<Font, Font> fonts = new java.util.HashMap<>();
  private final java.awt.event.ComponentAdapter onShow = new java.awt.event.ComponentAdapter() {
    @Override public void componentShown(java.awt.event.ComponentEvent event) {
      Component component = event.getComponent();
      component.removeComponentListener(this);
      deferred.remove(component);
      scaleTree(component);
    }
  };
  private final java.util.Set<Component> deferred = java.util.Collections.newSetFromMap(
      new java.util.WeakHashMap<>());
  private int percent;
  private final ContainerAdapter additions = new ContainerAdapter() {
    @Override public void componentAdded(ContainerEvent event) {
      if (!(event.getContainer() instanceof StudySetListPanel)) {
        scaleTree(event.getChild());
      }
    }
  };


  void apply(Container root, int newPercent) {
    if (percent != newPercent) {

      fonts.clear();
      percent = newPercent;
    }
    scaleTree(root);
  }

  private int scaled(int pixels) {
    return Math.round(pixels * percent / 100f);
  }

  void scaleTree(Component component) {
    // Renderers already take their font from the list when each row is painted.
    if (component instanceof javax.swing.CellRendererPane) {
      return;
    }
    if (!component.isVisible()) {
      if (deferred.add(component)) {
        component.addComponentListener(onShow);
      }
      return;
    }
    if (component instanceof JComponent && component.getFont() != null) {
      JComponent widget = (JComponent) component;
      Font base = (Font) widget.getClientProperty(BASE_FONT);
      if (base == null) {
        base = widget.getFont();
        widget.putClientProperty(BASE_FONT, base);
      }
      if (widget instanceof javax.swing.JButton) {
        javax.swing.JButton button = (javax.swing.JButton) widget;
        java.awt.Insets margin = (java.awt.Insets) button.getClientProperty("study.zoom.margin");
        if (margin == null) {
          margin = button.getMargin();
          button.putClientProperty("study.zoom.margin", margin);
        }
        if (margin != null) {
          button.setMargin(new java.awt.Insets(
              scaled(Math.max(5, margin.top)), scaled(Math.max(8, margin.left)),
              scaled(Math.max(5, margin.bottom)), scaled(Math.max(8, margin.right))));
        }
      }
      Font target = percent == 100 ? base
          : fonts.computeIfAbsent(base, font -> font.deriveFont(font.getSize2D() * percent / 100f));
      if (!target.equals(widget.getFont())) {
        widget.setFont(target);
      }
    }
    if (component instanceof Container) {
      Container container = (Container) component;
      if (observed.add(container)) {
        container.addContainerListener(additions);
      }
      if (container instanceof StudySetListPanel) {
        ((StudySetListPanel) container).applyZoom(this, percent);
        return;
      }
      for (Component child : container.getComponents()) {
        scaleTree(child);
      }
    }
  }

}
