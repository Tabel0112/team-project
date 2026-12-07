package use_case.text_zoom;

/** Accepts requests to display or change the text zoom level. */
public interface TextZoomInputBoundary {
  void execute(TextZoomInputData request);
}
