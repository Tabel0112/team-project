package interface_adapter.practice_study_set;

/**
 * The data shown while practising a study set: the current flashcard and its
 * place in the session, which side of it is up, and the end-of-session summary.
 */
public class PracticeState {
  private String studySetName = "";
  private String question = "";
  private String answer = "";
  private int cardNumber = 0;
  private int cardCount = 0;
  private String resultLabel = "";
  private boolean hasPrevious = false;
  private boolean hasNext = false;
  private boolean answerShowing = false;

  private int gotItCount = 0;
  private int stillLearningCount = 0;

  private String errorMessage = null;

  /**
   * Creates an empty state.
   */
  public PracticeState() { }

  /**
   * Shows a flashcard with its question side up.
   *
   * @param studySetName the name of the study set being practised
   * @param question     the flashcard's question
   * @param answer       the flashcard's answer
   * @param cardNumber   the flashcard's position, starting at 1
   * @param cardCount    the number of flashcards in the session
   * @param resultLabel  how the flashcard was marked, or an empty string if not marked
   * @param hasPrevious  whether there is a flashcard before this one
   * @param hasNext      whether there is a flashcard after this one
   */
  public void showCard(String studySetName, String question, String answer, int cardNumber,
                       int cardCount, String resultLabel, boolean hasPrevious, boolean hasNext) {
    this.studySetName = studySetName;
    this.question = question;
    this.answer = answer;
    this.cardNumber = cardNumber;
    this.cardCount = cardCount;
    this.resultLabel = resultLabel;
    this.hasPrevious = hasPrevious;
    this.hasNext = hasNext;
    this.answerShowing = false;
    this.errorMessage = null;
  }

  /**
   * Shows the end-of-session summary.
   *
   * @param studySetName       the name of the study set that was practised
   * @param gotItCount         how many flashcards were marked "Got it"
   * @param stillLearningCount how many flashcards were marked "Still learning"
   * @param cardCount          how many flashcards were in the session
   */
  public void showSummary(String studySetName, int gotItCount, int stillLearningCount,
                          int cardCount) {
    this.studySetName = studySetName;
    this.gotItCount = gotItCount;
    this.stillLearningCount = stillLearningCount;
    this.cardCount = cardCount;
    this.errorMessage = null;
  }

  /**
   * Turns the current flashcard over: shows the answer if the question is showing,
   * or the question if the answer is showing.
   */
  public void flip() { answerShowing = !answerShowing; }

  /**
   * Ends any session and clears any error, for example when the user logs out.
   */
  public void clear() {
    showCard("", "", "", 0, 0, "", false, false);
    showSummary("", 0, 0, 0);
  }

  /**
   * Returns the study set's name.
   *
   * @return the name of the study set being practised
   */
  public String getStudySetName() { return studySetName; }

  /**
   * Returns the question.
   *
   * @return the current flashcard's question
   */
  public String getQuestion() { return question; }

  /**
   * Returns the answer.
   *
   * @return the current flashcard's answer
   */
  public String getAnswer() { return answer; }

  /**
   * Returns the current flashcard's position.
   *
   * @return the position of the current flashcard, starting at 1, or 0 if no session
   */
  public int getCardNumber() { return cardNumber; }

  /**
   * Returns the number of flashcards in the session.
   *
   * @return how many flashcards are being practised
   */
  public int getCardCount() { return cardCount; }

  /**
   * Returns how the current flashcard was marked.
   *
   * @return a label such as "Marked: Got it", or an empty string if not marked
   */
  public String getResultLabel() { return resultLabel; }

  /**
   * Returns whether there is a previous flashcard.
   *
   * @return true if the current flashcard is not the first one
   */
  public boolean hasPrevious() { return hasPrevious; }

  /**
   * Returns whether there is a next flashcard.
   *
   * @return true if the current flashcard is not the last one
   */
  public boolean hasNext() { return hasNext; }

  /**
   * Checks whether the current flashcard's answer is showing.
   *
   * @return true if the answer is showing, false if the question is
   */
  public boolean isAnswerShowing() { return answerShowing; }

  /**
   * Returns the "Got it" count for the summary.
   *
   * @return how many flashcards were marked "Got it"
   */
  public int getGotItCount() { return gotItCount; }

  /**
   * Returns the "Still learning" count for the summary.
   *
   * @return how many flashcards were marked "Still learning"
   */
  public int getStillLearningCount() { return stillLearningCount; }

  /**
   * Returns the error message.
   *
   * @return the error to display, or null if there is none
   */
  public String getErrorMessage() { return errorMessage; }

  /**
   * Sets the error message.
   *
   * @param errorMessage the error to display, or null to clear it
   */
  public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}
