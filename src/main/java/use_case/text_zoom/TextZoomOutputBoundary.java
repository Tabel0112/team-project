package use_case.text_zoom;

/** Publishes the selected size and available adjustments. */
public interface TextZoomOutputBoundary {
  void present(int percent, boolean canZoomOut, boolean canZoomIn);
}
