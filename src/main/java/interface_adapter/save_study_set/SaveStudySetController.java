package interface_adapter.save_study_set;

import interface_adapter.SessionRequests;
import use_case.save_study_set.SaveAllStudySetsInputBoundary;
import use_case.save_study_set.SaveStudySetInputBoundary;
import use_case.save_study_set.SaveStudySetInputData;

/** The Controller for saving one study set, or all of them, to the user's account. */
public final class SaveStudySetController {
  private final SaveStudySetInputBoundary save;
  private final SaveAllStudySetsInputBoundary saveAll;
  private final SessionRequests requests;

  /**
   * Creates the controller.
   *
   * @param save     the use case that saves one study set
   * @param saveAll  the use case that saves all study sets
   * @param requests runs each request in the background for the signed-in user
   */
  public SaveStudySetController(SaveStudySetInputBoundary save, SaveAllStudySetsInputBoundary saveAll,
      SessionRequests requests) {
    this.save = save;
    this.saveAll = saveAll;
    this.requests = requests;
  }

  /**
   * Saves one study set to the signed-in user's account.
   *
   * @param setId the id of the study set to save
   */
  public void save(String setId) {
    SaveStudySetInputData input = new SaveStudySetInputData(requests.userId(), setId);
    requests.submit("Saving... Keep this window open until the request finishes.",
        () -> save.execute(input));
  }

  /** Saves all of the signed-in user's study sets and queued deletions. */
  public void saveAll() {
    String user = requests.userId();
    requests.submit("Saving all study changes... Keep this window open until the request finishes.",
        () -> saveAll.execute(user));
  }
}
