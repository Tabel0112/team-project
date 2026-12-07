package interface_adapter.text_zoom;

import use_case.text_zoom.TextZoomOutputBoundary;
import use_case.text_zoom.TextZoomOutputData;

/** Formats the zoom percentage and updates the state of the zoom controls. */
public final class TextZoomPresenter implements TextZoomOutputBoundary {
  private final TextZoomViewModel model;

  public TextZoomPresenter(TextZoomViewModel model) {
    this.model = model;
  }

  @Override
  public void present(TextZoomOutputData result) {
    model.setState(new TextZoomState(result.percent, result.percent + "%",
        result.canZoomOut, result.canZoomIn));
  }
}
