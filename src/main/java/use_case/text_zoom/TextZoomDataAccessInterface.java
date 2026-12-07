package use_case.text_zoom;

import entity.ZoomLevel;

public interface TextZoomDataAccessInterface {
  ZoomLevel getLevel();
  void setLevel(ZoomLevel level);
}
