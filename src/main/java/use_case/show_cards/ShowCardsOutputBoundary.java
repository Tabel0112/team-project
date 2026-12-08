package use_case.show_cards;

/**
 * The output boundary for the View Flashcards use case.
 */
public interface ShowCardsOutputBoundary {
  /**
   * Prepares the success view for the use case.
   *
   * @param outputData the study set's name and its flashcards
   */
  void prepareSuccessView(ShowCardsOutputData outputData);

  /**
   * Prepares the fail view for the use case.
   *
   * @param errorMessage a message explaining the problem, suitable for the user
   */
  void prepareFailView(String errorMessage);
}
