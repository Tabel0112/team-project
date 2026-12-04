package use_case.text_zoom;

/** Maintains the discrete zoom steps for one window. */
public final class TextZoomInteractor implements TextZoomInputBoundary {
  private static final int[] LEVELS = {50, 67, 75, 90, 100, 110, 125, 150, 175, 200};
  private final TextZoomOutputBoundary output;
  private int level = 4;

  public TextZoomInteractor(TextZoomOutputBoundary output) {
    this.output = output;
  }

  public void presentCurrentLevel() {
    output.present(LEVELS[level], level > 0, level < LEVELS.length - 1);
  }

  @Override
  public void zoomIn() {
    level = Math.min(level + 1, LEVELS.length - 1);
    presentCurrentLevel();
  }

  @Override
  public void zoomOut() {
    level = Math.max(level - 1, 0);
    presentCurrentLevel();
  }
}
