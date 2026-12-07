package use_case.text_zoom;

/** Receives the zoom result for presentation. */
public interface TextZoomOutputBoundary {
  void present(TextZoomOutputData result);
}
