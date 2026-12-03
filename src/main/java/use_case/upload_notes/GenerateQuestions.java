package use_case.upload_notes;

import entity.Flashcard;
import java.io.IOException;
import java.util.List;
import java.nio.file.Path;

public interface GenerateQuestions {
    int MAX_MIB = 10;

    List<Flashcard> execute(Path pdf) throws IOException, InterruptedException;
}
