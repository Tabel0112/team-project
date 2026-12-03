package use_case.load_study_sets;

import java.util.List;
import use_case.cloud.SetSummary;
import use_case.cloud.SetSnapshot;
import use_case.cloud.CloudException;

public interface LocalWorkspace {
  boolean hasWorkspace(String userId);
  void installWorkspace(String userId, List<SetSnapshot> snapshots, boolean discardLocal) throws CloudException;
  List<SetSummary> summaries(String userId);
  SetSnapshot local(String userId, String setId);
}
