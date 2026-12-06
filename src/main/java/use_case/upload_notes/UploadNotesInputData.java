package use_case.upload_notes;

import java.nio.file.Path;

/** The PDF selected for question generation. */
public final class UploadNotesInputData {
    private final Path file;

    public UploadNotesInputData(Path file) {
        this.file = file;
    }

    public Path getFile() {
        return file;
    }
}
