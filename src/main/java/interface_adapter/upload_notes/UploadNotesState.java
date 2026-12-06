package interface_adapter.upload_notes;

import entity.Flashcard;
import java.util.List;

/** A completed generation request, ready for the upload screen to display. */
public final class UploadNotesState {
    private final List<Flashcard> cards;
    private final String error;
    private final boolean failed;

    private UploadNotesState(List<Flashcard> cards, String error, boolean failed) {
        this.cards = cards;
        this.error = error;
        this.failed = failed;
    }

    public static UploadNotesState ready(List<Flashcard> cards) {
        return new UploadNotesState(List.copyOf(cards), null, false);
    }

    public static UploadNotesState failed(String message) {
        return new UploadNotesState(List.of(), message, true);
    }

    public List<Flashcard> getCards() { return cards; }
    public String getError() { return error; }
    public boolean hasFailed() { return failed; }
}
