package use_case.create_study_set;

import java.util.List;

/**
 * The data the Create Study Set use case needs to run.
 */
public class CreateStudySetInputData {
  private final String userId;
  private final String name;
  private final List<String> questions;
  private final List<String> answers;
  private final boolean fromNotes;

  /**
   * Creates input data.
   *
   * @param userId the id of the logged-in user
   * @param name   the requested study set name, as typed
   */
  public CreateStudySetInputData(String userId, String name) {
    this(userId, name, List.of(), List.of(), false);
  }

  /**
   * Creates input data for a study set made from generated flashcards.
   *
   * @param userId    the id of the logged-in user
   * @param name      the title for the new study set
   * @param questions the flashcards' questions
   * @param answers   the flashcards' answers, in the same order as the questions
   * @return the input data
   */
  public static CreateStudySetInputData fromNotes(String userId, String name,
                                                  List<String> questions, List<String> answers) {
    return new CreateStudySetInputData(userId, name, questions, answers, true);
  }

  private CreateStudySetInputData(String userId, String name, List<String> questions,
                                  List<String> answers, boolean fromNotes) {
    this.questions = List.copyOf(questions);
    this.answers = List.copyOf(answers);
    this.fromNotes = fromNotes;
    this.userId = userId;
    this.name = name;
  }

  /**
   * Returns the user id.
   *
   * @return the id of the logged-in user
   */
  public String getUserId() { return userId; }

  /**
   * Returns the requested name.
   *
   * @return the study set name, as typed
   */
  public String getName() { return name; }
  public boolean isFromNotes() { return fromNotes; }

  /**
   * Returns the generated flashcards' questions.
   *
   * @return the questions, or an empty list
   */
  public List<String> getQuestions() { return questions; }

  /**
   * Returns the generated flashcards' answers.
   *
   * @return the answers, in the same order as the questions
   */
  public List<String> getAnswers() { return answers; }
}