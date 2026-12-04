package use_case.card_history;

import entity.CardsList;
import entity.Flashcard;
import entity.StudySet;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class CardHistoryTest {
  @Test public void restoresOrderIdentityAndTextAcrossMultipleChanges() {
    Flashcard first = new Flashcard("one", "1");
    Flashcard second = new Flashcard("two", "2");
    CardsList cards = new CardsList(List.of(first));
    StudySet set = new StudySet("set", "Math", cards);
    CardHistoryInputData input = new CardHistoryInputData(set.getId());
    CardHistoryInputBoundary history = new CardHistoryInteractor(id -> set,
        output -> {
          assertEquals(set.getId(), output.getStudySetId());
          assertEquals(cards.size(), output.getCardCount());
        });
    assertFalse(history.canUndo(input));
    cards.addCard(second);
    cards.moveCard(1, 0);
    cards.replaceCard(0, new Flashcard("updated", "answer"));
    Flashcard updated = cards.getCards().get(0);
    cards.removeCard(updated);
    history.undo(input);
    assertEquals(List.of(updated, first), cards.getCards());
    assertEquals(second.getId(), updated.getId());
    history.undo(input);
    assertEquals(List.of(second, first), cards.getCards());
    history.undo(input);
    assertEquals(List.of(first, second), cards.getCards());
    history.undo(input);
    assertEquals(List.of(first), cards.getCards());
    history.redo(input);
    assertEquals(List.of(first, second), cards.getCards());
    cards.replaceCard(0, new Flashcard("one", "1"));
    assertTrue(history.canRedo(input));
    cards.removeCard(first);
    assertFalse(history.canRedo(input));
  }
}
