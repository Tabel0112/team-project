package view;

import interface_adapter.create_study_set.NameDraftHistory;
import use_case.home_history.HomeHistory;
import interface_adapter.create_study_set.CreateStudySetController;
import interface_adapter.create_study_set.CreateStudySetState;
import interface_adapter.create_study_set.CreateStudySetViewModel;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.JComponent;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Insets;
import java.awt.Cursor;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.List;
import java.util.function.BiConsumer;


/**
 * The View for creating a new study set.
 */
public class CreateStudySetView extends JPanel implements PropertyChangeListener {
  public static final String VIEW_NAME = "create study set";
  public static final String ARROW_ENABLED = "arrowEnabled";

  private final MouseAdapter focusHome = new MouseAdapter() {
    @Override public void mousePressed(MouseEvent event) {
      if (isEnabled() && SwingUtilities.isLeftMouseButton(event)) {
        requestFocusInWindow();
      }
    }
  };

  private final CreateStudySetViewModel viewModel;
  private final JTextField nameField = new JTextField(20);
  private HistoryControls homeControls;
  private final HomeNameHistory nameHistory = new HomeNameHistory(nameField, this::refreshHistory);

  public NameDraftHistory nameDraftHistory() { return nameHistory.draft; }

  private void refreshHistory() {
    if (homeControls != null) { homeControls.refresh(); }
  }

  public void bindHomeHistory(HomeHistory timeline, Runnable afterChange) {
    homeControls = new HistoryControls() {
      public void refresh() {
        undo.setEnabled(isEnabled() && timeline.canUndo());
        redo.setEnabled(isEnabled() && timeline.canRedo());
      }
    };
    homeControls.undo.addActionListener(e -> { timeline.undo(); nameHistory.render(); afterChange.run(); });
    homeControls.redo.addActionListener(e -> { timeline.redo(); nameHistory.render(); afterChange.run(); });
    homeControls.bindShortcuts(this);
    homeControls.bindFocusedField(nameField);
    add(homeControls, BorderLayout.SOUTH);
    addHierarchyListener(e -> { if (isShowing()) { refreshHistory(); } });
    refreshHistory();
  }
  private final JLabel errorLabel = new JLabel(" ");
  private final JPanel itemsPanel = new JPanel();
  private final Consumer<CreateStudySetState.Item> onOpen;
  private Consumer<CreateStudySetState.Item> onEdit = item -> { };
  private Consumer<CreateStudySetState.Item> onMoveUp = item -> { };
  private Consumer<CreateStudySetState.Item> onMoveDown = item -> { };
  private BiConsumer<CreateStudySetState.Item, Integer> onMove = (item, delta) -> { };
  private final Color rowColor = new JPanel().getBackground();
  private static final Color DROP_COLOR = new Color(200, 220, 255);
  private CreateStudySetController controller;

  /**
   * Builds the view and connects its buttons.
   *
   * <p>The controller is supplied afterwards with {@link #setController}.
   *
   * @param viewModel     the view model to listen to
   * @param currentUserId supplies the id of the logged-in user
   * @param onOpen        called with a study set's entry when the user clicks it
   */
  public CreateStudySetView(CreateStudySetViewModel viewModel,
                            Supplier<String> currentUserId,
                            Consumer<CreateStudySetState.Item> onOpen) {
    this.viewModel = viewModel;
    this.onOpen = onOpen;
    viewModel.addPropertyChangeListener(this);

    setFocusable(true);
    addMouseListener(focusHome);
    setLayout(new BorderLayout(0, 18));
    setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
    errorLabel.setForeground(new Color(159, 43, 48));

    final JButton create = new JButton("Create");
    StudyStyle.primary(create);
    final JButton cancel = new JButton("Cancel");
    final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEADING, 6, 0));
    buttons.add(create);
    buttons.add(cancel);

    final JLabel nameLabel = new JLabel("Study set name");
    nameLabel.setLabelFor(nameField);
    nameField.setFont(nameField.getFont().deriveFont(18f));
    final JPanel input = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
    input.add(nameLabel);
    input.add(nameField);
    input.add(buttons);
    final JPanel form = new JPanel(new BorderLayout(0, 8));
    JLabel title = StudyStyle.heading("Create a study set", 22);
    title.setHorizontalAlignment(JLabel.CENTER);
    errorLabel.setHorizontalAlignment(JLabel.CENTER);
    form.add(title, BorderLayout.NORTH);
    form.add(input, BorderLayout.CENTER);
    form.add(errorLabel, BorderLayout.SOUTH);

    itemsPanel.setLayout(new BoxLayout(itemsPanel, BoxLayout.Y_AXIS));
    final JScrollPane scrollPane = new JScrollPane(itemsPanel);
    scrollPane.setBorder(BorderFactory.createLineBorder(new Color(202, 213, 214)));
    final JPanel library = new JPanel(new BorderLayout(0, 8));
    library.add(StudyStyle.heading("Your study sets", 18), BorderLayout.NORTH);
    library.add(scrollPane, BorderLayout.CENTER);
    // Swing mouse presses on passive containers do not normally transfer keyboard focus.
    form.addMouseListener(focusHome);
    buttons.addMouseListener(focusHome);
    itemsPanel.addMouseListener(focusHome);
    scrollPane.addMouseListener(focusHome);
    scrollPane.getViewport().addMouseListener(focusHome);
    library.addMouseListener(focusHome);
    input.addMouseListener(focusHome);
    title.addMouseListener(focusHome);
    nameLabel.addMouseListener(focusHome);
    errorLabel.addMouseListener(focusHome);

    add(form, BorderLayout.NORTH);
    add(library, BorderLayout.CENTER);
    create.addActionListener(e -> {
      controller.execute(currentUserId.get(), nameField.getText());
      // The controller runs synchronously, so the state already holds the result.
      final CreateStudySetState state = viewModel.getState();
      if (state.getCreatedStudySetId() != null && state.getErrorMessage() == null) {
        clearInput();
      }
    });
    cancel.addActionListener(e -> {          // extension 3a: nothing is created
      clearInput();
      errorLabel.setText(" ");
    });

    refreshList();
  }

  /**
   * Sets the controller that handles the Create button.
   *
   * @param controller the controller to call when the user clicks Create
   */
  public void setController(CreateStudySetController controller) {
    this.controller = controller;
  }

  /**
   * Sets what happens when the user clicks the Edit button of a study set.
   *
   * @param onEdit called with the study set's entry when its Edit button is clicked
   */
  public void setEditHandler(Consumer<CreateStudySetState.Item> onEdit) {
    this.onEdit = onEdit;
  }

  /**
   * Sets what happens when the user clicks the up or down arrow beside a study set.
   *
   * @param onMoveUp   called with the study set's entry when its up arrow is clicked
   * @param onMoveDown called with the study set's entry when its down arrow is clicked
   */
  public void setMoveHandlers(Consumer<CreateStudySetState.Item> onMoveUp,
                              Consumer<CreateStudySetState.Item> onMoveDown) {
    this.onMoveUp = onMoveUp;
    this.onMoveDown = onMoveDown;
  }

  /**
   * Sets what happens when the user drags a study set to a new position.
   *
   * @param onMove called with the study set's entry and how many places to move it
   *               (negative is up, positive is down)
   */
  public void setMoveHandler(BiConsumer<CreateStudySetState.Item, Integer> onMove) {
    this.onMove = onMove;
  }

  /** Returns the row index under the mouse, clamped to the list. */
  private int rowIndexAt(JComponent source, MouseEvent e) {
    final int y = SwingUtilities.convertPoint(source, e.getPoint(), itemsPanel).y;
    final java.awt.Component[] rows = itemsPanel.getComponents();
    for (int i = 0; i < rows.length; i++) {
      if (y < rows[i].getY() + rows[i].getHeight()) {
        return Math.max(i, 0);
      }
    }
    return rows.length - 1;
  }

  /** Highlights the row a drag would drop onto; pass -1 to clear. */
  private void highlightRow(int index) {
    final java.awt.Component[] rows = itemsPanel.getComponents();
    for (int i = 0; i < rows.length; i++) {
      ((JPanel) rows[i]).setBackground(i == index ? DROP_COLOR : rowColor);
    }
  }

  /**
   * Clears the study set name the user has typed.
   */
  public void clearInput() {
    nameHistory.reset();
  }

  /**
   * Updates the error label and the study set panel.
   *
   * @param evt the change event from the view model
   */
  @Override
  public void propertyChange(PropertyChangeEvent evt) {
    final CreateStudySetState state = viewModel.getState();
    errorLabel.setText(state.getErrorMessage() == null ? " " : state.getErrorMessage());
    refreshList();
    refreshHistory();
  }

  /**
   * Rebuilds the study set panel from the current state.
   */
  private void refreshList() {
    itemsPanel.removeAll();
    final List<CreateStudySetState.Item> studySets = viewModel.getState().getStudySets();
    if (studySets.isEmpty()) {
      itemsPanel.add(new JLabel("No study sets yet."));
    }
    for (int i = 0; i < studySets.size(); i++) {
      final int index = i;
      final CreateStudySetState.Item item = studySets.get(i);

      final JLabel handle = new JLabel("\u2630");
      handle.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
      handle.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
      handle.setToolTipText("Drag to reorder");
      final MouseAdapter drag = new MouseAdapter() {
        @Override
        public void mouseDragged(MouseEvent e) {
          if (handle.isEnabled()) {
            highlightRow(rowIndexAt(handle, e));
          }
        }

        @Override
        public void mouseReleased(MouseEvent e) {
          if (!handle.isEnabled()) {
            return;
          }
          final int target = rowIndexAt(handle, e);
          highlightRow(-1);
          if (target != index) {
            onMove.accept(item, target - index);
          }
        }
      };
      handle.addMouseListener(focusHome);
      handle.addMouseListener(drag);
      handle.addMouseMotionListener(drag);

      final JButton button = new JButton(item.getName());
      button.addActionListener(e -> onOpen.accept(item));
      final JButton editButton = new JButton("Edit");
      editButton.addActionListener(e -> onEdit.accept(item));

      final JPanel row = new JPanel(new BorderLayout());
      row.setAlignmentX(LEFT_ALIGNMENT);
      row.add(handle, BorderLayout.WEST);
      row.add(button, BorderLayout.CENTER);
      row.add(editButton, BorderLayout.EAST);
      row.setMaximumSize(new Dimension(Integer.MAX_VALUE, row.getPreferredSize().height));
      itemsPanel.add(row);
    }
    itemsPanel.revalidate();
    itemsPanel.repaint();
  }
}
