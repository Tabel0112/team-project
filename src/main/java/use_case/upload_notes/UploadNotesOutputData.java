package use_case.upload_notes;

import java.util.List;

/** Generated candidates in their original review order. */
public final class UploadNotesOutputData {
    private final List<Card> cards;

    public UploadNotesOutputData(List<Card> cards) {
        this.cards = List.copyOf(cards);
    }

    public List<Card> getCards() { return cards; }

    /** One generated question and its answer. */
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
