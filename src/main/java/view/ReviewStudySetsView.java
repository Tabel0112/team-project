 package view;

import interface_adapter.create_study_set.CreateStudySetState;
import interface_adapter.create_study_set.CreateStudySetViewModel;
import interface_adapter.practice_study_set.PracticeStudySetController;
import interface_adapter.practice_study_set.PracticeStudySetViewModel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.function.Supplier;

/**
 * The first view in the Review tab: lists the user's study sets, each with a
 * Review button that starts practising it.
 *
 * <p>The list comes from the study set list's view model, which the create, add
 * and delete use cases already keep up to date.
 */
public class ReviewStudySetsView extends JPanel implements PropertyChangeListener {
  public static final String VIEW_NAME = "review study sets";

  private final CreateStudySetViewModel studySetListViewModel;
  private final PracticeStudySetViewModel practiceViewModel;
  private final Supplier<String> currentUserId;
  private final JPanel rows = new StudySetListPanel();
  private final StudySetRows listRows = new StudySetRows(rows,
      "You have no study sets yet. Create one in the Study sets tab.");
  private boolean listDirty = true;
  private final JLabel errorLabel = new JLabel(" ");
  private final JCheckBox shuffleBox = new JCheckBox("Shuffle flashcards");
  private PracticeStudySetController controller;

  /**
   * Builds the view. The controller is supplied afterwards with {@link #setController}.
   *
   * @param studySetListViewModel holds the user's study sets
   * @param practiceViewModel     holds any error from starting a practice session
   * @param currentUserId         supplies the id of the logged-in user
   */
  public ReviewStudySetsView(CreateStudySetViewModel studySetListViewModel,
                             PracticeStudySetViewModel practiceViewModel,
                             Supplier<String> currentUserId) {
    this.studySetListViewModel = studySetListViewModel;
    this.practiceViewModel = practiceViewModel;
    this.currentUserId = currentUserId;
    studySetListViewModel.addPropertyChangeListener(this);
    practiceViewModel.addPropertyChangeListener(this);

    setLayout(new BorderLayout(0, 8));
    setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

    final JLabel title = StudyStyle.heading("Choose a Study Set to Review", 22);

    errorLabel.setForeground(Color.RED);

    final JPanel header = new JPanel(new BorderLayout());
    header.add(title, BorderLayout.NORTH);
    header.add(shuffleBox, BorderLayout.CENTER);
    header.add(errorLabel, BorderLayout.SOUTH);

    final JPanel rowsHolder = new JPanel(new BorderLayout());    // keeps rows at the top
    rowsHolder.add(rows, BorderLayout.NORTH);

    add(header, BorderLayout.NORTH);
    add(new StudySetScrollPane(rowsHolder), BorderLayout.CENTER);
    addHierarchyListener(event -> {
      if ((event.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0
          && isShowing() && listDirty) {
        showStudySets();
      }
    });
  }

  /**
   * Sets the controller that handles the Review buttons.
   *
   * @param controller the controller to call when the user clicks Review
   */
  public void setController(PracticeStudySetController controller) {
    this.controller = controller;
  }

  /**
   * Refreshes the list of study sets, and shows any error from starting a session.
   *
   * @param evt the change event from either view model
   */
  @Override
  public void propertyChange(PropertyChangeEvent evt) {
    final String error = practiceViewModel.getState().getErrorMessage();
    errorLabel.setText(error == null ? " " : error);
    if (evt.getSource() == studySetListViewModel) {
      listDirty = true;
      if (isShowing()) { showStudySets(); }
    }
  }

  private void showStudySets() {
    listDirty = false;
    listRows.update(studySetListViewModel.getState().getStudySets(), this::createRow);
  }

  private Component createRow(CreateStudySetState.Item item) {
    final int count = item.getCardCount();
    // A count below 0 means the set's cards haven't been loaded from the cloud yet.
    final String countText = count < 0 ? ""
        : "  (" + count + (count == 1 ? " flashcard)" : " flashcards)");
    final JLabel label = new JLabel(item.getName() + countText);

    final JButton review = new JButton("Review");
    review.addActionListener(                                          // step 1, extension 2b
        e -> controller.start(currentUserId.get(), item.getId(), shuffleBox.isSelected()));

    final JPanel row = new JPanel(new BorderLayout(12, 0)) {
      @Override public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
      }
    };
    row.setBackground(Color.WHITE);
    row.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(Color.LIGHT_GRAY),
        BorderFactory.createEmptyBorder(9, 14, 9, 14)));
    row.add(label, BorderLayout.CENTER);
    row.add(review, BorderLayout.EAST);
    row.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0), row.getBorder()));
    return row;
  }
}
