package interface_adapter.add_flashcard;

import interface_adapter.ViewManagerModel;
import interface_adapter.create_study_set.CreateStudySetViewModel;
import interface_adapter.study_set.StudySetViewModel;
import use_case.add_flashcard.AddFlashcardOutputBoundary;
import use_case.add_flashcard.AddFlashcardOutputData;

/**
 * Turns the Add Flashcard use case's results into updates to the view models.
 * On success it returns to the study set view with a confirmation message.
 */
public class AddFlashcardPresenter implements AddFlashcardOutputBoundary {
  private final AddFlashcardViewModel viewModel;
  private final StudySetViewModel studySetViewModel;
  private final CreateStudySetViewModel createStudySetViewModel;
  private final ViewManagerModel viewManagerModel;

  /**
   * Creates the presenter.
   *
   * @param viewModel               the add flashcard form's view model
   * @param studySetViewModel       the study set screen's view model, to show the new count
   * @param createStudySetViewModel the study set list's view model, to keep its counts current
   * @param viewManagerModel        used to switch back to the study set view
   */
  public AddFlashcardPresenter(AddFlashcardViewModel viewModel,
                               StudySetViewModel studySetViewModel,
                               CreateStudySetViewModel createStudySetViewModel,
                               ViewManagerModel viewManagerModel) {
    this.viewModel = viewModel;
    this.studySetViewModel = studySetViewModel;
    this.createStudySetViewModel = createStudySetViewModel;
    this.viewManagerModel = viewManagerModel;
  }

  /**
   * Empties the form, shows the study set's new flashcard count with a
   * confirmation message, and switches back to the study set view.
   *
   * @param outputData the study set's id and its new number of flashcards
   */
  @Override
  public void prepareSuccessView(AddFlashcardOutputData outputData) {
    viewModel.getState().clear();
    viewModel.firePropertyChanged();

    studySetViewModel.getState().setCardCount(outputData.getCardCount());
    studySetViewModel.getState().setMessage("Flashcard added.");
    studySetViewModel.firePropertyChanged();

    // Keep the count in the list of study sets current, so reopening it shows the right number.
    createStudySetViewModel.getState()
        .updateCardCount(outputData.getStudySetId(), outputData.getCardCount());
    createStudySetViewModel.firePropertyChanged();

    viewManagerModel.setActiveView(StudySetViewModel.VIEW_NAME);
  }

  /**
   * Shows the error on the form. The question and answer the user typed are kept.
   *
   * @param errorMessage the message to show the user
   */
  @Override
  public void prepareFailView(String errorMessage) {
    viewModel.getState().setErrorMessage(errorMessage);
    viewModel.firePropertyChanged();
  }
}
