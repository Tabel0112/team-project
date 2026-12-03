package use_case.edit_study_set;

import entity.StudySet;
import java.util.List;
import java.util.ArrayList;

/** Common ownership checks and presentation for a single collection edit. */
abstract class StudySetEdit<S extends StudySetListing> implements EditStudySetInputBoundary {
  final S dataAccess;
  final EditStudySetOutputBoundary presenter;

  StudySetEdit(S dataAccess, EditStudySetOutputBoundary presenter) {
    this.dataAccess = dataAccess;
    this.presenter = presenter;
  }

  @Override public final void execute(EditStudySetInputData inputData) {
    final String userId = inputData.getUserId();
    if (userId == null || userId.isBlank()) {
      presenter.prepareFailView("You must be logged in to edit a study set.");
      return;
    }

    final List<StudySet> studySets = dataAccess.getStudySets(userId);
    final int index = indexOf(studySets, inputData.getStudySetId());
    if (index < 0) {
      presenter.prepareFailView("That study set could not be found.");
      return;
    }
    final StudySet target = studySets.get(index);
    apply(inputData, studySets, index, target);
  }

  abstract void apply(EditStudySetInputData inputData, List<StudySet> studySets, int index, StudySet target);

  final void report(EditStudySetInputData inputData, StudySet target, String resultName) {
    String userId = inputData.getUserId();
    final List<EditStudySetOutputData.Item> items = new ArrayList<>();
    for (StudySet studySet : dataAccess.getStudySets(userId)) {
      items.add(new EditStudySetOutputData.Item(
          studySet.getId(), studySet.getName(), studySet.getCardsList().size()));
    }
    presenter.prepareSuccessView(new EditStudySetOutputData(
        inputData.getAction(), target.getId(), resultName, items));
  }

  private static int indexOf(List<StudySet> studySets, String studySetId) {
    for (int i = 0; i < studySets.size(); i++) {
      if (studySets.get(i).getId().equals(studySetId)) {
        return i;
      }
    }
    return -1;
  }

}
