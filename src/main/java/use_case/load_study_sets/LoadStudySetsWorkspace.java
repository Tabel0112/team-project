package use_case.load_study_sets;

import java.util.List;
import use_case.cloud.CloudException;
import use_case.cloud.SetSnapshot;
import use_case.cloud.SetSummary;
import use_case.cloud.WorkspaceSnapshot;

/** The signed-in user's local workspace used to list, refresh, and open study sets. */
public interface LoadStudySetsWorkspace {
  boolean hasWorkspace(String userId);

  /**
   * Installs all working copies and baselines in one local operation.
   * Initial loads preserve existing drafts. Explicit refresh discards this account's work.
   */
  void installWorkspace(String userId, WorkspaceSnapshot workspace, boolean discardLocal) throws CloudException;

  SetSnapshot local(String userId, String setId);

  List<SetSummary> summaries(String userId);
}
