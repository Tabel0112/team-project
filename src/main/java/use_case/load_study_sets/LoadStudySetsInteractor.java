package use_case.load_study_sets;

import use_case.cloud.CloudException;
import use_case.cloud.SetSnapshot;

/** Loads complete working copies once; only confirmed Refresh discards local work. */
public final class LoadStudySetsInteractor implements LoadStudySetsInputBoundary {
  private final LoadStudySetsWorkspace local;
  private final LoadStudySetsDataAccessInterface cloud;
  private final LoadStudySetsOutputBoundary output;
  public LoadStudySetsInteractor(LoadStudySetsWorkspace local, LoadStudySetsDataAccessInterface cloud,
                                LoadStudySetsOutputBoundary output) {
    this.local = local; this.cloud = cloud; this.output = output;
  }
  @Override public void list(String userId) {
    try {
      requireUser(userId);
      // Same-account reauthentication must never overwrite edits or pending receipts.
      if (!local.hasWorkspace(userId)) {
        local.installWorkspace(userId, cloud.loadWorkspace(userId), false);
      }
      output.listed(local.summaries(userId));
    } catch (CloudException exception) { output.failed(exception.getMessage()); }
  }
  @Override public void open(String userId, String setId) {
    try {
      requireUser(userId);
      SetSnapshot snapshot = local.local(userId, setId);
      if (snapshot == null) {
        throw new CloudException("This study set is unavailable locally. "
            + "Return to the list or use Refresh to reload your saved sets.");
      }
      output.opened(snapshot);
    } catch (CloudException exception) { output.failed(exception.getMessage()); }
  }
  @Override public void refresh(String userId) {
    try {
      requireUser(userId);
      local.installWorkspace(userId, cloud.loadWorkspace(userId), true);
      output.refreshed(local.summaries(userId));
    } catch (CloudException exception) { output.failed(exception.getMessage()); }
  }
  private void requireUser(String userId) throws CloudException {
    if (userId == null || userId.isBlank()) { throw new CloudException("Log in to load your study sets."); }
  }
}
