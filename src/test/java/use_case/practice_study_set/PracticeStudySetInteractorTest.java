package use_case.practice_study_set;

import data_access.InMemoryPracticeSessionDataAccessObject;
import data_access.InMemoryStudySetDataAccessObject;
import entity.Flashcard;
import entity.StudySet;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.Assert.*;

/**
 * Tests for the Practice Study Set use case (Use Case 7).
 */
public class PracticeStudySetInteractorTest {
    private static final long SEED = 42;

    private final InMemoryStudySetDataAccessObject dao = new InMemoryStudySetDataAccessObject();
    private final RecordingPresenter presenter = new RecordingPresenter();
    private final PracticeStudySetInteractor interactor = new PracticeStudySetInteractor(
            dao, new InMemoryPracticeSessionDataAccessObject(), presenter, new Random(SEED));
    private StudySet studySet;

    @Before public void setUp() {
        studySet = new StudySet("set-1", "Biology");
        for (int i = 1; i <= 4; i++) {
            studySet.getCardsList().addCard(new Flashcard("Q" + i, "A" + i));
        }
        dao.save("user", studySet);
    }

    @Test public void startsOnFirstCardInSavedOrder() {
        start(false);
        assertNull(presenter.error);
        assertCard("Q1", 1, null);
        assertEquals("Biology", presenter.card.getStudySetName());
        assertEquals("A1", presenter.card.getAnswer());
        assertEquals(4, presenter.card.getCardCount());
        assertFalse(presenter.card.hasPrevious());
        assertTrue(presenter.card.hasNext());
    }

    @Test public void shuffleUsesRandomOrderButKeepsSavedOrder() {
        final List<String> expected = new ArrayList<>(List.of("Q1", "Q2", "Q3", "Q4"));
        Collections.shuffle(expected, new Random(SEED));

        start(true);
        final List<String> shown = new ArrayList<>();
        shown.add(presenter.card.getQuestion());
        for (int i = 0; i < 3; i++) {
            interactor.next();
            shown.add(presenter.card.getQuestion());
        }
        assertEquals(expected, shown);
        assertEquals("Q1", studySet.getCardsList().getCards().get(0).getQuestion());
        assertEquals("Q4", studySet.getCardsList().getCards().get(3).getQuestion());
    }

    @Test public void failsWhenStudySetIsMissing() {
        interactor.start(new PracticeStudySetInputData("user", "missing", false));
        assertNull(presenter.card);
        assertTrue(presenter.error, presenter.error.contains("Could not find"));
    }

    @Test public void failsWhenStudySetHasNoFlashcards() {
        dao.save("user", new StudySet("empty", "Chemistry"));
        interactor.start(new PracticeStudySetInputData("user", "empty", false));
        assertNull(presenter.card);
        assertTrue(presenter.error, presenter.error.contains("no flashcards"));
    }

    @Test public void markingMovesToNextCard() {
        start(false);
        interactor.markCurrent(true);
        assertCard("Q2", 2, null);
    }

    @Test public void markingLastCardShowsSummary() {
        start(false);
        interactor.markCurrent(true);
        interactor.markCurrent(false);
        interactor.markCurrent(true);
        interactor.markCurrent(true);
        assertSummary(3, 1, 4);
    }

    @Test public void previousShowsEarlierCardWithItsMark() {
        start(false);
        interactor.markCurrent(false);
        interactor.previous();
        assertCard("Q1", 1, false);
    }

    @Test public void previousOnFirstCardStaysOnFirstCard() {
        start(false);
        interactor.previous();
        assertCard("Q1", 1, null);
    }

    @Test public void markingAgainReplacesEarlierMark() {
        start(false);
        interactor.markCurrent(false);
        interactor.previous();
        interactor.markCurrent(true);
        interactor.endSession();
        assertSummary(1, 0, 4);
    }

    @Test public void nextSkipsCardWithoutMarkingIt() {
        start(false);
        interactor.next();
        assertCard("Q2", 2, null);
        interactor.endSession();
        assertSummary(0, 0, 4);
    }

    @Test public void endingEarlyShowsSummarySoFar() {
        start(false);
        interactor.markCurrent(true);
        interactor.markCurrent(false);
        interactor.endSession();
        assertSummary(1, 1, 4);
    }

    @Test public void practiceMissedCardsUsesOnlyStillLearningCards() {
        start(false);
        interactor.markCurrent(false);
        interactor.markCurrent(true);
        interactor.markCurrent(false);
        interactor.markCurrent(true);
        interactor.practiceMissedCards();
        assertCard("Q1", 1, null);
        assertEquals(2, presenter.card.getCardCount());
        interactor.next();
        assertCard("Q3", 2, null);
    }

    @Test public void practiceMissedCardsFailsWhenNoneWereMissed() {
        start(false);
        interactor.markCurrent(true);
        interactor.practiceMissedCards();
        assertTrue(presenter.error, presenter.error.contains("Still learning"));
    }

    @Test public void stepsFailWhenNoSessionHasStarted() {
        interactor.markCurrent(true);
        assertNotNull(presenter.error);
        assertNull(presenter.card);
        assertNull(presenter.summary);
    }

    private void start(boolean shuffle) {
        interactor.start(new PracticeStudySetInputData("user", "set-1", shuffle));
    }

    private void assertCard(String question, int number, Boolean result) {
        assertEquals(question, presenter.card.getQuestion());
        assertEquals(number, presenter.card.getCardNumber());
        assertEquals(result, presenter.card.getResult());
    }

    private void assertSummary(int gotIt, int stillLearning, int cardCount) {
        assertNotNull(presenter.summary);
        assertEquals(gotIt, presenter.summary.getGotItCount());
        assertEquals(stillLearning, presenter.summary.getStillLearningCount());
        assertEquals(cardCount, presenter.summary.getCardCount());
    }

    private static class RecordingPresenter implements PracticeStudySetOutputBoundary {
        PracticeStudySetOutputData card;
        PracticeSummaryOutputData summary;
        String error;

        @Override public void prepareCardView(PracticeStudySetOutputData outputData) {
            card = outputData;
        }

        @Override public void prepareSummaryView(PracticeSummaryOutputData outputData) {
            summary = outputData;
        }

        @Override public void prepareFailView(String errorMessage) {
            error = errorMessage;
        }
    }
}
