package view;

import interface_adapter.study_set.StudySetState;
import interface_adapter.study_set.StudySetViewModel;
import interface_adapter.view_flashcards.ViewFlashcardsController;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Font;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * The View of the user's study sets.
 */
public class StudySetView extends JPanel implements PropertyChangeListener {
  public static final String VIEW_NAME = StudySetViewModel.VIEW_NAME;

  private final StudySetViewModel viewModel;
  private final JLabel nameLabel = new JLabel(" ", JLabel.CENTER);
  private final JLabel countLabel = new JLabel(" ", JLabel.CENTER);
  private final JLabel messageLabel = new JLabel(" ", JLabel.CENTER);
  private final JPanel navigation = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));

  public void setHistoryButtons(CardHistoryButtons controls) {
    controls.bindShortcuts(this);
    navigation.add(controls);
  }

  private ViewFlashcardsController viewFlashcardsController;

  /**
   * Builds the view.
   *
   * @param viewModel      the view model to listen to
   * @param onAddFlashcard run when the user clicks Add Flashcard
   * @param onBack         run when the user clicks Back
   */
  public StudySetView(StudySetViewModel viewModel, Runnable onAddFlashcard, Runnable onBack) {
    this.viewModel = viewModel;
    viewModel.addPropertyChangeListener(this);

    setLayout(new GridBagLayout());
    setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
    nameLabel.setForeground(Color.WHITE);
    nameLabel.setFont(nameLabel.getFont().deriveFont(Font.BOLD, 30f));
    countLabel.setForeground(StudyStyle.ON_INK_MUTED);
    messageLabel.setForeground(StudyStyle.INK);
    final JButton addFlashcard = new JButton("Add Flashcard");
    addFlashcard.addActionListener(e -> onAddFlashcard.run());
    // CardLayout can leave focus in the outgoing editor or transfer it to the login bar.
    addHierarchyListener(event -> {
      if ((event.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0 && isShowing()) {
        javax.swing.SwingUtilities.invokeLater(() -> {
          if (isShowing() && addFlashcard.isEnabled()) { addFlashcard.requestFocusInWindow(); }
        });
      }
    });

    final JButton viewFlashcards = new JButton("View Flashcards");
    viewFlashcards.addActionListener(
        e -> viewFlashcardsController.execute(viewModel.getState().getStudySetId()));

    final JButton back = new JButton("Back");
    back.addActionListener(e -> onBack.run());

    back.setMargin(new Insets(7, 16, 7, 16));
    navigation.add(back);

    final JPanel summary = new JPanel(new BorderLayout(0, 8));
    summary.setBackground(StudyStyle.INK);
    summary.setBorder(BorderFactory.createEmptyBorder(30, 28, 30, 28));
    summary.add(nameLabel, BorderLayout.CENTER);
    summary.add(countLabel, BorderLayout.SOUTH);

    final JPanel actions = new JPanel(new GridLayout(1, 2, 12, 0));
    for (JButton button : new JButton[]{viewFlashcards, addFlashcard}) {
      button.setFont(button.getFont().deriveFont(Font.BOLD, 18f));
      button.setMargin(new Insets(18, 30, 18, 30));
      actions.add(button);
    }
    StudyStyle.primary(viewFlashcards);

    final JPanel details = new JPanel(new BorderLayout(0, 16));
    details.setBackground(Color.WHITE);
    details.setBorder(BorderFactory.createLineBorder(StudyStyle.BORDER));
    details.add(summary, BorderLayout.NORTH);
    final JPanel footer = new JPanel(new BorderLayout(0, 8));
    footer.add(actions, BorderLayout.CENTER);
    footer.setOpaque(false);
    actions.setOpaque(false);
    navigation.setOpaque(false);
    footer.setBorder(BorderFactory.createEmptyBorder(0, 24, 16, 24));
    footer.add(messageLabel, BorderLayout.NORTH);
    footer.add(navigation, BorderLayout.SOUTH);
    details.add(footer, BorderLayout.SOUTH);
    java.awt.GridBagConstraints placement = new java.awt.GridBagConstraints();
    placement.fill = java.awt.GridBagConstraints.HORIZONTAL;
    placement.ipadx = 48;
    add(details, placement);
  }

  /**
   * Sets the controller that handles the View Flashcards button.
   *
   * @param viewFlashcardsController the controller to call when the user clicks View Flashcards
   */
  public void setViewFlashcardsController(ViewFlashcardsController viewFlashcardsController) {
    this.viewFlashcardsController = viewFlashcardsController;
  }

  /**
   * Shows the open study set's name, number of flashcards and any confirmation message.
   *
   * @param evt the change event from the view model
   */
  @Override
  public void propertyChange(PropertyChangeEvent evt) {
    final StudySetState state = viewModel.getState();
    nameLabel.setText(state.getName());
    countLabel.setText(state.getCardCount() == 1
            ? "1 flashcard" : state.getCardCount() + " flashcards");
    messageLabel.setText(state.getMessage().isEmpty() ? " " : state.getMessage());
  }
}
