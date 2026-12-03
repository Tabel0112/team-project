package use_case.upload_notes;

import entity.Flashcard;
import java.io.IOException;
import java.util.List;

public interface QuestionGenerator {
    List<Flashcard> generate(String notes) throws IOException, InterruptedException;
}
