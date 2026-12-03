package use_case.edit_study_set;

public interface DeleteStudySetStore extends StudySetListing {
  void delete(String userId, String studySetId);
}
