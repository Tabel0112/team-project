package interface_adapter.load_study_sets;

import interface_adapter.SessionRequests;
import java.util.function.BooleanSupplier;
import use_case.load_study_sets.LoadStudySetsInputBoundary;

/** The Controller for listing, refreshing, and opening the user's saved study sets. */
public final class LoadStudySetsController {
  private final LoadStudySetsInputBoundary load;
  private final SessionRequests requests;

  /**
   * Creates the controller.
   *
   * @param load     the use case to call
   * @param requests runs each request in the background for the signed-in user
   */
  public LoadStudySetsController(LoadStudySetsInputBoundary load, SessionRequests requests) {
    this.load = load;
    this.requests = requests;
  }

  /** Loads the signed-in user's study sets. */
  public void list() {
    String user = requests.userId();
    requests.submit("Loading study sets...", () -> load.list(user));
  }

  /**
   * Reloads the signed-in user's study sets from their account, discarding local changes.
   *
   * @param confirmDiscard asks the user to confirm discarding unsaved changes
   */
  public void refresh(BooleanSupplier confirmDiscard) {
    String user = requests.userId();
    requests.submit("Reloading study sets from your account...", confirmDiscard,
        () -> load.refresh(user));
  }

  /**
   * Opens one of the signed-in user's study sets.
   *
   * @param setId the id of the study set to open
   */
  public void open(String setId) {
    String user = requests.userId();
    requests.submit("Opening study set...", () -> load.open(user, setId));
  }
}
