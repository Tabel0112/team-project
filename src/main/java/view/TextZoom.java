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
import use_case.text_zoom.TextZoomInputBoundary;

/** Window-wide text zoom with shared keyboard and button actions. */
public final class TextZoom extends JPanel {
  private final JFrame frame;
  private final ComponentFontScaler scaler = new ComponentFontScaler();
  private final JLabel percentage = new JLabel();
  private Action smaller;
  private Action larger;

  public TextZoom(JFrame frame) {
    super(new FlowLayout(FlowLayout.TRAILING));
    this.frame = frame;
  }

  public void bindControls(TextZoomInputBoundary commands) {
    smaller = action("-", commands::zoomOut);
    larger = action("+", commands::zoomIn);
    add(new JLabel("Zoom"));
    add(new JButton(smaller));
    add(percentage);
    add(new JButton(larger));
    smaller.putValue(Action.SHORT_DESCRIPTION, "Zoom out");
    larger.putValue(Action.SHORT_DESCRIPTION, "Zoom in");
    int menu = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
    bind(larger, KeyEvent.VK_EQUALS, menu);
    bind(larger, KeyEvent.VK_EQUALS, menu | KeyEvent.SHIFT_DOWN_MASK);
    bind(larger, KeyEvent.VK_PLUS, menu);
    bind(larger, KeyEvent.VK_ADD, menu);
    bind(smaller, KeyEvent.VK_MINUS, menu);
    bind(smaller, KeyEvent.VK_SUBTRACT, menu);

  }

  private void bind(Action action, int key, int modifiers) {
    JComponent root = frame.getRootPane();
    root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
        .put(KeyStroke.getKeyStroke(key, modifiers), action);
    root.getActionMap().put(action, action);
  }

  public void display(int percent, boolean canZoomOut, boolean canZoomIn) {
    percentage.setText(percent + "%");
    smaller.setEnabled(canZoomOut);
    larger.setEnabled(canZoomIn);
    scaler.apply(frame.getContentPane(), percent);
    frame.validate();
    frame.repaint();
  }

  private Action action(String name, Runnable command) {
    return new AbstractAction(name) {
      @Override public void actionPerformed(ActionEvent event) {
        command.run();
      }
    };
  }
}
