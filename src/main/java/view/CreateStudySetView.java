package view;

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

  private void refreshHistory() {
    if (homeControls != null) { homeControls.refresh(); }
  }

  public void bindHomeHistory(Supplier<List<entity.EditTimeline>> savedHistories, Runnable afterChange) {
    entity.EditTimeline timeline = entity.EditTimeline.combine(() -> {
      List<entity.EditTimeline> sources = new java.util.ArrayList<>(savedHistories.get());
      sources.add(nameHistory);
      return sources;
    });
    homeControls = new HistoryControls() {
      public void refresh() {
        undo.setEnabled(isEnabled() && timeline.undoOrder() > 0);
        redo.setEnabled(isEnabled() && timeline.redoOrder() > 0);
      }
    };
    homeControls.undo.addActionListener(e -> { timeline.undo(); afterChange.run(); });
    homeControls.redo.addActionListener(e -> { timeline.redo(); afterChange.run(); });
    homeControls.bindShortcuts(this);
    homeControls.bindFocusedField(nameField);
    add(homeControls, BorderLayout.SOUTH);
    addHierarchyListener(e -> { if (isShowing()) { refreshHistory(); } });
    refreshHistory();
  }
  private final JLabel errorLabel = new JLabel(" ");
  private final JPanel itemsPanel = new JPanel();
  private final DragToReorderRows rowDrag = new DragToReorderRows(itemsPanel, this::dropStudySet);
  private List<CreateStudySetState.Item> shownStudySets = List.of();
  private final Consumer<CreateStudySetState.Item> onOpen;
  private Consumer<CreateStudySetState.Item> onEdit = item -> { };
  private Consumer<CreateStudySetState.Item> onMoveUp = item -> { };
  private Consumer<CreateStudySetState.Item> onMoveDown = item -> { };
  private BiConsumer<CreateStudySetState.Item, Integer> onMove = (item, delta) -> { };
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
    final JScrollPane scrollPane = new JScrollPane(rowDrag.getComponent());
    scrollPane.setBorder(BorderFactory.createLineBorder(new Color(202, 213, 214)));
    final JPanel library = new JPanel(new BorderLayout(0, 8));
    library.add(StudyStyle.heading("Your study sets", 18), BorderLayout.NORTH);
    library.add(scrollPane, BorderLayout.CENTER);
    // Swing mouse presses on passive containers do not normally transfer keyboard focus.
    form.addMouseListener(focusHome);
    buttons.addMouseListener(focusHome);
    itemsPanel.addMouseListener(focusHome);
    rowDrag.getComponent().addMouseListener(focusHome);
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

  /**
   * Moves a study set that was dragged to a new position, then shows the list in the
   * order the state now holds, which is the old order if the move did not happen.
   */
  private void dropStudySet(int from, int to) {
    onMove.accept(shownStudySets.get(from), to - from);
    refreshList();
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
    shownStudySets = studySets;
    for (int i = 0; i < studySets.size(); i++) {
      final CreateStudySetState.Item item = studySets.get(i);

      final JLabel handle = new JLabel("\u2630");
      handle.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
      handle.setCursor(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR));
      handle.setToolTipText("Drag to reorder");
      handle.addMouseListener(focusHome);
      rowDrag.attach(handle);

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
