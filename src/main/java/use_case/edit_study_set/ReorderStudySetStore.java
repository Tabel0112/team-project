package use_case.edit_study_set;

public interface ReorderStudySetStore extends StudySetListing {
  void move(String userId, String studySetId, int newIndex);
}
