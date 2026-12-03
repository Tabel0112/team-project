package use_case.upload_notes;

import entity.Flashcard;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

/**
 * The Interactor for the Generate Flashcards from Lecture Notes use case (Use Case 2).
 * It reads the PDF, then generates flashcards from its text.
 */
public final class UploadNotesInteractor implements UploadNotesInputBoundary {
    private final PdfTextReader reader;
    private final QuestionGenerator generator;

    /**
     * Creates the interactor.
     *
     * @param reader    extracts the text from a PDF
     * @param generator generates flashcards from the text
     */
    public UploadNotesInteractor(PdfTextReader reader, QuestionGenerator generator) {
        this.reader = reader;
        this.generator = generator;
    }

    /**
     * Reads a PDF of lecture notes and generates flashcards from its text.
     *
     * @param file the PDF the user chose
     * @return the generated flashcards, for the user to review
     * @throws IOException          if the file cannot be read or flashcards cannot be generated
     * @throws InterruptedException if generating is interrupted
     */
    @Override
    public List<Flashcard> generate(Path file) throws IOException, InterruptedException {
        return generator.generate(reader.read(file));
    }
}
