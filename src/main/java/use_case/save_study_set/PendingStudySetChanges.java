package use_case.save_study_set;

import java.util.List;
import use_case.cloud.SaveRequest;

public interface PendingStudySetChanges extends SingleSetChanges {
  boolean hasUnsaved(String userId);
  List<String> dirtySetIds(String userId);
  List<String> pendingDeletions(String userId);
  SaveRequest pendingCreationForDeletion(String userId, String setId);
  void acknowledgeCreationForDeletion(SaveRequest request);
  void acknowledgeDeletion(String userId, String setId);
}
