package interface_adapter.reorder_flashcards;

import interface_adapter.show_cards.ShowCardsState;
import interface_adapter.show_cards.ShowCardsViewModel;
import use_case.reorder_flashcards.ReorderFlashcardsOutputBoundary;
import use_case.reorder_flashcards.ReorderFlashcardsOutputData;

import java.util.ArrayList;
import java.util.List;

/**
 * Turns the Reorder Flashcards use case's results into updates to the flashcard
 * list's view model, so the open pop-up shows the new order straight away.
 */
public class ReorderFlashcardsPresenter implements ReorderFlashcardsOutputBoundary {
  private final ShowCardsViewModel viewModel;

  /**
   * Creates the presenter.
   *
   * @param viewModel the flashcard list's view model
   */
  public ReorderFlashcardsPresenter(ShowCardsViewModel viewModel) {
    this.viewModel = viewModel;
  }

  /**
   * Shows the flashcards in their new order, with the moved one still selected.
   *
   * @param outputData the flashcards in their new order and where the moved one ended up
   */
  @Override
  public void prepareSuccessView(ReorderFlashcardsOutputData outputData) {
    final List<ShowCardsState.Item> items = new ArrayList<>();
    for (ReorderFlashcardsOutputData.Card card : outputData.getCards()) {
      items.add(new ShowCardsState.Item(card.getQuestion(), card.getAnswer()));
    }

    final ShowCardsState state = viewModel.getState();
    state.setCards(items);
    state.setSelectedIndex(outputData.getMovedIndex());
    state.setErrorMessage(null);
    viewModel.firePropertyChanged();
  }

  /**
   * Puts the error into the state for the view to show. The order is unchanged.
   *
   * @param errorMessage the message to show the user
   */
  @Override
  public void prepareFailView(String errorMessage) {
    viewModel.getState().setErrorMessage(errorMessage);
    viewModel.firePropertyChanged();
  }
}
