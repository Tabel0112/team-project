package interface_adapter.card_history;

import interface_adapter.create_study_set.CreateStudySetState;
import interface_adapter.create_study_set.CreateStudySetViewModel;
import interface_adapter.study_set.StudySetViewModel;
import java.util.ArrayList;
import java.util.List;
import use_case.card_history.CardHistoryOutputBoundary;
import use_case.card_history.CardHistoryOutputData;

/** Updates the open study set and the study set list after a flashcard change is undone or redone. */
public final class CardHistoryPresenter implements CardHistoryOutputBoundary {
  private final StudySetViewModel openSet;
  private final CreateStudySetViewModel overview;

  public CardHistoryPresenter(StudySetViewModel openSet, CreateStudySetViewModel overview) {
    this.openSet = openSet;
    this.overview = overview;
  }

  @Override
  public void restored(CardHistoryOutputData output) {
    String id = output.getStudySetId();
    int count = output.getCardCount();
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
