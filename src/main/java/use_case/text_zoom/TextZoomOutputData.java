package use_case.text_zoom;

/** Contains the zoom percentage and whether further increases or decreases are available. */
public final class TextZoomOutputData {
  public final int percent;
  public final boolean canZoomOut;
  public final boolean canZoomIn;

  public TextZoomOutputData(int percent, boolean canZoomOut, boolean canZoomIn) {
    this.percent = percent;
    this.canZoomOut = canZoomOut;
    this.canZoomIn = canZoomIn;
  }
}
