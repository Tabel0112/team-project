package interface_adapter.card_history;

import interface_adapter.create_study_set.CreateStudySetViewModel;
import interface_adapter.study_set.StudySetViewModel;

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
    overview.updateCardCount(id, count);
  }
}
