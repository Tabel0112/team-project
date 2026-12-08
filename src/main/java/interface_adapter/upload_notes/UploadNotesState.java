package interface_adapter.upload_notes;

import java.util.List;

/** A completed generation request, ready for the upload screen to display. */
public final class UploadNotesState {
    private final List<Card> cards;
    private final String error;
    private final boolean failed;

    private UploadNotesState(List<Card> cards, String error, boolean failed) {
        this.cards = cards;
        this.error = error;
        this.failed = failed;
    }

    public static UploadNotesState ready(List<Card> cards) {
        return new UploadNotesState(List.copyOf(cards), null, false);
    }

    public static UploadNotesState failed(String message) {
        return new UploadNotesState(List.of(), message, true);
    }

    public List<Card> getCards() { return cards; }
    public String getError() { return error; }
    public boolean hasFailed() { return failed; }

    /** One generated question and its answer, as shown for review. */
    public static final class Card {
        private final String question;
        private final String answer;

        public Card(String question, String answer) {
            this.question = question;
            this.answer = answer;
        }

        public String getQuestion() { return question; }

        public String getAnswer() { return answer; }
    }
}
