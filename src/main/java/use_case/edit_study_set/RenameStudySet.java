package use_case.edit_study_set;

import entity.StudySet;
import java.util.List;

final class RenameStudySet extends StudySetEdit<RenameStudySetStore> {
  RenameStudySet(RenameStudySetStore store, EditStudySetOutputBoundary presenter) {
    super(store, presenter);
  }

  @Override void apply(EditStudySetInputData input, List<StudySet> sets, int index, StudySet target) {
    String name = input.getNewName() == null ? "" : input.getNewName().trim();
    String problem = nameProblem(sets, target, name);
    if (problem != null) { presenter.prepareFailView(problem); return; }
    dataAccess.rename(input.getUserId(), target.getId(), name);
    report(input, target, name);
  }
  /**
   * Checks a new name for the given study set.
   *
   * @return a message describing the problem, or null if the name is fine
   */
  private static String nameProblem(List<StudySet> studySets, StudySet target, String newName) {
    if (newName.isEmpty()) {
      return "Please enter a name for your study set.";
    }
    for (StudySet other : studySets) {
      if (!other.getId().equals(target.getId()) && other.getName().equalsIgnoreCase(newName)) {
        return "You already have a study set named \"" + newName
            + "\". Please choose a different name.";
      }
    }
    return null;
  }
}