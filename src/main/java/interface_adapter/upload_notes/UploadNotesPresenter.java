package interface_adapter.upload_notes;

import java.util.concurrent.Executor;
import use_case.upload_notes.UploadNotesOutputBoundary;
import use_case.upload_notes.UploadNotesOutputData;

/** Publishes generated cards or an error message to the view model on the UI thread. */
public final class UploadNotesPresenter implements UploadNotesOutputBoundary {
    private final UploadNotesViewModel model;
    private final Executor uiThread;

    public UploadNotesPresenter(UploadNotesViewModel model, Executor uiThread) {
        this.model = model;
        this.uiThread = uiThread;
    }

    public void prepareSuccessView(UploadNotesOutputData result) {
        uiThread.execute(() -> model.setState(UploadNotesState.ready(result.getCards())));
    }

    public void prepareFailView(String message) {
        uiThread.execute(() -> model.setState(UploadNotesState.failed(message)));
    }
}
