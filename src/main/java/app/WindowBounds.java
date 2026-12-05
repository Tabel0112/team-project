package app;

import java.awt.Frame;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/** Remembers the last normal bounds across native maximize and restore transitions. */
final class WindowBounds extends ComponentAdapter {
  private final JFrame frame;
  private final Timer remember;
  private Rectangle normal;

  private WindowBounds(JFrame frame) {
    this.frame = frame;
    normal = frame.getBounds();
    remember = new Timer(100, event -> {
      if (frame.getExtendedState() == Frame.NORMAL) {
        normal = frame.getBounds();
      }
    });
    remember.setRepeats(false);
  }

  static void install(JFrame frame) {
    WindowBounds bounds = new WindowBounds(frame);
    frame.addComponentListener(bounds);
    frame.addWindowStateListener(event -> {
      bounds.remember.stop();
      if ((event.getOldState() & Frame.MAXIMIZED_BOTH) != 0 && event.getNewState() == Frame.NORMAL) {
        Rectangle restore = new Rectangle(bounds.normal);
        SwingUtilities.invokeLater(() -> {
          if (frame.getExtendedState() == Frame.NORMAL) {
            frame.setBounds(restore);
          }
        });
      }
    });
  }

  @Override public void componentMoved(ComponentEvent event) { remember.restart(); }
  @Override public void componentResized(ComponentEvent event) { remember.restart(); }
}
