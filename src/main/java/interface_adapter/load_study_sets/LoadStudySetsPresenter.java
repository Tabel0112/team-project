package interface_adapter.load_study_sets;

import interface_adapter.ViewManagerModel;
import interface_adapter.create_study_set.CreateSetState;
import interface_adapter.create_study_set.CreateStudySetViewModel;
import interface_adapter.login.LoginViewModel;
import interface_adapter.study_set.StudySetViewModel;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import use_case.cloud.SetSnapshot;
import use_case.cloud.SetSummary;
import use_case.load_study_sets.LoadStudySetsOutputBoundary;

/** Shows the results of listing, refreshing, and opening saved study sets on the UI thread. */
public final class LoadStudySetsPresenter implements LoadStudySetsOutputBoundary {
  private final LoginViewModel cloud;
  private final CreateStudySetViewModel list;
  private final StudySetViewModel set;
  private final ViewManagerModel views;
  private final Executor ui;
  private final Runnable resetViews;

  /**
   * Creates the presenter.
   *
   * @param cloud      shows the status message
   * @param list       shows the list of study sets
   * @param set        shows the open study set
   * @param views      switches between screens
   * @param ui         runs updates on the user interface thread
   * @param resetViews clears every screen before a refreshed workspace is shown
   */
  public LoadStudySetsPresenter(LoginViewModel cloud, CreateStudySetViewModel list,
      StudySetViewModel set, ViewManagerModel views, Executor ui, Runnable resetViews) {
    this.cloud = cloud; this.list = list; this.set = set; this.views = views; this.ui = ui;
    this.resetViews = resetViews;
  }

  @Override public void failed(String message) { ui.execute(() -> cloud.message(message)); }

  @Override public void listed(List<SetSummary> summaries) {
    ui.execute(() -> {
      showList(summaries);
      cloud.message("Study sets and flashcards are ready. Unsaved local changes were kept.");
    });
  }

  @Override public void refreshed(List<SetSummary> summaries) {
    ui.execute(() -> {
      resetViews.run();
      showList(summaries);
      cloud.message("Study sets and flashcards reloaded from your account.");
    });
  }

  @Override public void opened(SetSnapshot snapshot) {
    ui.execute(() -> {
      set.getState().open(snapshot.id, snapshot.name, snapshot.cards.size());
      set.firePropertyChanged(); views.setActiveView(StudySetViewModel.VIEW_NAME);
      cloud.message("Working locally. Click Save All to commit changes to your account.");
    });
  }

  private void showList(List<SetSummary> summaries) {
    List<CreateSetState.Item> items = new ArrayList<>();
    for (SetSummary summary : summaries) {
      items.add(new CreateSetState.Item(summary.id, summary.name, summary.cardCount));
    }
    list.getState().setStudySets(items); list.firePropertyChanged();
  }
}
