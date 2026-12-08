package interface_adapter.load_study_sets;

import interface_adapter.ViewManagerModel;
import interface_adapter.create_study_set.CreateSetState;
import interface_adapter.create_study_set.CreateStudySetViewModel;
import interface_adapter.study_set.StudySetViewModel;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import use_case.cloud.SetSnapshot;
import use_case.cloud.SetSummary;
import use_case.load_study_sets.LoadStudySetsOutputBoundary;

/** Updates the study set views and reports load results on the UI thread. */
public final class LoadStudySetsPresenter implements LoadStudySetsOutputBoundary {
  private final Consumer<String> showMessage;
  private final CreateStudySetViewModel list;
  private final StudySetViewModel set;
  private final ViewManagerModel views;
  private final Executor ui;
  private final Runnable resetViews;

  public LoadStudySetsPresenter(Consumer<String> showMessage, CreateStudySetViewModel list,
      StudySetViewModel set, ViewManagerModel views, Executor ui, Runnable resetViews) {
    this.showMessage = showMessage;
    this.list = list;
    this.set = set;
    this.views = views;
    this.ui = ui;
    this.resetViews = resetViews;
  }

  @Override
  public void failed(String message) {
    ui.execute(() -> showMessage.accept(message));
  }

  @Override
  public void listed(List<SetSummary> summaries) {
    ui.execute(() -> {
      showList(summaries);
      showMessage.accept("Study sets and flashcards are ready. Unsaved local changes were kept.");
    });
  }

  @Override
  public void refreshed(List<SetSummary> summaries) {
    ui.execute(() -> {
      resetViews.run();
      showList(summaries);
      showMessage.accept("Study sets and flashcards reloaded from your account.");
    });
  }

  @Override
  public void opened(SetSnapshot snapshot) {
    ui.execute(() -> {
      set.getState().open(snapshot.id, snapshot.name, snapshot.cards.size());
      set.firePropertyChanged();
      views.setActiveView(StudySetViewModel.VIEW_NAME);
      showMessage.accept("Working locally. Click Save All to commit changes to your account.");
    });
  }

  private void showList(List<SetSummary> summaries) {
    List<CreateSetState.Item> items = new ArrayList<>();
    for (SetSummary summary : summaries) {
      items.add(new CreateSetState.Item(summary.id, summary.name, summary.cardCount));
    }
    list.getState().setStudySets(items);
    list.firePropertyChanged();
  }
}
