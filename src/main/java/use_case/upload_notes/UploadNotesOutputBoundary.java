package use_case.upload_notes;

public interface UploadNotesOutputBoundary {
    void prepareSuccessView(UploadNotesOutputData result);
    void prepareFailView(String message);
}
