package interface_adapter.upload_notes;

import entity.Flashcard;
import use_case.upload_notes.UploadNotesInputBoundary;
import use_case.upload_notes.UploadNotesInputData;
import use_case.upload_notes.UploadNotesOutputBoundary;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * The Controller for the Generate Flashcards from Lecture Notes use case (Use Case 2).
 */
public class UploadNotesController {
    private final UploadNotesInputBoundary interactor;

    /**
     * Creates the controller.
     *
     * @param interactor the use case to call
     */
    public UploadNotesController(UploadNotesInputBoundary interactor) {
        this.interactor = interactor;
    }

    /**
     * Asks the use case to generate flashcards from a PDF of lecture notes.
     *
     * @param file the PDF the user chose
     * @return the generated flashcards, for the user to review
     * @throws IOException          if the file cannot be read or flashcards cannot be generated
     * @throws InterruptedException if generating is interrupted
     */
    public List<Flashcard> generate(Path file) throws IOException, InterruptedException {
        return interactor.generate(file);
    }

    /**
     * Returns the largest PDF that can be uploaded.
     *
     * @return the size limit in mebibytes
     */
    public int maxFileSizeMib() {
        return UploadNotesInputBoundary.MAX_MIB;
    }

    public void generate(Path file, UploadNotesOutputBoundary output) {
        interactor.generate(new UploadNotesInputData(file), output);
    }
}