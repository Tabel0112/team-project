package interface_adapter.upload_notes;

import use_case.upload_notes.UploadNotesInputBoundary;
import use_case.upload_notes.UploadNotesInputData;

import java.nio.file.Path;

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
     * Returns the largest PDF that can be uploaded.
     *
     * @return the size limit in mebibytes
     */
    public int maxFileSizeMib() {
        return UploadNotesInputBoundary.MAX_MIB;
    }

    public void generate(Path file) {
        interactor.generate(new UploadNotesInputData(file));
    }
}