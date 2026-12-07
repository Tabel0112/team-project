package data_access;

import entity.ZoomLevel;
import use_case.text_zoom.TextZoomDataAccessInterface;

/** One instance per application window. */
public final class InMemoryTextZoomDataAccessObject implements TextZoomDataAccessInterface {
  private ZoomLevel level = ZoomLevel.NORMAL;

  @Override
  public ZoomLevel getLevel() {
    return level;
  }

  @Override
  public void setLevel(ZoomLevel level) {
    this.level = level;
  }
}
