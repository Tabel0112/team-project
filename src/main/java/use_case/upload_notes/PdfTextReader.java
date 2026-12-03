package use_case.upload_notes;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Extracts the text from a PDF. The Upload Notes use case depends on this
 * interface, not on a specific PDF library.
 */
public interface PdfTextReader {
    /**
     * Reads the text of a PDF.
     *
     * @param file the PDF to read
     * @return the PDF's text
     * @throws IOException if the PDF cannot be read
     */
    String read(Path file) throws IOException;
}
