package view;

import interface_adapter.add_flashcard.AddFlashcardController;
import interface_adapter.add_flashcard.AddCardState;
import interface_adapter.add_flashcard.AddFlashcardViewModel;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.function.Supplier;

/**
 * The View with the form for adding a flashcard to the open study set.
 */
public class AddFlashcardView extends JPanel implements PropertyChangeListener {
  public static final String VIEW_NAME = AddFlashcardViewModel.VIEW_NAME;

  private final AddFlashcardViewModel viewModel;
  private final JTextArea questionArea = new JTextArea(4, 40);
  private final JTextArea answerArea = new JTextArea(4, 40);
  private final DraftHistory history = new DraftHistory(questionArea, answerArea);
  private final JLabel errorLabel = new JLabel(" ");
  private AddFlashcardController controller;

  /**
   * Builds the view and connects its buttons.
   *
   * <p>The controller is supplied afterwards with {@link #setController}.
   *
   * @param viewModel         the view model to listen to
   * @param currentStudySetId supplies the id of the open study set
   * @param onCancel          run when the user clicks Cancel
   */
  public AddFlashcardView(AddFlashcardViewModel viewModel,
                          Supplier<String> currentStudySetId,
                          Runnable onCancel) {
    this.viewModel = viewModel;
    viewModel.addPropertyChangeListener(this);

    final JButton add = new JButton("Add");
    final JButton cancel = new JButton("Cancel");
    final EditorForm form = new EditorForm(this, new JLabel("Add flashcard"));
    form.field("Question (front)", questionArea);
    form.field("Answer (back)", answerArea);
    history.bindShortcuts(this);
    form.controls(history);
    form.actions(errorLabel, add, cancel);

    add.addActionListener(e -> {
      final AddCardState state = viewModel.getState();
      state.setQuestion(questionArea.getText());
      state.setAnswer(answerArea.getText());
      controller.execute(currentStudySetId.get(), state.getQuestion(), state.getAnswer());
    });
    cancel.addActionListener(e -> {          // extension 4a: nothing is added
      viewModel.getState().clear();
      viewModel.firePropertyChanged();
      onCancel.run();
    });
  }

  /**
   * Sets the controller that handles the Add button.
   *
   * @param controller the controller to call when the user clicks Add
   */
  public void setController(AddFlashcardController controller) {
    this.controller = controller;
  }

  /**
   * Shows the form's text and any error from the current state.
   *
   * @param evt the change event from the view model
   */
  @Override
  public void propertyChange(PropertyChangeEvent evt) {
    final AddCardState state = viewModel.getState();
    if (state.getErrorMessage() == null) {
      questionArea.setText(state.getQuestion());
      answerArea.setText(state.getAnswer());
      history.reset();
    }
    errorLabel.setText(state.getErrorMessage() == null ? " " : state.getErrorMessage());
  }
}
