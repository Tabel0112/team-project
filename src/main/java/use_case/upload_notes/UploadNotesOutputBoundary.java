package use_case.upload_notes;

/** Reports generated flashcards or an error message to the presenter. */
public interface UploadNotesOutputBoundary {
    void prepareSuccessView(UploadNotesOutputData result);
    void prepareFailView(String message);
}
