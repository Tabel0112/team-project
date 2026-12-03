package entity;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for the {@link PracticeSession} entity used by Use Case 7.
 */
public class PracticeSessionTest {
    private final Flashcard first = new Flashcard("Q1", "A1");
    private final Flashcard second = new Flashcard("Q2", "A2");
    private final Flashcard third = new Flashcard("Q3", "A3");
    private PracticeSession session;

    @Before public void setUp() {
        session = new PracticeSession("Biology", List.of(first, second, third));
    }

    @Test public void startsOnFirstCardWithNothingMarked() {
        assertEquals("Biology", session.getStudySetName());
        assertSame(first, session.getCurrentCard());
        assertEquals(0, session.getCurrentIndex());
        assertEquals(3, session.size());
        assertNull(session.getCurrentResult());
        assertEquals(0, session.countGotIt());
        assertEquals(0, session.countStillLearning());
    }

    @Test public void nextAndPreviousMoveBetweenCards() {
        session.next();
        assertSame(second, session.getCurrentCard());
        session.previous();
        assertSame(first, session.getCurrentCard());
    }

    @Test public void cannotMovePastEitherEnd() {
        assertFalse(session.hasPrevious());
        session.previous();
        assertEquals(0, session.getCurrentIndex());

        session.next();
        session.next();
        assertFalse(session.hasNext());
        session.next();
        assertEquals(2, session.getCurrentIndex());
    }

    @Test public void markingRecordsResultForCurrentCardOnly() {
        session.markCurrent(true);
        assertEquals(Boolean.TRUE, session.getCurrentResult());
        session.next();
        assertNull(session.getCurrentResult());
    }

    @Test public void markingAgainReplacesEarlierMark() {
        session.markCurrent(true);
        session.markCurrent(false);
        assertEquals(Boolean.FALSE, session.getCurrentResult());
        assertEquals(0, session.countGotIt());
        assertEquals(1, session.countStillLearning());
    }

    @Test public void countsResultsAndIgnoresUnmarkedCards() {
        session.markCurrent(true);
        session.next();
        session.markCurrent(false);
        assertEquals(1, session.countGotIt());
        assertEquals(1, session.countStillLearning());
    }

    @Test public void stillLearningCardsAreReturnedInSessionOrder() {
        session.markCurrent(false);
        session.next();
        session.markCurrent(true);
        session.next();
        session.markCurrent(false);
        assertEquals(List.of(first, third), session.getStillLearningCards());
    }

    @Test public void laterChangesToCallersListDoNotAffectSession() {
        final List<Flashcard> cards = new ArrayList<>(List.of(first, second));
        final PracticeSession copy = new PracticeSession("Biology", cards);
        cards.clear();
        assertEquals(2, copy.size());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsSessionWithNoFlashcards() {
        new PracticeSession("Empty", List.of());
    }
}
