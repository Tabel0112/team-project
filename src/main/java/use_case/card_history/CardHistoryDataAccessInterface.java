package use_case.card_history;

import entity.StudySet;

/** The storage operation the Card History (undo/redo) use case needs: finding a study set. */
public interface CardHistoryDataAccessInterface {
  StudySet getStudySetById(String studySetId);
}
