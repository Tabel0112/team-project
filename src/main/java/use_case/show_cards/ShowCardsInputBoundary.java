package use_case.show_cards;

/**
 * The input boundary for the View Flashcards use case.
 */
public interface ShowCardsInputBoundary {
  /**
   * Executes the use case.
   *
   * @param inputData the id of the study set whose flashcards to show
   */
  void execute(ShowCardsInputData inputData);
}
