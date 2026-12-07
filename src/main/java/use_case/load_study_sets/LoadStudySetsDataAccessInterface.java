package use_case.load_study_sets;

import java.util.List;
import use_case.cloud.CloudException;
import use_case.cloud.SetSnapshot;

/** Fetches a complete account workspace, or fails without exposing partial results. */
public interface LoadStudySetsDataAccessInterface {
  List<SetSnapshot> loadWorkspace(String userId) throws CloudException;
}
