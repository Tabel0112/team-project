package view;

import interface_adapter.practice_study_set.PracticeStudySetController;
import interface_adapter.practice_study_set.PracticeState;
import interface_adapter.practice_study_set.PracticeStudySetViewModel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * The View shown at the end of a practice session: how many flashcards were
 * marked "Got it" and "Still learning", with the option to practise the missed ones.
 */
public class PracticeSummaryView extends JPanel implements PropertyChangeListener {
  public static final String VIEW_NAME = PracticeStudySetViewModel.SUMMARY_VIEW_NAME;

  private final PracticeStudySetViewModel viewModel;
  private final JLabel titleLabel = new JLabel(" ");
  private final JLabel gotItLabel = new JLabel(" ");
  private final JLabel stillLearningLabel = new JLabel(" ");
  private final JLabel notMarkedLabel = new JLabel(" ");
  private final JLabel errorLabel = new JLabel(" ");
  private final JButton practiceMissedButton = new JButton("Practice missed cards");
  private PracticeStudySetController controller;

  /**
   * Builds the view. The controller is supplied afterwards with {@link #setController}.
   *
   * @param viewModel the view model to listen to
   * @param onBack    run when the user clicks Back to study sets
   */
  public PracticeSummaryView(PracticeStudySetViewModel viewModel, Runnable onBack) {
    this.viewModel = viewModel;
    viewModel.addPropertyChangeListener(this);

    practiceMissedButton.addActionListener(e -> controller.practiceMissedCards());  // 8a
    final JButton backButton = new JButton("Back to study sets");
    backButton.addActionListener(e -> onBack.run());

    setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
    setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
    StudyStyle.primary(practiceMissedButton);
    titleLabel.setForeground(StudyStyle.INK);
    titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 24f));
    gotItLabel.setFont(gotItLabel.getFont().deriveFont(16f));
    gotItLabel.setForeground(new Color(0, 110, 0));
    stillLearningLabel.setFont(stillLearningLabel.getFont().deriveFont(16f));
    stillLearningLabel.setForeground(new Color(170, 90, 0));
    errorLabel.setForeground(Color.RED);

    final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
    buttons.add(practiceMissedButton);
    buttons.add(backButton);

    for (JComponent component : new JComponent[] {titleLabel, gotItLabel, stillLearningLabel,
        notMarkedLabel, buttons, errorLabel}) {
      component.setAlignmentX(Component.CENTER_ALIGNMENT);
      add(component);
      add(Box.createVerticalStrut(10));
    }
  }

  /**
   * Sets the controller that handles the Practice missed cards button.
   *
   * @param controller the controller to call when the user practises the missed cards
   */
  public void setController(PracticeStudySetController controller) {
    this.controller = controller;
  }

  /**
   * Shows the counts from the end of the session.
   *
   * @param evt the change event from the view model
   */
  @Override
  public void propertyChange(PropertyChangeEvent evt) {
    final PracticeState state = viewModel.getState();
    final int gotIt = state.getGotItCount();
    final int stillLearning = state.getStillLearningCount();
    final int notMarked = state.getCardCount() - gotIt - stillLearning;

    titleLabel.setText("Session summary: " + state.getStudySetName());
    gotItLabel.setText("Got it: " + gotIt);
    stillLearningLabel.setText("Still learning: " + stillLearning);
    notMarkedLabel.setText(notMarked > 0 ? "Not marked: " + notMarked : " ");
    practiceMissedButton.setText("Practice missed cards (" + stillLearning + ")");
    practiceMissedButton.setEnabled(stillLearning > 0);
    errorLabel.setText(state.getErrorMessage() == null ? " " : state.getErrorMessage());
  }
}
