package app;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import view.StudyStyle;


/**
 * Starts the Flashcards application.
 */
public class Main {
  /**
   * Builds the application and shows its window.
   *
   * @param args unused command-line arguments
   */
  public static void main(String[] args) {
    SwingUtilities.invokeLater(Main::createAndShowWindow);
  }

  private static void createAndShowWindow() {
    StudyStyle.install();

    final AppBuilder appBuilder = new AppBuilder();
    final JFrame application = appBuilder
        .addCreateStudySetView()
        .addStudySetView()
        .addAddFlashcardView()
        .addViewFlashcardsView()
        .addEditFlashcardView()
        .addEditStudySetView()
        .addReviewViews()
        .addCreateStudySetUseCase()
        .addAddFlashcardUseCase()
        .addViewFlashcardsUseCase()
        .addEditFlashcardUseCase()
        .addDeleteFlashcardUseCase()
        .addEditStudySetUseCase()
        .addReorderFlashcardsUseCase()
        .build();

    application.setLocationRelativeTo(null);
    WindowBounds.install(application);
    application.setVisible(true);
  }
}
