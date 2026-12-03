package interface_adapter.card_history;

import interface_adapter.create_study_set.CreateStudySetState;
import interface_adapter.create_study_set.CreateStudySetViewModel;
import interface_adapter.study_set.StudySetViewModel;
import java.util.ArrayList;
import java.util.List;

/** Updates the open study set and the study set list after a flashcard change is undone or redone. */
public final class CardHistoryPresenter {
  private final StudySetViewModel openSet;
  private final CreateStudySetViewModel overview;

  public CardHistoryPresenter(StudySetViewModel openSet, CreateStudySetViewModel overview) {
    this.openSet = openSet;
    this.overview = overview;
  }

  public void restored(String id, int count) {
    openSet.getState().setCardCount(count);
    openSet.getState().setMessage("");
    openSet.firePropertyChanged();
    List<CreateStudySetState.Item> items = new ArrayList<>(overview.getState().getStudySets());
    items.replaceAll(item -> id.equals(item.getId())
        ? new CreateStudySetState.Item(id, item.getName(), count) : item);
    overview.getState().setStudySets(items);
    overview.firePropertyChanged();
  }
}
