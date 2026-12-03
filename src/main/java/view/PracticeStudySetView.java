package view;

import interface_adapter.practice_study_set.PracticeStudySetController;
import interface_adapter.practice_study_set.PracticeStudySetState;
import interface_adapter.practice_study_set.PracticeStudySetViewModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * The View for practising a study set: shows one flashcard at a time, which the
 * user clicks to flip, then marks "Got it" or "Still learning".
 */
public class PracticeStudySetView extends JPanel implements PropertyChangeListener {
  public static final String VIEW_NAME = PracticeStudySetViewModel.VIEW_NAME;

  private final PracticeStudySetViewModel viewModel;
  private final JLabel titleLabel = new JLabel(" ", SwingConstants.CENTER);
  private final JLabel progressLabel = new JLabel(" ", SwingConstants.CENTER);
  private final JLabel resultLabel = new JLabel(" ", SwingConstants.CENTER);
  private final JLabel hintLabel = new JLabel(" ", SwingConstants.CENTER);
  private final JLabel errorLabel = new JLabel(" ", SwingConstants.CENTER);
  private final FlashcardPanel flashcardPanel;
  private final JButton stillLearningButton = new JButton("Still learning");
  private final JButton gotItButton = new JButton("Got it");
  private final JButton previousButton = new JButton("Previous");
  private final JButton nextButton = new JButton("Next");
  private final JButton endButton = new JButton("End session");
  private PracticeStudySetController controller;

  /**
   * Builds the view. The controller is supplied afterwards with {@link #setController}.
   *
   * @param viewModel the view model to listen to
   */
  public PracticeStudySetView(PracticeStudySetViewModel viewModel) {
    this.viewModel = viewModel;
    viewModel.addPropertyChangeListener(this);

    flashcardPanel = new FlashcardPanel(() -> {      // steps 3-4: flip to reveal the answer
      viewModel.getState().flip();
      viewModel.firePropertyChanged();
    });
    stillLearningButton.addActionListener(e -> controller.markStillLearning());   // step 5
    gotItButton.addActionListener(e -> controller.markGotIt());                   // step 5
    previousButton.addActionListener(e -> controller.previous());                 // extension 6a
    nextButton.addActionListener(e -> controller.next());
    endButton.addActionListener(e -> controller.endSession());                    // extension 7a

    setLayout(new BorderLayout(0, 10));
    setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
    StudyStyle.primary(gotItButton);
    titleLabel.setForeground(StudyStyle.INK);
    titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 18f));
    resultLabel.setForeground(new Color(0, 110, 0));
    errorLabel.setForeground(Color.RED);

    final JPanel header = new JPanel(new GridLayout(3, 1));
    header.add(titleLabel);
    header.add(progressLabel);
    header.add(resultLabel);

    final JPanel cardHolder = new JPanel(null) {   // card keeps a fixed shape, centred
      @Override
      public void doLayout() {
        final double ratio = 1.5;                        // width : height (lower = taller/narrower)
        final int availWidth = Math.max(0, getWidth() - 40);
        final int availHeight = Math.max(0, getHeight() - 20);

        int cardHeight = Math.min(availHeight, 520);     // grows with the window up to 520px
        int cardWidth = (int) (cardHeight * ratio);
        if (cardWidth > availWidth) {                    // narrow window: shrink to fit the width
          cardWidth = availWidth;
          cardHeight = (int) (cardWidth / ratio);
        }
        cardWidth = Math.max(160, cardWidth);
        cardHeight = Math.max(120, cardHeight);

        flashcardPanel.setBounds((getWidth() - cardWidth) / 2, (getHeight() - cardHeight) / 2,
            cardWidth, cardHeight);
      }
    };
    cardHolder.add(flashcardPanel);

    final JPanel markButtons = new JPanel(new FlowLayout(FlowLayout.CENTER));
    markButtons.add(stillLearningButton);
    markButtons.add(gotItButton);
    final JPanel navigationButtons = new JPanel(new FlowLayout(FlowLayout.CENTER));
    navigationButtons.add(previousButton);
    navigationButtons.add(nextButton);
    navigationButtons.add(endButton);

    final JPanel footer = new JPanel(new GridLayout(4, 1));
    footer.add(hintLabel);
    footer.add(markButtons);
    footer.add(navigationButtons);
    footer.add(errorLabel);

    add(header, BorderLayout.NORTH);
    add(cardHolder, BorderLayout.CENTER);
    add(footer, BorderLayout.SOUTH);
  }

  /**
   * Sets the controller that handles this view's buttons.
   *
   * @param controller the controller to call when the user marks or moves between flashcards
   */
  public void setController(PracticeStudySetController controller) {
    this.controller = controller;
  }

  /**
   * Shows the current flashcard, which side of it is up, and the user's progress.
   *
   * @param evt the change event from the view model
   */
  @Override
  public void propertyChange(PropertyChangeEvent evt) {
    final PracticeStudySetState state = viewModel.getState();
    errorLabel.setText(state.getErrorMessage() == null ? " " : state.getErrorMessage());
    if (state.getCardNumber() == 0) {                 // no session, e.g. after logging out
      titleLabel.setText(" ");
      progressLabel.setText(" ");
      resultLabel.setText(" ");
      return;
    }
    titleLabel.setText(state.getStudySetName());
    progressLabel.setText("Flashcard " + state.getCardNumber() + " of " + state.getCardCount());
    resultLabel.setText(state.getResultLabel().isEmpty() ? " " : state.getResultLabel());
    flashcardPanel.showSide(state.isAnswerShowing() ? state.getAnswer() : state.getQuestion(),
        state.isAnswerShowing());
    hintLabel.setText(state.isAnswerShowing()
        ? "Did you get it? Mark the flashcard below."
        : "Try to recall the answer, then click the card to flip it.");
    stillLearningButton.setEnabled(state.isAnswerShowing());
    gotItButton.setEnabled(state.isAnswerShowing());
    previousButton.setEnabled(state.hasPrevious());
    nextButton.setEnabled(state.hasNext());
  }
}
