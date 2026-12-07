package interface_adapter.text_zoom;

import use_case.text_zoom.TextZoomInputBoundary;
import use_case.text_zoom.TextZoomInputData;

public final class TextZoomController {
  private final TextZoomInputBoundary input;

  public TextZoomController(TextZoomInputBoundary input) {
    this.input = input;
  }

  public void showCurrentLevel() {
    input.execute(TextZoomInputData.SHOW_CURRENT);
  }

  public void zoomIn() {
    input.execute(TextZoomInputData.INCREASE);
  }

  public void zoomOut() {
    input.execute(TextZoomInputData.DECREASE);
  }
}
