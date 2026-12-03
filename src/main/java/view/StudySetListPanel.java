package view;


import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Rectangle;
import javax.swing.JComponent;
import javax.swing.JPanel;

/** Single-line rows share geometry; only rows about to be painted need zoomed controls. */
final class StudySetListPanel extends JPanel {
  private static final String ROW_SCALE = "study.row.scale";
  private ComponentFontScaler scaler;
  private int percent;

  StudySetListPanel() {
    super(null);
  }

  void applyZoom(ComponentFontScaler newScaler, int newPercent) {
    scaler = newScaler;
    percent = newPercent;
    if (getComponentCount() > 0) {
      scaleRow(0);
      scaleVisible(getVisibleRect());
    }
    revalidate();
    repaint();
  }

  private void scaleRow(int index) {
    JComponent row = (JComponent) getComponent(index);
    if (scaler != null && !Integer.valueOf(percent).equals(row.getClientProperty(ROW_SCALE))) {
      row.putClientProperty(ROW_SCALE, percent);
      scaler.scaleTree(row);
      row.doLayout();
    }
  }

  private Dimension rowSize() {
    if (getComponentCount() == 0) {
      return new Dimension();
    }
    scaleRow(0);
    return getComponent(0).getPreferredSize();
  }

  @Override public Dimension getPreferredSize() {
    Dimension row = rowSize();
    return new Dimension(row.width, row.height * getComponentCount());
  }

  @Override public void doLayout() {
    int height = rowSize().height;
    for (int index = 0; index < getComponentCount(); index++) {
      getComponent(index).setBounds(0, index * height, getWidth(), height);
    }
  }

  private void scaleVisible(Rectangle clip) {
    int height = rowSize().height;
    if (height <= 0 || clip.isEmpty()) {
      return;
    }
    int end = Math.min(getComponentCount(), (clip.y + clip.height - 1) / height + 1);
    for (int index = Math.max(0, clip.y / height); index < end; index++) {
      scaleRow(index);
    }
  }

  @Override protected void paintChildren(Graphics graphics) {
    Rectangle clip = graphics.getClipBounds();
    scaleVisible(clip == null ? getVisibleRect() : clip);
    super.paintChildren(graphics);
  }
}
