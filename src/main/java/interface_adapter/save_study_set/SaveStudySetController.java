package interface_adapter.save_study_set;

import interface_adapter.SessionRequests;
import use_case.save_study_set.SaveAllStudySetsInputBoundary;
import use_case.save_study_set.SaveStudySetInputBoundary;
import use_case.save_study_set.SaveStudySetInputData;

/** Submits single-set and batch save requests for the current account. */
public final class SaveStudySetController {
  private final SaveStudySetInputBoundary save;
  private final SaveAllStudySetsInputBoundary saveAll;
  private final SessionRequests requests;

  public SaveStudySetController(SaveStudySetInputBoundary save, SaveAllStudySetsInputBoundary saveAll,
      SessionRequests requests) {
    this.save = save;
    this.saveAll = saveAll;
    this.requests = requests;
  }

  public void save(String setId) {
    requests.submit("Saving... Keep this window open until the request finishes.",
        userId -> save.execute(new SaveStudySetInputData(userId, setId)));
  }

  public void saveAll() {
    requests.submit("Saving all study changes... Keep this window open until the request finishes.",
        saveAll::execute);
  }
}
