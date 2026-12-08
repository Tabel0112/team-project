package use_case.upload_notes;

import entity.Flashcard;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The Interactor for the Generate Flashcards from Lecture Notes use case (Use Case 2).
 * It checks and reads the PDF, then generates flashcards from its text.
 */
public final class UploadNotesInteractor implements UploadNotesInputBoundary {
    private final PdfTextReader reader;
    private final QuestionGenerator generator;

    private final UploadNotesOutputBoundary output;

    /**
     * Creates the interactor.
     *
     * @param reader    extracts the text from a PDF
     * @param generator generates flashcards from the text
     * @param output    presents the results of the use case
     */
    public UploadNotesInteractor(PdfTextReader reader, QuestionGenerator generator,
                                UploadNotesOutputBoundary output) {
        this.reader = reader;
        this.generator = generator;
        this.output = output;
    }

    @Override
    public void generate(UploadNotesInputData input) {
        try {
            final List<UploadNotesOutputData.Card> cards = new ArrayList<>();
            for (Flashcard card : generate(input.getFile())) {
                cards.add(new UploadNotesOutputData.Card(card.getQuestion(), card.getAnswer()));
            }
            output.prepareSuccessView(new UploadNotesOutputData(cards));
        } catch (IOException | InterruptedException failure) {
            if (failure instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            output.prepareFailView(failure.getMessage());
        }
    }

    /**
     * Reads a PDF of lecture notes and generates flashcards from its text.
     *
     * @param file the selected PDF
     * @return the generated flashcards, for the user to review
     * @throws IOException          if the file cannot be read or flashcards cannot be generated
     * @throws InterruptedException if generating is interrupted
     */
    private List<Flashcard> generate(Path file) throws IOException, InterruptedException {
        return generator.generate(execute(file));                     // steps 3-4
    }

    /**
     * Checks that the file is a readable, non-empty PDF within the size limit, and
     * returns its text (step 2, extension 2a).
     *
     * @param file the PDF the user chose
     * @return the text of the PDF, without leading or trailing whitespace
     * @throws IOException if the file is not a suitable PDF or has no readable text
     */
    public String execute(Path file) throws IOException {
        if (!Files.isRegularFile(file) || !Files.isReadable(file)) {
            throw new IOException("Choose a readable file.");
        }
        if (!file.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new IOException("Choose a PDF file.");
        }
        long size = Files.size(file);
        if (size == 0) {
            throw new IOException("The selected file is empty.");
        }
        if (size > MAX_MIB * 1024L * 1024) {
            throw new IOException("Choose a PDF of " + MAX_MIB + " MiB or smaller.");
        }
        String text = reader.read(file).strip();
        if (text.isEmpty()) {
            throw new IOException("No readable text was found. Choose a PDF with selectable text.");
        }
        return text;
    }
}
