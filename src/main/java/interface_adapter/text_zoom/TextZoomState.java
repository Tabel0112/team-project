package interface_adapter.text_zoom;

/** Holds the displayed zoom level, its label, and the available zoom actions. */
public final class TextZoomState {
  public final int percent;
  public final String label;
  public final boolean canZoomOut;
  public final boolean canZoomIn;

  public TextZoomState(int percent, String label, boolean canZoomOut, boolean canZoomIn) {
    this.percent = percent;
    this.label = label;
    this.canZoomOut = canZoomOut;
    this.canZoomIn = canZoomIn;
  }
}
