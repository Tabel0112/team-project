package use_case.save_study_set;
/** The data the Save Study Set use case needs: the user and the study set to save. */
public final class SaveStudySetInputData {
  public final String userId;
  public final String setId;
  public SaveStudySetInputData(String userId, String setId) { this.userId = userId; this.setId = setId; }
}
