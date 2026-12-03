package use_case.edit_flashcard;

import entity.CardsList;
import entity.Flashcard;
import entity.StudySet;
import use_case.flashcard.FlashcardDraft;

/**
 * The Interactor for the Edit Flashcard use case.
 */
public class EditFlashcardInteractor implements EditFlashcardInputBoundary {
  private final EditFlashcardDataAccessInterface dataAccess;
  private final EditFlashcardOutputBoundary presenter;

  /**
   * Creates the interactor.
   *
   * @param dataAccess storage for study sets
   * @param presenter  receives the success or failure result
   */
  public EditFlashcardInteractor(EditFlashcardDataAccessInterface dataAccess,
                                 EditFlashcardOutputBoundary presenter) {
    this.dataAccess = dataAccess;
    this.presenter = presenter;
  }

  /**
   * Replaces the flashcard's question and answer if the request is valid. Fails if
   * the question or answer is empty, or the study set or flashcard cannot be found.
   *
   * @param inputData the study set id, the flashcard's position, and its new question and answer
   */
  @Override
  public void execute(EditFlashcardInputData inputData) {
    final FlashcardDraft draft = new FlashcardDraft(inputData.getQuestion(), inputData.getAnswer());
    final String error = draft.validationError();
    if (error != null) {
      presenter.prepareFailView(error);
      return;
    }

    final StudySet studySet = dataAccess.getStudySetById(inputData.getStudySetId());
    if (studySet == null) {
      presenter.prepareFailView("Could not find the study set. Please open it and try again.");
      return;
    }
    final CardsList cardsList = studySet.getCardsList();
    final int index = inputData.getCardIndex();
    if (index < 0 || index >= cardsList.size()) {
      presenter.prepareFailView("Could not find the flashcard. It may have been removed.");
      return;
    }

    cardsList.replaceCard(index, new Flashcard(draft.getQuestion(), draft.getAnswer()));     // step 6
    presenter.prepareSuccessView(
        new EditFlashcardOutputData(studySet.getId(), index, draft.getQuestion(), draft.getAnswer()));
  }
}
