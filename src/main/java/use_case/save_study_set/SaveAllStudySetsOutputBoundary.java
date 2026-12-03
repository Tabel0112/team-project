package use_case.save_study_set;

/** The output boundary for saving all of the user's study sets. */
public interface SaveAllStudySetsOutputBoundary {
  void savedAll(SaveAllStudySetsOutputData output);
  void failed(String message);
}
