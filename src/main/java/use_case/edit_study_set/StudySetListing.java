package use_case.edit_study_set;

import entity.StudySet;
import java.util.List;

public interface StudySetListing {
  List<StudySet> getStudySets(String userId);
}
