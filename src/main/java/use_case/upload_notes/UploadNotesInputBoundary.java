package use_case.upload_notes;

import entity.Flashcard;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * The input boundary for the Generate Flashcards from Lecture Notes use case (Use Case 2).
 */
public interface UploadNotesInputBoundary {
    /** The largest PDF, in mebibytes, that can be uploaded. */
    int MAX_MIB = 10;

    /**
     * Reads a PDF of lecture notes and generates flashcards from its text (steps 2-5).
     *
     * @param file the selected PDF
     */
    List<Flashcard> generate(Path file) throws IOException, InterruptedException;

    default void generate(UploadNotesInputData input, UploadNotesOutputBoundary output) {
        try {
            output.prepareSuccessView(new UploadNotesOutputData(generate(input.getFile())));
        } catch (IOException | InterruptedException failure) {
            if (failure instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            output.prepareFailView(failure.getMessage());
        }
    }
}