package use_case.edit_study_set;

/**
 * The data the Edit Study Set use case needs to run.
 */
public class EditStudySetInputData {
  private final String userId;
  private final String studySetId;
  private final EditSetAction action;
  private final String newName;
  private final int delta;

  /**
   * Creates input data.
   *
   * @param userId     the id of the logged-in user
   * @param studySetId the id of the study set to edit
   * @param action     the editing option the user chose
   * @param newName    the new name, as typed; only used by {@link EditSetAction#RENAME}
   */
  public EditStudySetInputData(String userId, String studySetId,
                               EditSetAction action, String newName) {
    this(userId, studySetId, action, newName, 0);
  }

  public EditStudySetInputData(String userId, String studySetId, int delta) {
    this(userId, studySetId, EditSetAction.MOVE_BY, null, delta);
  }

  public int getDelta() { return delta; }

  private EditStudySetInputData(String userId, String studySetId, EditSetAction action,
                               String newName, int delta) {
    this.delta = delta;
    this.userId = userId;
    this.studySetId = studySetId;
    this.action = action;
    this.newName = newName;
  }

  /**
   * Returns the user id.
   *
   * @return the id of the logged-in user
   */
  public String getUserId() {
    return userId;
  }

  /**
   * Returns the id of the study set to edit.
   *
   * @return the study set's id
   */
  public String getStudySetId() {
    return studySetId;
  }

  /**
   * Returns the chosen editing option.
   *
   * @return the action to perform
   */
  public EditSetAction getAction() {
    return action;
  }

  /**
   * Returns the new name.
   *
   * @return the new name as typed, or null if the action is not a rename
   */
  public String getNewName() {
    return newName;
  }
}