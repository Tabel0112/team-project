package use_case.save_study_set;

import use_case.cloud.SaveRequest;
import use_case.cloud.CloudException;

public interface SingleSetChanges {
  SaveRequest pendingOrCapture(String userId, String setId) throws CloudException;
  void acknowledge(SaveRequest request, long revision);
  boolean isDirty(String userId, String setId);
}
