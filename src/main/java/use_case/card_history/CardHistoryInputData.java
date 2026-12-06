package use_case.card_history;

/** The data the Card History use case needs: the study set whose flashcard changes to undo or redo. */
public final class CardHistoryInputData {
  private final String studySetId;

  public CardHistoryInputData(String studySetId) {
    this.studySetId = studySetId;
  }

  public String getStudySetId() {
    return studySetId;
  }
}
