package use_case.card_history;

public interface CardHistoryInputBoundary {
  boolean canUndo(CardHistoryInputData input);
  boolean canRedo(CardHistoryInputData input);
  void undo(CardHistoryInputData input);
  void redo(CardHistoryInputData input);
}
