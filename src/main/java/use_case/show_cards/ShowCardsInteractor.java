package use_case.show_cards;

import entity.Flashcard;
import entity.StudySet;

import java.util.ArrayList;
import java.util.List;

/**
 * The Interactor for the View Flashcards use case.
 */
public class ShowCardsInteractor implements ShowCardsInputBoundary {
  private final ShowCardsDataAccessInterface dataAccess;
  private final ShowCardsOutputBoundary presenter;

  /**
   * Creates the interactor.
   *
   * @param dataAccess storage for study sets
   * @param presenter  receives the success or failure result
   */
  public ShowCardsInteractor(ShowCardsDataAccessInterface dataAccess,
                                  ShowCardsOutputBoundary presenter) {
    this.dataAccess = dataAccess;
    this.presenter = presenter;
  }

  /**
   * Looks up the study set and passes its flashcards to the presenter. Fails if
   * the study set cannot be found.
   *
   * @param inputData the id of the study set whose flashcards to show
   */
  @Override
  public void execute(ShowCardsInputData inputData) {
    final StudySet studySet = dataAccess.getStudySetById(inputData.getStudySetId());
    if (studySet == null) {
      presenter.prepareFailView("Could not find the study set. Please open it and try again.");
      return;
    }

    final List<ShowCardsOutputData.Card> cards = new ArrayList<>();
    for (Flashcard flashcard : studySet.getCardsList().getCards()) {
      cards.add(new ShowCardsOutputData.Card(flashcard.getQuestion(), flashcard.getAnswer()));
    }
    presenter.prepareSuccessView(new ShowCardsOutputData(studySet.getName(), cards));
  }
}
