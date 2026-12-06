package use_case.create_study_set;

import entity.Flashcard;
import java.util.List;

/**
 * The data the Create Study Set use case needs to run.
 */
public class CreateStudySetInputData {
  private final String userId;
  private final String name;
  private final List<Flashcard> cards;
  private final boolean fromNotes;

  /**
   * Creates input data.
   *
   * @param userId the id of the logged-in user
   * @param name   the requested study set name, as typed
   */
  public CreateStudySetInputData(String userId, String name) {
    this(userId, name, List.of(), false);
  }

  public static CreateStudySetInputData fromNotes(String userId, String name, List<Flashcard> cards) {
    return new CreateStudySetInputData(userId, name, cards, true);
  }

  private CreateStudySetInputData(String userId, String name, List<Flashcard> cards, boolean fromNotes) {
    this.cards = List.copyOf(cards);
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

  public List<Flashcard> getCards() { return cards; }
}