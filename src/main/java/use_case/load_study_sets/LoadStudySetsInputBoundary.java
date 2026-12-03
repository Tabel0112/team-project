package use_case.load_study_sets;
/** The input boundary for listing, refreshing, and opening the user's saved study sets. */
public interface LoadStudySetsInputBoundary {
  void list(String userId);
  void refresh(String userId);
  void open(String userId, String setId);
}
