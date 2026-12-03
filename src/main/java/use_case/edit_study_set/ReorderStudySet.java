package use_case.edit_study_set;

import entity.StudySet;
import java.util.List;

final class ReorderStudySet extends StudySetEdit<ReorderStudySetStore> {
  ReorderStudySet(ReorderStudySetStore store, EditStudySetOutputBoundary presenter) {
    super(store, presenter);
  }

  @Override void apply(EditStudySetInputData input, List<StudySet> sets, int index, StudySet target) {
    int delta = input.getDelta();
    if (input.getAction() == EditStudySetAction.MOVE_UP) {
      if (index == 0) { presenter.prepareFailView("This study set is already at the top of the list."); return; }
      delta = -1;
    } else if (input.getAction() == EditStudySetAction.MOVE_DOWN) {
      if (index == sets.size() - 1) {
        presenter.prepareFailView("This study set is already at the bottom of the list.");
        return;
      }
      delta = 1;
    }
    dataAccess.move(input.getUserId(), target.getId(), index + delta);
    report(input, target, target.getName());
  }
}
