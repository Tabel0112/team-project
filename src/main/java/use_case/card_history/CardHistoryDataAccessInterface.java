package use_case.card_history;

import entity.StudySet;

public interface CardHistoryDataAccessInterface {
  StudySet getStudySetById(String studySetId);
}
