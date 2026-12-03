package use_case.card_history;

import entity.CardsList;
import entity.StudySet;
import java.util.function.BiConsumer;
import java.util.function.Function;

/** Undoes and redoes flashcard changes in a study set's cards list, then reports the new card count. */
public final class CardHistoryInteractor implements CardHistory {
  private final Function<String, StudySet> lookup;
  private final BiConsumer<String, Integer> presentCount;

  public CardHistoryInteractor(Function<String, StudySet> lookup, BiConsumer<String, Integer> presentCount) {
    this.lookup = lookup;
    this.presentCount = presentCount;
  }

  private CardsList cards(String id) {
    StudySet set = lookup.apply(id);
    return set == null ? null : set.getCardsList();
  }

  public boolean canUndo(String id) {
    CardsList cards = cards(id);
    return cards != null && cards.canUndo();
  }

  public boolean canRedo(String id) {
    CardsList cards = cards(id);
    return cards != null && cards.canRedo();
  }

  public void undo(String id) {
    CardsList cards = cards(id);
    if (cards != null && cards.canUndo()) {
      cards.undo();
      presentCount.accept(id, cards.size());
    }
  }

  public void redo(String id) {
    CardsList cards = cards(id);
    if (cards != null && cards.canRedo()) {
      cards.redo();
      presentCount.accept(id, cards.size());
    }
  }
}
