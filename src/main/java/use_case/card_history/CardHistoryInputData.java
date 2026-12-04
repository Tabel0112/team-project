package use_case.card_history;

public final class CardHistoryInputData {
  private final String studySetId;

  public CardHistoryInputData(String studySetId) {
    this.studySetId = studySetId;
  }

  public String getStudySetId() {
    return studySetId;
  }
}
