package view;

import java.util.function.Supplier;
import use_case.card_history.CardHistory;

/** Undo and Redo buttons for the flashcard changes in the open study set. */
public final class CardHistoryButtons extends HistoryControls {

  private final CardHistory history;
  private final Supplier<String> currentSet;

  public CardHistoryButtons(CardHistory history, Supplier<String> currentSet, Runnable afterChange) {
    this.history = history;
    this.currentSet = currentSet;
    undo.addActionListener(e -> {
      history.undo(currentSet.get());
      afterChange.run();
    });
    redo.addActionListener(e -> {
      history.redo(currentSet.get());
      afterChange.run();
    });
    refresh();
  }

  public void refresh() {
    String id = currentSet.get();
    undo.setEnabled(isEnabled() && history.canUndo(id));
    redo.setEnabled(isEnabled() && history.canRedo(id));
  }
}
