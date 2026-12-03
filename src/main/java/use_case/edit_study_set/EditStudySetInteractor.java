package use_case.edit_study_set;

import java.util.EnumMap;
import java.util.Map;

/** Routes an edit request to the corresponding study set use case. */
public final class EditStudySetInteractor implements EditStudySetInputBoundary {
  private final Map<EditStudySetAction, EditStudySetInputBoundary> operations = new EnumMap<>(EditStudySetAction.class);
  private final EditStudySetOutputBoundary presenter;

  public EditStudySetInteractor(EditStudySetDataAccessInterface store, EditStudySetOutputBoundary presenter) {
    this.presenter = presenter;
    ReorderStudySet reorder = new ReorderStudySet(store, presenter);
    operations.put(EditStudySetAction.DELETE, new DeleteStudySet(store, presenter));
    operations.put(EditStudySetAction.RENAME, new RenameStudySet(store, presenter));
    operations.put(EditStudySetAction.MOVE_BY, reorder);
    operations.put(EditStudySetAction.MOVE_UP, reorder);
    operations.put(EditStudySetAction.MOVE_DOWN, reorder);
  }

  @Override public void execute(EditStudySetInputData input) {
    EditStudySetInputBoundary operation = operations.get(input.getAction());
    if (operation == null) {
      presenter.prepareFailView(input.getUserId() == null || input.getUserId().isBlank()
          ? "You must be logged in to edit a study set." : "Please choose an editing option.");
      return;
    }
    operation.execute(input);
  }
}
