package use_case.text_zoom;

import entity.ZoomLevel;

/** Applies the requested zoom action and reports the resulting level and available actions. */
public final class TextZoomInteractor implements TextZoomInputBoundary {
  private final TextZoomDataAccessInterface levels;
  private final TextZoomOutputBoundary output;

  public TextZoomInteractor(TextZoomDataAccessInterface levels, TextZoomOutputBoundary output) {
    this.levels = levels;
    this.output = output;
  }

  @Override
  public void execute(TextZoomInputData request) {
    ZoomLevel level = levels.getLevel();
    switch (request) {
      case INCREASE:
        level = level.larger();
        levels.setLevel(level);
        break;
      case DECREASE:
        level = level.smaller();
        levels.setLevel(level);
        break;
      case SHOW_CURRENT:
        break;
    }
    output.present(new TextZoomOutputData(level.percent(), level.smaller() != level,
        level.larger() != level));
  }
}
