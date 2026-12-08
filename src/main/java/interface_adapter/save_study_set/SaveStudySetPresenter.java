package interface_adapter.save_study_set;

import interface_adapter.login.LoginViewModel;
import interface_adapter.study_set.StudySetViewModel;
import java.util.concurrent.Executor;
import use_case.save_study_set.SaveAllStudySetsOutputBoundary;
import use_case.save_study_set.SaveAllStudySetsOutputData;
import use_case.save_study_set.SaveStudySetOutputBoundary;
import use_case.save_study_set.SaveStudySetOutputData;

/** Shows the results of saving one study set, or all of them, on the UI thread. */
public final class SaveStudySetPresenter implements SaveStudySetOutputBoundary,
    SaveAllStudySetsOutputBoundary {
  private final LoginViewModel cloud;
  private final StudySetViewModel set;
  private final Executor ui;

  /**
   * Creates the presenter.
   *
   * @param cloud shows the status message
   * @param set   shows the open study set
   * @param ui    runs updates on the user interface thread
   */
  public SaveStudySetPresenter(LoginViewModel cloud, StudySetViewModel set, Executor ui) {
    this.cloud = cloud; this.set = set; this.ui = ui;
  }

  @Override public void failed(String message) { ui.execute(() -> cloud.message(message)); }

  @Override public void saved(SaveStudySetOutputData output) {
    ui.execute(() -> {
      String message = output.stillDirty ? "Previous save confirmed. Newer local changes remain; click Save All again."
          : "Saved to your account.";
      cloud.message(message);
      if (output.setId.equals(set.getState().getStudySetId())) {
        set.getState().setMessage(message); set.firePropertyChanged();
      }
    });
  }

  @Override public void savedAll(SaveAllStudySetsOutputData output) {
    ui.execute(() -> {
      String message = "Saved " + studySets(output.savedCount) + ". Deleted " + studySets(output.deletedCount) + ".";
      boolean changedSets = output.savedCount > 0 || output.deletedCount > 0;
      if (output.orderSaved) {
        message = changedSets ? message + " Saved study set order." : "Saved study set order.";
      }
      if (!output.failures.isEmpty()) {
        message += " " + output.failures.size()
            + (output.failures.size() == 1 ? " operation failed. " : " operations failed. ") + output.failures.get(0)
            + " Pending work was kept. Click Save All to retry.";
      } else if (output.stillDirty) {
        message += " Newer local changes remain. Click Save All again.";
      } else if (!changedSets && !output.orderSaved) {
        message = "No unsaved study changes.";
      }
      cloud.message(message);
      set.getState().setMessage(message); set.firePropertyChanged();
    });
  }

  private static String studySets(int count) { return count + (count == 1 ? " study set" : " study sets"); }
}
