package interface_adapter.card_history;

import use_case.card_history.CardHistory;

/** Handles history requests for the selected study set. */
public final class CardHistoryController {
  private final CardHistory history;

  public CardHistoryController(CardHistory history) {
    this.history = history;
  }

  public void undo(String setId) {
    history.undo(setId);
  }

  public void redo(String setId) {
    history.redo(setId);
  }

  public boolean canUndo(String setId) {
    return history.canUndo(setId);
  }

  public boolean canRedo(String setId) {
    return history.canRedo(setId);
  }
}
