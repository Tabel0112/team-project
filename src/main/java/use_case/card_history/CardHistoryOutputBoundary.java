package use_case.card_history;

/** The output boundary for showing a study set after a flashcard change is undone or redone. */
public interface CardHistoryOutputBoundary {
  void restored(CardHistoryOutputData output);
}
