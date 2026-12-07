package use_case.upload_notes;

/**
 * The input boundary for the Generate Flashcards from Lecture Notes use case (Use Case 2).
 */
public interface UploadNotesInputBoundary {
    /** The largest PDF, in mebibytes, that can be uploaded. */
    int MAX_MIB = 10;

    /**
     * Reads a PDF of lecture notes and generates flashcards from its text (steps 2-5).
     *
     * @param input the selected PDF
     */
    void generate(UploadNotesInputData input);
}
