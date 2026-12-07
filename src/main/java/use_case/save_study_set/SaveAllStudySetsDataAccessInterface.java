package use_case.save_study_set;

import use_case.cloud.CloudException;
import use_case.cloud.StudySetOrderRequest;

/** The storage operations for saving all study sets, including deleting ones removed locally. */
public interface SaveAllStudySetsDataAccessInterface extends SaveStudySetDataAccessInterface {
  void delete(String userId, String setId) throws CloudException;
  long saveOrder(StudySetOrderRequest request) throws CloudException;
}
