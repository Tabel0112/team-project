package use_case.save_study_set;
/** The output boundary for saving one study set. */
public interface SaveStudySetOutputBoundary {
  void saved(SaveStudySetOutputData output);
  void failed(String message);
}
