package use_case.edit_study_set;

public interface RenameStudySetStore extends StudySetListing {
  void rename(String userId, String studySetId, String newName);
}
