package use_case.card_history;

import entity.CardsList;
import entity.StudySet;

/** Undoes and redoes flashcard changes in a study set's cards list, then reports the new card count. */
public final class CardHistoryInteractor implements CardHistoryInputBoundary {
  private final CardHistoryDataAccessInterface dataAccess;
  private final CardHistoryOutputBoundary presenter;

  public CardHistoryInteractor(CardHistoryDataAccessInterface dataAccess, CardHistoryOutputBoundary presenter) {
    this.dataAccess = dataAccess;
    this.presenter = presenter;
  }

  private CardsList cards(CardHistoryInputData input) {
    StudySet set = dataAccess.getStudySetById(input.getStudySetId());
    return set == null ? null : set.getCardsList();
  }

  @Override
  public boolean canUndo(CardHistoryInputData input) {
    CardsList cards = cards(input);
    return cards != null && cards.canUndo();
  }

  @Override
  public boolean canRedo(CardHistoryInputData input) {
    CardsList cards = cards(input);
    return cards != null && cards.canRedo();
  }

  @Override
  public void undo(CardHistoryInputData input) {
    CardsList cards = cards(input);
    if (cards != null && cards.canUndo()) {
      cards.undo();
      presenter.restored(new CardHistoryOutputData(input.getStudySetId(), cards.size()));
    }
  }

  @Override
  public void redo(CardHistoryInputData input) {
    CardsList cards = cards(input);
    if (cards != null && cards.canRedo()) {
      cards.redo();
      presenter.restored(new CardHistoryOutputData(input.getStudySetId(), cards.size()));
    }
  }
}
