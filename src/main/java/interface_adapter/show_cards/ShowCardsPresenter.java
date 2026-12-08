package interface_adapter.show_cards;

import use_case.show_cards.ShowCardsOutputBoundary;
import use_case.show_cards.ShowCardsOutputData;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns the View Flashcards use case's results into updates to the view model.
 */
public class ShowCardsPresenter implements ShowCardsOutputBoundary {
  private final ShowCardsViewModel viewModel;

  /**
   * Creates the presenter.
   *
   * @param viewModel the flashcard list's view model
   */
  public ShowCardsPresenter(ShowCardsViewModel viewModel) {
    this.viewModel = viewModel;
  }

  /**
   * Puts the study set's name and flashcards into the state for the view to show.
   *
   * @param outputData the study set's name and its flashcards
   */
  @Override
  public void prepareSuccessView(ShowCardsOutputData outputData) {
    final List<ShowCardsState.Item> items = new ArrayList<>();
    for (ShowCardsOutputData.Card card : outputData.getCards()) {
      items.add(new ShowCardsState.Item(card.getQuestion(), card.getAnswer()));
    }

    final ShowCardsState state = viewModel.getState();
    state.setStudySetName(outputData.getStudySetName());
    state.setCards(items);
    state.setSelectedIndex(-1);
    state.setErrorMessage(null);
    viewModel.firePropertyChanged();
  }

  /**
   * Puts the error into the state for the view to show.
   *
   * @param errorMessage the message to show the user
   */
  @Override
  public void prepareFailView(String errorMessage) {
    viewModel.getState().setErrorMessage(errorMessage);
    viewModel.firePropertyChanged();
  }
}
