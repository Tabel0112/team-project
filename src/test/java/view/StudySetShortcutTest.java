package view;

import entity.Flashcard;
import entity.StudySet;
import interface_adapter.card_history.CardHistoryController;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import org.junit.Test;
import use_case.card_history.CardHistoryInteractor;
import static org.junit.Assert.*;

public class StudySetShortcutTest {
  @Test public void returningFromAnEditorRoutesAddAndDeleteShortcutsToTheOpenSet() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      for (int modifier : new int[]{InputEvent.CTRL_DOWN_MASK, InputEvent.META_DOWN_MASK}) {
        StudySet set = new StudySet("id", "Notes");
        JTextArea previousField = new JTextArea();
        DraftHistory draft = new DraftHistory(previousField);
        JPanel editor = new JPanel();
        editor.add(previousField);
        draft.bindShortcuts(editor);
        previousField.append("Question");

        CardHistoryButtons controls = new CardHistoryButtons(
            new CardHistoryController(new CardHistoryInteractor(id -> set, (id, count) -> { })),
            set::getId, () -> { });
        JPanel page = new JPanel();
        page.add(controls);
        controls.bindShortcuts(page);
        Flashcard card = new Flashcard("Question", "Answer");
        set.getCardsList().addCard(card);
        controls.refresh();
        press(controls, previousField, modifier);
        assertTrue(set.getCardsList().isEmpty());
        press(controls, previousField, modifier | InputEvent.SHIFT_DOWN_MASK);
        assertSame(card, set.getCardsList().getCards().get(0));

        set.getCardsList().removeCard(card);
        controls.refresh();
        press(controls, previousField, modifier);
        assertSame(card, set.getCardsList().getCards().get(0));
        press(controls, previousField, modifier | InputEvent.SHIFT_DOWN_MASK);
        assertTrue(set.getCardsList().isEmpty());
        assertEquals("Question", previousField.getText());
      }
    });
  }

  private static void press(HistoryControls controls, JTextArea field, int modifiers) {
    controls.refresh();
    assertTrue(controls.handleShortcut(new KeyEvent(field, KeyEvent.KEY_PRESSED, 1, modifiers,
        KeyEvent.VK_Z, 'z')));
  }
}
