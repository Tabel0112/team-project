package use_case.card_history;

/** The input boundary for undoing and redoing flashcard changes in a study set. */
public interface CardHistoryInputBoundary {
  boolean canUndo(CardHistoryInputData input);
  boolean canRedo(CardHistoryInputData input);
  void undo(CardHistoryInputData input);
  void redo(CardHistoryInputData input);
}
