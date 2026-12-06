package view;

import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import interface_adapter.text_zoom.TextZoomController;
import interface_adapter.text_zoom.TextZoomState;
import interface_adapter.text_zoom.TextZoomViewModel;

/** Window-wide text zoom with shared keyboard and button actions. */
public final class TextZoom extends JPanel {
  private final JFrame frame;
  private final ComponentFontScaler scaler = new ComponentFontScaler();
  private final JLabel percentage = new JLabel();
  private int currentPercent = 100;
  private final javax.swing.Timer zoomUpdate = new javax.swing.Timer(32, event -> applyZoom());
  private Action smaller;
  private Action larger;

  public TextZoom(JFrame frame, TextZoomController commands, TextZoomViewModel model) {
    super(new FlowLayout(FlowLayout.TRAILING));
    this.frame = frame;
    zoomUpdate.setRepeats(false);
    bindControls(commands);
    model.addPropertyChangeListener(event -> display(model.getState()));
    frame.getRootPane().putClientProperty(TextZoom.class, this);
  }

  private void bindControls(TextZoomController commands) {
    smaller = action("-", commands::zoomOut);
    larger = action("+", commands::zoomIn);
    add(new JLabel("Zoom"));
    add(new JButton(smaller));
    add(percentage);
    add(new JButton(larger));
    smaller.putValue(Action.SHORT_DESCRIPTION, "Zoom out");
    larger.putValue(Action.SHORT_DESCRIPTION, "Zoom in");
    bindShortcuts(frame.getRootPane());
  }

  private void bindShortcuts(JComponent root) {
    int menu = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
    bind(root, larger, KeyEvent.VK_EQUALS, menu);
    bind(root, larger, KeyEvent.VK_EQUALS, menu | KeyEvent.SHIFT_DOWN_MASK);
    bind(root, larger, KeyEvent.VK_PLUS, menu);
    bind(root, larger, KeyEvent.VK_ADD, menu);
    bind(root, smaller, KeyEvent.VK_MINUS, menu);
    bind(root, smaller, KeyEvent.VK_SUBTRACT, menu);

  }

  private void bind(JComponent root, Action action, int key, int modifiers) {

    root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
        .put(KeyStroke.getKeyStroke(key, modifiers), action);
    root.getActionMap().put(action, action);
  }

  private void display(TextZoomState state) {
    currentPercent = state.percent;
    percentage.setText(state.label);
    smaller.setEnabled(state.canZoomOut);
    larger.setEnabled(state.canZoomIn);
    zoomUpdate.restart();
  }

  private void applyZoom() {
    scaler.apply(frame.getContentPane(), currentPercent);
    for (java.awt.Window window : frame.getOwnedWindows()) {
      if (window instanceof javax.swing.JDialog && window.isVisible()) {
        javax.swing.JDialog dialog = (javax.swing.JDialog) window;
        if (dialog.getRootPane().getClientProperty(TextZoom.class) == this) {
          scaleDialog(dialog);
        }
      }
    }
    frame.getRootPane().revalidate();
    frame.repaint();
  }

  static void prepareFlashcardDialog(javax.swing.JDialog dialog) {
    if (dialog.getOwner() instanceof JFrame) {
      JFrame owner = (JFrame) dialog.getOwner();
      TextZoom zoom = (TextZoom) owner.getRootPane().getClientProperty(TextZoom.class);
      if (zoom != null) {
        dialog.getRootPane().putClientProperty(TextZoom.class, zoom);
        zoom.bindShortcuts(dialog.getRootPane());
        zoom.scaleDialog(dialog);
      }
    }
  }

  private void scaleDialog(javax.swing.JDialog dialog) {
    scaler.apply(dialog.getContentPane(), currentPercent);
    java.awt.Rectangle screen = dialog.getGraphicsConfiguration().getBounds();
    java.awt.Insets insets = Toolkit.getDefaultToolkit().getScreenInsets(dialog.getGraphicsConfiguration());
    dialog.setSize(Math.min(screen.width - insets.left - insets.right, Math.max(400, 500 * currentPercent / 100)),
        Math.min(screen.height - insets.top - insets.bottom, Math.max(320, 450 * currentPercent / 100)));
    dialog.setLocationRelativeTo(frame);
    dialog.validate();
    dialog.repaint();
  }

  private Action action(String name, Runnable command) {
    return new AbstractAction(name) {
      @Override public void actionPerformed(ActionEvent event) {
        command.run();
      }
    };
  }
}
