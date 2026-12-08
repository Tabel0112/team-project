package interface_adapter.load_study_sets;

import interface_adapter.SessionRequests;
import java.util.function.BooleanSupplier;
import use_case.load_study_sets.LoadStudySetsInputBoundary;

/** Submits list, refresh, and open requests for the current account. */
public final class LoadStudySetsController {
  private final LoadStudySetsInputBoundary load;
  private final SessionRequests requests;

  public LoadStudySetsController(LoadStudySetsInputBoundary load, SessionRequests requests) {
    this.load = load;
    this.requests = requests;
  }

  public void list() {
    requests.submit("Loading study sets...", load::list);
  }

  public void refresh(BooleanSupplier confirmDiscard) {
    requests.submit("Reloading study sets from your account...", confirmDiscard, load::refresh);
  }

  public void open(String setId) {
    requests.submit("Opening study set...", userId -> load.open(userId, setId));
  }
}
