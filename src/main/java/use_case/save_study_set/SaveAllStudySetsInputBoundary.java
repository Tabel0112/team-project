package use_case.save_study_set;

/** The input boundary for saving all of the user's study sets. */
public interface SaveAllStudySetsInputBoundary {
  void execute(String userId);
}
