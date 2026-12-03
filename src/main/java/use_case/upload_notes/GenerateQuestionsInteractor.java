package use_case.upload_notes;

import entity.Flashcard;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public final class GenerateQuestionsInteractor implements GenerateQuestions {
    private final UploadNotesInteractor notes;
    private final QuestionGenerator generator;

    public GenerateQuestionsInteractor(UploadNotesInteractor notes, QuestionGenerator generator) {
        this.notes = notes;
        this.generator = generator;
    }

    @Override public List<Flashcard> execute(Path pdf) throws IOException, InterruptedException {
        return generator.generate(notes.execute(pdf));
    }
}
