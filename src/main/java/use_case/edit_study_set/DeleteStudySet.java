package use_case.edit_study_set;

import entity.StudySet;
import java.util.List;

final class DeleteStudySet extends StudySetEdit<DeleteStudySetStore> {
  DeleteStudySet(DeleteStudySetStore store, EditStudySetOutputBoundary presenter) {
    super(store, presenter);
  }

  @Override void apply(EditStudySetInputData input, List<StudySet> sets, int index, StudySet target) {
    dataAccess.delete(input.getUserId(), target.getId());
    report(input, target, target.getName());
  }
}
