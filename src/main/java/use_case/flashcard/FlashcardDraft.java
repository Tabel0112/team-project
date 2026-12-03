package use_case.flashcard;

/** Normalized form input shared by the add and edit use cases. */
public final class FlashcardDraft {
  private final String question;
  private final String answer;

  public FlashcardDraft(String question, String answer) {
    this.question = normalize(question);
    this.answer = normalize(answer);
  }

  private static String normalize(String text) { return text == null ? "" : text.trim(); }

  public String getQuestion() { return question; }
  public String getAnswer() { return answer; }

  public String validationError() {
    if (question.isEmpty()) { return "Please enter a question for the front of the flashcard."; }
    if (answer.isEmpty()) { return "Please enter an answer for the back of the flashcard."; }
    return null;
  }
}
