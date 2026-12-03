package use_case.upload_notes;

import entity.Flashcard;
<<<<<<< HEAD
import java.io.IOException;
import java.util.List;

public interface QuestionGenerator {
=======

import java.io.IOException;
import java.util.List;

/**
 * Generates flashcards from the text of lecture notes, for example by asking an AI
 * service. The Upload Notes use case depends on this interface, not on a specific API.
 */
public interface QuestionGenerator {
    /**
     * Generates flashcards from lecture notes.
     *
     * @param notes the text of the notes
     * @return the generated flashcards, or an empty list if the notes teach nothing to ask about
     * @throws IOException          if the flashcards cannot be generated
     * @throws InterruptedException if generating is interrupted
     */
>>>>>>> main
    List<Flashcard> generate(String notes) throws IOException, InterruptedException;
}
