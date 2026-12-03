package data_access;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import use_case.upload_notes.PdfTextReader;
import use_case.upload_notes.UploadNotesInputBoundary;

/** Validates a local PDF before delegating text extraction. */
public final class ValidatedPdfTextReader implements PdfTextReader {
    private final PdfTextReader reader;

    public ValidatedPdfTextReader(PdfTextReader reader) {
        this.reader = reader;
    }

    /**
     * Checks that the file is a readable, non-empty PDF within the size limit, and
     * returns its text (step 2, extension 2a).
     *
     * @param file the PDF the user chose
     * @return the text of the PDF, without leading or trailing whitespace
     * @throws IOException if the file is not a suitable PDF or has no readable text
     */
    @Override
    public String read(Path file) throws IOException {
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
        if (size > UploadNotesInputBoundary.MAX_MIB * 1024L * 1024) {
            throw new IOException("Choose a PDF of " + UploadNotesInputBoundary.MAX_MIB + " MiB or smaller.");
        }
        String text = reader.read(file).strip();
        if (text.isEmpty()) {
            throw new IOException("No readable text was found. Choose a PDF with selectable text.");
        }
        return text;
    }
}
