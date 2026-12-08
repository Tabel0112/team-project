package use_case.show_cards;

/**
 * The data the View Flashcards use case needs to run.
 */
public class ShowCardsInputData {
  private final String studySetId;

  /**
   * Creates input data.
   *
   * @param studySetId the id of the study set whose flashcards to show
   */
  public ShowCardsInputData(String studySetId) {
    this.studySetId = studySetId;
  }

  /**
   * Returns the study set id.
   *
   * @return the id of the study set whose flashcards to show
   */
  public String getStudySetId() { return studySetId; }
}
