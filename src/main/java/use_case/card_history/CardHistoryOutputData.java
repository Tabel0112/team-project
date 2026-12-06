package use_case.card_history;

/** The Output Data after an undo or redo: the study set and its new number of flashcards. */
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
