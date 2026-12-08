package interface_adapter.show_cards;

import use_case.show_cards.ShowCardsInputBoundary;
import use_case.show_cards.ShowCardsInputData;

/**
 * The Controller for the View Flashcards use case.
 */
public class ShowCardsController {
  private final ShowCardsInputBoundary interactor;

  /**
   * Creates the controller.
   *
   * @param interactor the use case to call
   */
  public ShowCardsController(ShowCardsInputBoundary interactor) {
    this.interactor = interactor;
  }

  /**
   * Asks the use case for the flashcards in a study set.
   *
   * @param studySetId the id of the open study set
   */
  public void execute(String studySetId) {
    interactor.execute(new ShowCardsInputData(studySetId));
  }
}
