package use_case.upload_notes;

import entity.Flashcard;
import java.util.List;

/** Generated candidates in their original review order. */
public final class UploadNotesOutputData {
    private final List<Flashcard> cards;

    public UploadNotesOutputData(List<Flashcard> cards) {
        this.cards = List.copyOf(cards);
    }

    public List<Flashcard> getCards() { return cards; }
}
