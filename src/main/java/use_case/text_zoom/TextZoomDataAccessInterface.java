package use_case.text_zoom;

import entity.ZoomLevel;

/** Provides read and write access to the current zoom level. */
public interface TextZoomDataAccessInterface {
  ZoomLevel getLevel();
  void setLevel(ZoomLevel level);
}
