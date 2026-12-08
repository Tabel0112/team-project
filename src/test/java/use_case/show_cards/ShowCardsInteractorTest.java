package use_case.show_cards;

import data_access.InMemoryStudySetDataAccessObject;
import entity.Flashcard;
import entity.StudySet;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for the View Flashcards part of Use Case 1.
 */
public class ShowCardsInteractorTest {
    private final InMemoryStudySetDataAccessObject dao = new InMemoryStudySetDataAccessObject();
    private final RecordingPresenter presenter = new RecordingPresenter();
    private final ShowCardsInteractor interactor = new ShowCardsInteractor(dao, presenter);
    private StudySet studySet;

    @Before public void setUp() {
        studySet = new StudySet("set-1", "Biology");
        studySet.getCardsList().addCard(new Flashcard("What is DNA?", "A molecule"));
        studySet.getCardsList().addCard(new Flashcard("What is RNA?", "Another molecule"));
        dao.save("user", studySet);
    }

    @Test public void returnsStudySetNameAndFlashcardsInOrder() {
        view("set-1");
        assertNull(presenter.error);
        assertEquals("Biology", presenter.output.getStudySetName());
        final List<ShowCardsOutputData.Card> cards = presenter.output.getCards();
        assertEquals(2, cards.size());
        assertCard(cards.get(0), "What is DNA?", "A molecule");
        assertCard(cards.get(1), "What is RNA?", "Another molecule");
    }

    @Test public void returnsEmptyListForStudySetWithNoFlashcards() {
        dao.save("user", new StudySet("empty", "Chemistry"));
        view("empty");
        assertNull(presenter.error);
        assertEquals("Chemistry", presenter.output.getStudySetName());
        assertTrue(presenter.output.getCards().isEmpty());
    }

    @Test public void showsFlashcardJustAdded() {
        studySet.getCardsList().addCard(new Flashcard("What is ATP?", "Energy carrier"));
        view("set-1");
        assertEquals(3, presenter.output.getCards().size());
        assertCard(presenter.output.getCards().get(2), "What is ATP?", "Energy carrier");
    }

    @Test public void doesNotChangeStudySet() {
        view("set-1");
        assertEquals(2, studySet.getCardsList().size());
        assertEquals("What is DNA?", studySet.getCardsList().getCards().get(0).getQuestion());
    }

    @Test public void failsWhenStudySetIsMissing() {
        view("missing");
        assertNull(presenter.output);
        assertTrue(presenter.error, presenter.error.contains("study set"));
    }

    private void view(String studySetId) {
        interactor.execute(new ShowCardsInputData(studySetId));
    }

    private static void assertCard(ShowCardsOutputData.Card card, String question, String answer) {
        assertEquals(question, card.getQuestion());
        assertEquals(answer, card.getAnswer());
    }

    private static class RecordingPresenter implements ShowCardsOutputBoundary {
        ShowCardsOutputData output;
        String error;

        @Override public void prepareSuccessView(ShowCardsOutputData outputData) {
            output = outputData;
        }

        @Override public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
