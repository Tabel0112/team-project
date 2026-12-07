package use_case.load_study_sets;

import use_case.cloud.CloudException;
import use_case.cloud.WorkspaceSnapshot;

/** Fetches a complete account workspace, or fails without exposing partial results. */
public interface LoadStudySetsDataAccessInterface {
  WorkspaceSnapshot loadWorkspace(String userId) throws CloudException;
}
