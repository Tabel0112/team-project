package interface_adapter.card_history;

import use_case.card_history.CardHistoryInputBoundary;
import use_case.card_history.CardHistoryInputData;

/** Handles history requests for the selected study set. */
public final class CardHistoryController {
  private final CardHistoryInputBoundary history;

  public CardHistoryController(CardHistoryInputBoundary history) {
    this.history = history;
  }

  public void undo(String setId) {
    history.undo(new CardHistoryInputData(setId));
  }

  public void redo(String setId) {
    history.redo(new CardHistoryInputData(setId));
  }

  public boolean canUndo(String setId) {
    return history.canUndo(new CardHistoryInputData(setId));
  }

  public boolean canRedo(String setId) {
    return history.canRedo(new CardHistoryInputData(setId));
  }
}
