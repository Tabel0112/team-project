package use_case.card_history;

public final class CardHistoryOutputData {
  private final String studySetId;
  private final int cardCount;

  public CardHistoryOutputData(String studySetId, int cardCount) {
    this.studySetId = studySetId;
    this.cardCount = cardCount;
  }

  public String getStudySetId() {
    return studySetId;
  }

  public int getCardCount() {
    return cardCount;
  }
}
