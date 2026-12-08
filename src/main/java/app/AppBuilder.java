package app;

import data_access.InMemoryPracticeSessionDataAccessObject;
import data_access.InMemoryStudySetDataAccessObject;
import data_access.SupabaseConfig;
import data_access.SupabaseGateway;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import use_case.login.LoginInteractor;
import view.SessionPanel;
import view.TextZoom;
import data_access.InMemoryTextZoomDataAccessObject;
import interface_adapter.text_zoom.TextZoomController;
import interface_adapter.text_zoom.TextZoomPresenter;
import interface_adapter.text_zoom.TextZoomViewModel;
import use_case.text_zoom.TextZoomInteractor;
import view.CloudPanel;
import interface_adapter.SessionRequests;
import interface_adapter.load_study_sets.LoadStudySetsController;
import interface_adapter.load_study_sets.LoadStudySetsPresenter;
import interface_adapter.save_study_set.SaveStudySetController;
import interface_adapter.save_study_set.SaveStudySetPresenter;
import use_case.save_study_set.SaveAllStudySetsInteractor;
import use_case.save_study_set.SaveStudySetInteractor;
import use_case.load_study_sets.LoadStudySetsInteractor;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import data_access.GeminiQuestions;
import data_access.PdfBoxTextReader;
import entity.StudySetFactory;
import interface_adapter.ViewManagerModel;
import interface_adapter.add_flashcard.AddFlashcardController;
import interface_adapter.add_flashcard.AddFlashcardPresenter;
import interface_adapter.add_flashcard.AddFlashcardViewModel;
import interface_adapter.create_study_set.CreateStudySetController;
import interface_adapter.create_study_set.CreateStudySetPresenter;
import interface_adapter.create_study_set.CreateSetState;
import interface_adapter.create_study_set.CreateStudySetViewModel;
import interface_adapter.delete_flashcard.DeleteFlashcardController;
import interface_adapter.delete_flashcard.DeleteFlashcardPresenter;
import interface_adapter.edit_flashcard.EditFlashcardController;
import interface_adapter.edit_flashcard.EditFlashcardPresenter;
import interface_adapter.edit_flashcard.EditFlashcardViewModel;
import interface_adapter.practice_study_set.PracticeStudySetController;
import interface_adapter.practice_study_set.PracticeStudySetPresenter;
import interface_adapter.practice_study_set.PracticeStudySetViewModel;
import interface_adapter.reorder_flashcards.ReorderFlashcardsController;
import interface_adapter.reorder_flashcards.ReorderFlashcardsPresenter;
import interface_adapter.study_set.StudySetViewModel;
import interface_adapter.show_cards.ShowCardsController;
import interface_adapter.show_cards.ShowCardsPresenter;
import interface_adapter.show_cards.ShowCardsState;
import interface_adapter.show_cards.ShowCardsViewModel;
import interface_adapter.edit_study_set.EditStudySetController;
import interface_adapter.edit_study_set.EditStudySetPresenter;
import interface_adapter.edit_study_set.EditStudySetViewModel;
import use_case.edit_study_set.EditStudySetInteractor;
import use_case.add_flashcard.AddFlashcardInteractor;
import use_case.create_study_set.CreateStudySetInteractor;
import use_case.delete_flashcard.DeleteFlashcardInteractor;
import use_case.edit_flashcard.EditFlashcardInteractor;
import use_case.practice_study_set.PracticeStudySetInteractor;
import use_case.reorder_flashcards.ReorderFlashcardsInteractor;
import interface_adapter.upload_notes.UploadNotesController;
import use_case.upload_notes.PdfTextReader;
import use_case.upload_notes.QuestionGenerator;
import interface_adapter.upload_notes.UploadNotesPresenter;
import interface_adapter.upload_notes.UploadNotesState;
import interface_adapter.upload_notes.UploadNotesViewModel;
import use_case.upload_notes.UploadNotesInteractor;
import interface_adapter.card_history.CardHistoryPresenter;
import interface_adapter.card_history.CardHistoryController;
import use_case.card_history.CardHistoryInteractor;
import view.CardHistoryButtons;
import view.AddFlashcardView;
import view.CreateStudySetView;
import view.EditFlashcardView;
import view.EditStudySetView;
import view.PracticeStudySetView;
import view.PracticeSummaryView;
import view.ReviewStudySetsView;
import view.StudySetView;
import view.UploadNotesPanel;
import use_case.show_cards.ShowCardsInteractor;
import view.ShowCardsView;
import view.ViewManager;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;
import java.awt.CardLayout;

import javax.swing.JTabbedPane;
import java.awt.Dimension;

/**
 * Builds the application by creating each layer's objects and connecting them.
 */
public class AppBuilder {
  private final CardLayout cardLayout = new view.ActiveCardLayout();
  private final JPanel cardPanel = new JPanel(cardLayout);
  private final ViewManagerModel viewManagerModel = new ViewManagerModel();
  private final ViewManager viewManager = new ViewManager(cardPanel, cardLayout, viewManagerModel);
  private final InMemoryStudySetDataAccessObject studySetDao =
          new InMemoryStudySetDataAccessObject();

  private final LoginViewModel loginModel = new LoginViewModel();
  private LoginController loginController;
  private LoadStudySetsController loadStudySetsController;
  private final List<Runnable> deferredGenerated = new ArrayList<>();
  private ExecutorService loginWorker;
  private CardHistoryController cardHistory;
  private CardHistoryButtons setHistoryButtons;
  private ShowCardsView viewFlashcardsView;
  private UploadNotesPanel uploadNotesPanel;
  private PdfTextReader pdfReader;
  private QuestionGenerator questionGenerator;
  private JTabbedPane pages;
  private boolean focusHomeAfterLogin;
  private JFrame applicationFrame;
  private long sessionGeneration;
  private CreateStudySetController createStudySetController;
  private CreateStudySetViewModel createStudySetViewModel;
  private EditStudySetViewModel editStudySetViewModel;
  private EditStudySetView editStudySetView;
  private StudySetViewModel studySetViewModel;
  private CreateStudySetView createStudySetView;
  private StudySetView studySetView;
  private AddFlashcardViewModel addFlashcardViewModel;
  private AddFlashcardView addFlashcardView;
  private ShowCardsViewModel viewFlashcardsViewModel;
  private EditFlashcardViewModel editFlashcardViewModel;
  private EditFlashcardView editFlashcardView;

  private final CardLayout reviewCardLayout = new view.ActiveCardLayout();
  private final JPanel reviewCardPanel = new JPanel(reviewCardLayout);
  private final ViewManagerModel reviewViewManagerModel = new ViewManagerModel();
  private final ViewManager reviewViewManager =
          new ViewManager(reviewCardPanel, reviewCardLayout, reviewViewManagerModel);
  private final PracticeStudySetViewModel practiceStudySetViewModel =
          new PracticeStudySetViewModel();
  private ReviewStudySetsView reviewStudySetsView;
  private PracticeStudySetView practiceStudySetView;
  private PracticeSummaryView practiceSummaryView;

  /**
   * Creates an empty builder.
   */
  public AppBuilder() {
    loginModel.addPropertyChangeListener(event -> {
      if (pages != null) {
        setTreeEnabled(pages, loginModel.getUser() != null && !loginModel.isBusy());
      }
      focusHomeWhenReady();
      drainGeneratedResults();
    });
  }

  private void focusHomeWhenReady() {
    if (focusHomeAfterLogin && !loginModel.isBusy()) {
      focusHomeAfterLogin = false;
      if (loginModel.getUser() != null && createStudySetView.isShowing()) {
        createStudySetView.requestFocusInWindow();
      }
    }
  }

  /**
   * Returns the id of the logged-in user.
   *
   * @return the current user's id
   */
  private String currentUserId() {
    return loginModel.getUser() == null ? null : loginModel.getUser().getId();
  }

  /**
   * Opens a study set that the user clicked in the panel: marks it as the open
   * study set and switches to the study set view.
   *
   * @param item the study set that was clicked
   */
  private void openStudySet(CreateSetState.Item item) {
    if (loadStudySetsController != null) { loadStudySetsController.open(item.getId()); }
  }

  /**
   * Creates the create study set view and its view model. Clicking a study set
   * in its panel opens it.
   *
   * @return this builder, for chaining
   */
  public AppBuilder addCreateStudySetView() {
    createStudySetViewModel = new CreateStudySetViewModel();
    createStudySetView = new CreateStudySetView(
            createStudySetViewModel,
            this::currentUserId,
            this::openStudySet);
    createStudySetView.bindHomeHistory(() -> studySetDao.homeHistories(currentUserId()),
            this::refreshCollectionAfterHistory);
    cardPanel.add(createStudySetView, CreateStudySetView.VIEW_NAME);
    return this;
  }

  private void refreshCollectionAfterHistory() {
    List<CreateSetState.Item> items = new ArrayList<>();
    for (entity.StudySet set : studySetDao.getStudySets(currentUserId())) {
      items.add(new CreateSetState.Item(set.getId(), set.getName(), set.getCardsList().size()));
    }
    CreateSetState state = createStudySetViewModel.getState();
    state.setStudySets(items);
    state.setErrorMessage(null);
    state.setCreatedStudySetId(null);
    createStudySetViewModel.firePropertyChanged();
    String openId = studySetViewModel.getState().getStudySetId();
    for (CreateSetState.Item item : items) {
      if (item.getId().equals(openId)) {
        studySetViewModel.getState().open(openId, item.getName(), item.getCardCount());
        studySetViewModel.firePropertyChanged();
        return;
      }
    }
    studySetViewModel.getState().open("", "", 0);
    studySetViewModel.firePropertyChanged();
  }

  /**
   * Creates the study set view and its view model. Its Add Flashcard button opens
   * the add flashcard view, and its Back button returns to the create study set view.
   *
   * @return this builder, for chaining
   */
  public AppBuilder addStudySetView() {
    studySetViewModel = new StudySetViewModel();
    studySetView = new StudySetView(
            studySetViewModel,
            this::openAddFlashcardForm,
            () -> viewManagerModel.setActiveView(CreateStudySetView.VIEW_NAME));
    CardHistoryPresenter presenter = new CardHistoryPresenter(studySetViewModel, createStudySetViewModel);
    cardHistory = new CardHistoryController(
        new CardHistoryInteractor(studySetDao, presenter));
    setHistoryButtons = new CardHistoryButtons(cardHistory,
            () -> studySetViewModel.getState().getStudySetId(), () -> { });
    studySetView.setHistoryButtons(setHistoryButtons);
    studySetViewModel.addPropertyChangeListener(event -> setHistoryButtons.refresh());
    cardPanel.add(studySetView, StudySetView.VIEW_NAME);
    return this;
  }

  /**
   * Clears the study set view's confirmation message and shows the add flashcard form.
   */
  private void openAddFlashcardForm() {
    studySetViewModel.getState().setMessage("");
    studySetViewModel.firePropertyChanged();
    viewManagerModel.setActiveView(AddFlashcardView.VIEW_NAME);
  }

  /**
   * Creates the add flashcard view and its view model. It adds flashcards to the
   * study set that is open in the study set view, and its Cancel button returns there.
   * Requires {@link #addStudySetView()} to have been called.
   *
   * @return this builder, for chaining
   */
  public AppBuilder addAddFlashcardView() {
    addFlashcardViewModel = new AddFlashcardViewModel();
    addFlashcardView = new AddFlashcardView(
            addFlashcardViewModel,
            () -> studySetViewModel.getState().getStudySetId(),
            () -> viewManagerModel.setActiveView(StudySetView.VIEW_NAME));
    cardPanel.add(addFlashcardView, AddFlashcardView.VIEW_NAME);
    return this;
  }

  /**
   * Creates the Add Flashcard interactor, presenter and controller, and gives the
   * controller to the view. Requires {@link #addCreateStudySetView()},
   * {@link #addStudySetView()} and {@link #addAddFlashcardView()} to have been called.
   *
   * @return this builder, for chaining
   */
  public AppBuilder addAddFlashcardUseCase() {
    final AddFlashcardPresenter presenter = new AddFlashcardPresenter(
            addFlashcardViewModel, studySetViewModel, createStudySetViewModel, viewManagerModel);
    final AddFlashcardInteractor interactor = new AddFlashcardInteractor(studySetDao, presenter);
    final AddFlashcardController controller = new AddFlashcardController(interactor);
    addFlashcardView.setController(controller);
    return this;
  }

  /**
   * Creates the view flashcards pop-up and its view model. The pop-up is shown
   * over the study set view, its Edit button opens the edit flashcard form, and its
   * questions can be dragged to reorder the open study set's flashcards.
   * Requires {@link #addStudySetView()} to have been called.
   *
   * @return this builder, for chaining
   */
  public AppBuilder addViewFlashcardsView() {
    viewFlashcardsViewModel = new ShowCardsViewModel();
    viewFlashcardsView = new ShowCardsView(viewFlashcardsViewModel, studySetView,
            this::openEditFlashcardForm, () -> studySetViewModel.getState().getStudySetId());
    return this;
  }

  /**
   * Clears the study set view's confirmation message and shows the edit flashcard
   * form, filled with the chosen flashcard's current question and answer.
   *
   * @param card      the flashcard the user chose to edit
   * @param cardIndex the flashcard's position in the open study set
   */
  private void openEditFlashcardForm(ShowCardsState.Item card, int cardIndex) {
    studySetViewModel.getState().setMessage("");
    studySetViewModel.firePropertyChanged();
    editFlashcardViewModel.getState().open(cardIndex, card.getQuestion(), card.getAnswer());
    editFlashcardViewModel.firePropertyChanged();
    viewManagerModel.setActiveView(EditFlashcardView.VIEW_NAME);
  }

  /**
   * Creates the edit flashcard view and its view model. It edits flashcards in the
   * study set that is open in the study set view, and its Cancel button returns there.
   * Requires {@link #addStudySetView()} to have been called.
   *
   * @return this builder, for chaining
   */
  public AppBuilder addEditFlashcardView() {
    editFlashcardViewModel = new EditFlashcardViewModel();
    editFlashcardView = new EditFlashcardView(
            editFlashcardViewModel,
            () -> studySetViewModel.getState().getStudySetId(),
            () -> viewManagerModel.setActiveView(StudySetView.VIEW_NAME));
    cardPanel.add(editFlashcardView, EditFlashcardView.VIEW_NAME);
    return this;
  }

  /**
   * Creates the Edit Flashcard interactor, presenter and controller, and gives the
   * controller to the view. Requires {@link #addStudySetView()} and
   * {@link #addEditFlashcardView()} to have been called.
   *
   * @return this builder, for chaining
   */
  public AppBuilder addEditFlashcardUseCase() {
    final EditFlashcardPresenter presenter = new EditFlashcardPresenter(
            editFlashcardViewModel, studySetViewModel, viewManagerModel);
    final EditFlashcardInteractor interactor = new EditFlashcardInteractor(studySetDao, presenter);
    final EditFlashcardController controller = new EditFlashcardController(interactor);
    editFlashcardView.setController(controller);
    return this;
  }

  /**
   * Creates the Delete Flashcard interactor, presenter and controller, and gives the
   * controller to the edit flashcard view, where its Delete button lives. Requires
   * {@link #addCreateStudySetView()}, {@link #addStudySetView()} and
   * {@link #addEditFlashcardView()} to have been called.
   *
   * @return this builder, for chaining
   */
  public AppBuilder addDeleteFlashcardUseCase() {
    final DeleteFlashcardPresenter presenter = new DeleteFlashcardPresenter(
            editFlashcardViewModel, studySetViewModel, createStudySetViewModel, viewManagerModel);
    final DeleteFlashcardInteractor interactor =
            new DeleteFlashcardInteractor(studySetDao, presenter);
    final DeleteFlashcardController controller = new DeleteFlashcardController(interactor);
    editFlashcardView.setDeleteController(controller);
    return this;
  }

  /**
   * Creates the Reorder Flashcards interactor, presenter and controller, and gives the
   * controller to the view flashcards pop-up, where its questions can be dragged to reorder them.
   * Requires {@link #addViewFlashcardsView()} to have been called.
   *
   * @return this builder, for chaining
   */
  public AppBuilder addReorderFlashcardsUseCase() {
    final ReorderFlashcardsPresenter presenter =
            new ReorderFlashcardsPresenter(viewFlashcardsViewModel);
    final ReorderFlashcardsInteractor interactor =
            new ReorderFlashcardsInteractor(studySetDao, presenter);
    viewFlashcardsView.setReorderController(new ReorderFlashcardsController(interactor));
    return this;
  }

  /**
   * Creates the View Flashcards interactor, presenter and controller, and gives the
   * controller to the study set view. Requires {@link #addStudySetView()} and
   * {@link #addViewFlashcardsView()} to have been called.
   *
   * @return this builder, for chaining
   */
  public AppBuilder addViewFlashcardsUseCase() {
    final ShowCardsPresenter presenter = new ShowCardsPresenter(viewFlashcardsViewModel);
    final ShowCardsInteractor interactor = new ShowCardsInteractor(studySetDao, presenter);
    final ShowCardsController controller = new ShowCardsController(interactor);
    studySetView.setViewFlashcardsController(controller);
    viewFlashcardsView.setHistoryButtons(new CardHistoryButtons(cardHistory,
            () -> studySetViewModel.getState().getStudySetId(),
            () -> controller.execute(studySetViewModel.getState().getStudySetId())));
    viewFlashcardsViewModel.addPropertyChangeListener(event -> setHistoryButtons.refresh());
    return this;
  }

  /**
   * Creates the three views in the Review tab: the list of study sets to review, the
   * practice view that goes through one study set's flashcards, and the summary
   * shown at the end of a session. Requires
   * {@link #addCreateStudySetView()} to have been called, since the list shows the
   * same study sets as the Study sets tab.
   *
   * @return this builder, for chaining
   */
  public AppBuilder addReviewViews() {
    reviewStudySetsView =
            new ReviewStudySetsView(createStudySetViewModel, practiceStudySetViewModel,
                    this::currentUserId);
    practiceStudySetView = new PracticeStudySetView(practiceStudySetViewModel);
    practiceSummaryView = new PracticeSummaryView(practiceStudySetViewModel,
            () -> reviewViewManagerModel.setActiveView(ReviewStudySetsView.VIEW_NAME));
    reviewCardPanel.add(reviewStudySetsView, ReviewStudySetsView.VIEW_NAME);
    reviewCardPanel.add(practiceStudySetView, PracticeStudySetView.VIEW_NAME);
    reviewCardPanel.add(practiceSummaryView, PracticeSummaryView.VIEW_NAME);
    reviewViewManagerModel.setActiveView(ReviewStudySetsView.VIEW_NAME);
    return this;
  }

  /**
   * Creates the Create Study Set interactor, presenter and controller, and gives the
   * controller to the view. Requires {@link #addCreateStudySetView()} and
   * {@link #addStudySetView()} to have been called.
   *
   * @return this builder, for chaining
   */
  public AppBuilder addCreateStudySetUseCase() {
    final CreateStudySetPresenter presenter = new CreateStudySetPresenter(
            createStudySetViewModel, studySetViewModel, viewManagerModel);
    final CreateStudySetInteractor interactor =
            new CreateStudySetInteractor(studySetDao, presenter, new StudySetFactory());
    createStudySetController = new CreateStudySetController(interactor);
    createStudySetView.setController(createStudySetController);
    return this;
  }

  /**
   * Builds the application window, starting on the create study set view.
   *
   * @return the window, not yet visible
   */
  public JFrame build() {
    final JFrame frame = new JFrame("Snipqet");
    applicationFrame = frame;
    final SupabaseGateway gateway = new SupabaseGateway(SupabaseConfig.load());
    loginWorker = Executors.newSingleThreadExecutor(task -> {
      Thread thread = new Thread(task, "authentication-worker"); thread.setDaemon(true); return thread;
    });
    final SessionRequests requests = new SessionRequests(this::currentUserId, loginModel::isBusy,
        loginModel::setBusy, loginModel::message, loginWorker, SwingUtilities::invokeLater);
    final SaveStudySetController saveStudySetController = createSaveStudySetController(gateway, requests);
    loadStudySetsController = createLoadStudySetsController(gateway, requests);
    addPracticeStudySetUseCase();
    loginController = createLoginController(gateway);
    JTabbedPane pages = buildPages(new PdfBoxTextReader(), new GeminiQuestions());
    JPanel cloudActions = new CloudPanel(loginModel, saveStudySetController, loadStudySetsController,
        () -> JOptionPane.showConfirmDialog(frame,
            "Discard all unsaved changes and reload from your account?", "Refresh study sets",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.OK_OPTION);
    JPanel root = new SessionPanel(loginModel, loginController, pages, cloudActions, () -> logout(frame));
    setTreeEnabled(pages, false);
    frame.setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    frame.addWindowListener(new WindowAdapter() {
      @Override public void windowClosing(WindowEvent event) {
        if (loginModel.isBusy()) {
          loginModel.message("Please wait for the current request before closing. Local changes are still here.");
        } else if (confirmDiscard(frame, "close the application")) {
          // Let already queued preview openings run before disposing their owned dialogs.
          loginModel.setBusy(true);
          SwingUtilities.invokeLater(() -> {
            deferredGenerated.clear();
            loginModel.setBusy(false);
            loginController.logout(); clearSessionViews(); loginWorker.shutdown(); frame.dispose();
          });
        }
      }
    });
    frame.add(root);
    TextZoomViewModel zoomModel = new TextZoomViewModel();
    TextZoomController zoomController = new TextZoomController(new TextZoomInteractor(
        new InMemoryTextZoomDataAccessObject(), new TextZoomPresenter(zoomModel)));
    TextZoom zoom = new TextZoom(frame, zoomController, zoomModel);
    frame.add(zoom, BorderLayout.SOUTH);
    zoomController.showCurrentLevel();
    frame.setMinimumSize(new Dimension(360, 240));
    java.awt.Rectangle screen = java.awt.GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
    frame.setSize(Math.min(1250, screen.width), Math.min(760, screen.height));
    return frame;
  }

  private SaveStudySetController createSaveStudySetController(SupabaseGateway gateway, SessionRequests requests) {
    final SaveStudySetPresenter presenter = new SaveStudySetPresenter(
        loginModel::message, studySetViewModel, SwingUtilities::invokeLater);
    return new SaveStudySetController(
        new SaveStudySetInteractor(studySetDao, gateway, presenter),
        new SaveAllStudySetsInteractor(studySetDao, gateway, presenter), requests);
  }

  private LoadStudySetsController createLoadStudySetsController(SupabaseGateway gateway, SessionRequests requests) {
    final LoadStudySetsPresenter presenter = new LoadStudySetsPresenter(loginModel::message,
        createStudySetViewModel, studySetViewModel, viewManagerModel, SwingUtilities::invokeLater,
        this::resetAfterRefresh);
    return new LoadStudySetsController(new LoadStudySetsInteractor(studySetDao, gateway, presenter), requests);
  }

  private LoginController createLoginController(SupabaseGateway gateway) {
    final LoginPresenter presenter = new LoginPresenter(loginModel, task -> {
      if (SwingUtilities.isEventDispatchThread()) {
        // Confirmed logout updates the account before the caller resets the workspace views.
        task.run();
      } else {
        SwingUtilities.invokeLater(task);
      }
    }, () -> {
      loadStudySetsController.list();
      focusHomeAfterLogin = true;
      focusHomeWhenReady();
    });
    return new LoginController(new LoginInteractor(gateway, studySetDao::clear, presenter), presenter, loginWorker);
  }

  /**
   * Creates the Practice Study Set interactor, presenter and controller, and gives the
   * controller to the three Review tab views. Review uses the shared local workspace.
   * Requires {@link #addReviewViews()} to have been called.
   */
  private void addPracticeStudySetUseCase() {
    final PracticeStudySetPresenter presenter =
            new PracticeStudySetPresenter(practiceStudySetViewModel, reviewViewManagerModel);
    final PracticeStudySetInteractor interactor = new PracticeStudySetInteractor(
            studySetDao, new InMemoryPracticeSessionDataAccessObject(), presenter);
    final PracticeStudySetController controller = new PracticeStudySetController(interactor);
    reviewStudySetsView.setController(controller);
    practiceStudySetView.setController(controller);
    practiceSummaryView.setController(controller);
  }

  private boolean confirmDiscard(Component parent, String action) {
    if (!studySetDao.hasUnsaved(currentUserId())) { return true; }
    return JOptionPane.showConfirmDialog(parent,
        "Unsaved local study changes will be lost if you "
        + action + ". Choose Cancel to return to your work.",
        "Unsaved changes", JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE) == JOptionPane.OK_OPTION;
  }

  private void logout(Component parent) {
    if (!loginModel.isBusy() && confirmDiscard(parent, "log out")) {
      // A previously queued modal preview may open a nested event loop; this reset then
      // disposes it before the old account is released and another account can log in.
      loginModel.setBusy(true);
      SwingUtilities.invokeLater(() -> {
        deferredGenerated.clear();
        loginModel.setBusy(false);
        loginController.logout();
        clearSessionViews();
      });
    }
  }

  private void resetAfterRefresh() {
    clearSessionViews();
    pages.setSelectedComponent(cardPanel);
  }

  /** Clears visible work and rejects old asynchronous results after logout or successful refresh. */
  private void clearSessionViews() {
    sessionGeneration++;
    deferredGenerated.clear();
    if (applicationFrame != null) {
      for (java.awt.Window owned : applicationFrame.getOwnedWindows()) { owned.dispose(); }
    }
    if (editStudySetViewModel != null) {
      editStudySetViewModel.getState().select("", "");
      editStudySetViewModel.firePropertyChanged();
    }
    replaceUploadPanel();
    createStudySetViewModel.getState().setStudySets(java.util.List.of());
    createStudySetViewModel.getState().setCreatedStudySetId(null);
    createStudySetViewModel.getState().setName("");
    createStudySetViewModel.getState().setErrorMessage(null);
    createStudySetView.clearInput(); createStudySetViewModel.firePropertyChanged();
    addFlashcardViewModel.getState().clear(); addFlashcardViewModel.firePropertyChanged();
    editFlashcardViewModel.getState().clear(); editFlashcardViewModel.firePropertyChanged();
    viewFlashcardsViewModel.getState().setStudySetName("");
    viewFlashcardsViewModel.getState().setCards(java.util.List.of());
    viewFlashcardsViewModel.getState().setErrorMessage(null);
    // Drop the old popup and its cached Swing fields together; the use case gets a
    // presenter for the new model, without changing the teammate-owned view.
    addViewFlashcardsView();
    addViewFlashcardsUseCase();
    addReorderFlashcardsUseCase();
    studySetViewModel.getState().open("", "", 0); studySetViewModel.firePropertyChanged();
    practiceStudySetViewModel.getState().clear(); practiceStudySetViewModel.firePropertyChanged();
    reviewViewManagerModel.setActiveView(ReviewStudySetsView.VIEW_NAME);
    viewManagerModel.setActiveView(CreateStudySetView.VIEW_NAME);
  }

  private static void setTreeEnabled(Component component, boolean enabled) {
    component.setEnabled(enabled);
    if (component instanceof view.HistoryControls) { return; }
    if (component instanceof Container) {
      for (Component child : ((Container) component).getComponents()) { setTreeEnabled(child, enabled); }
    }
  }

  public JTabbedPane buildPages(PdfTextReader pdfReader, QuestionGenerator questionGenerator) {
    this.pdfReader = pdfReader;
    this.questionGenerator = questionGenerator;
    pages = new JTabbedPane(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);
    pages.addTab("Study sets", cardPanel);
    pages.addTab("Upload PDF", new JPanel());
    replaceUploadPanel();
    pages.addTab("Review", reviewCardPanel);
    viewManagerModel.setActiveView(CreateStudySetView.VIEW_NAME);
    return pages;
  }

  private void replaceUploadPanel() {
    final long generation = sessionGeneration;
    UploadNotesViewModel model = new UploadNotesViewModel();
    UploadNotesPresenter presenter = new UploadNotesPresenter(model, javax.swing.SwingUtilities::invokeLater);
    UploadNotesInteractor interactor = new UploadNotesInteractor(pdfReader, questionGenerator, presenter);
    uploadNotesPanel = new UploadNotesPanel(new UploadNotesController(interactor), model,
        (title, cards) -> acceptGenerated(generation, title, cards));
    pages.setComponentAt(1, uploadNotesPanel);
    setTreeEnabled(uploadNotesPanel, loginModel.getUser() != null && !loginModel.isBusy());
  }

  private void acceptGenerated(long generation, String title, List<UploadNotesState.Card> cards) {
    if (generation != sessionGeneration || currentUserId() == null) { return; }
    // Cloud requests capture immutable snapshots on the serial worker. Delay a PDF
    // result until that worker's operation finishes, so it cannot mutate the repo
    // while a snapshot/list/load is being captured or installed.
    if (loginModel.isBusy()) {
      final List<UploadNotesState.Card> captured = List.copyOf(cards);
      deferredGenerated.add(() -> acceptGenerated(generation, title, captured));
      return;
    }
    final List<String> questions = new ArrayList<>();
    final List<String> answers = new ArrayList<>();
    for (UploadNotesState.Card card : cards) {
      questions.add(card.getQuestion());
      answers.add(card.getAnswer());
    }
    createStudySetController.createFromNotes(currentUserId(), title, questions, answers);
    viewManagerModel.setActiveView(CreateStudySetView.VIEW_NAME);
    pages.setSelectedComponent(cardPanel);
  }

  private void drainGeneratedResults() {
    if (loginModel.isBusy() || deferredGenerated.isEmpty()) { return; }
    List<Runnable> results = new ArrayList<>(deferredGenerated);
    deferredGenerated.clear();
    for (Runnable result : results) { result.run(); }
  }

  /**
   * Starts editing a study set that the user chose in the panel: selects it in the edit
   * state and switches to the edit study set view.
   *
   * @param item the study set whose Edit button was clicked
   */
  private void editStudySet(CreateSetState.Item item) {
    editStudySetViewModel.getState().select(item.getId(), item.getName());
    editStudySetViewModel.firePropertyChanged();
    viewManagerModel.setActiveView(EditStudySetView.VIEW_NAME);
  }

  /**
   * Creates the edit study set view and its view model, and makes the Edit buttons in the
   * study set panel open it. After a successful edit, or on Cancel, it returns to the create
   * study set view, which shows the list. Requires {@link #addCreateStudySetView()}.
   *
   * @return this builder, for chaining
   */
  public AppBuilder addEditStudySetView() {
    editStudySetViewModel = new EditStudySetViewModel();
    editStudySetView = new EditStudySetView(
        editStudySetViewModel,
        this::currentUserId,
        name -> JOptionPane.showConfirmDialog(cardPanel,
            "Remove \"" + name + "\"? Save All applies the deletion if this set is already saved."
                + "\nRefresh discards all unsaved changes and reloads what is saved in your account.",
            "Delete study set", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION, // extension 4a
        () -> viewManagerModel.setActiveView(CreateStudySetView.VIEW_NAME),
        () -> viewManagerModel.setActiveView(CreateStudySetView.VIEW_NAME));
    cardPanel.add(editStudySetView, EditStudySetView.VIEW_NAME);
    createStudySetView.setEditHandler(this::editStudySet);
    return this;
  }

  /**
   * Creates the Edit Study Set interactor, presenter and controller, and gives the
   * controller to the view. Requires {@link #addCreateStudySetView()},
   * {@link #addStudySetView()} and {@link #addEditStudySetView()} to have been called.
   *
   * @return this builder, for chaining
   */
  public AppBuilder addEditStudySetUseCase() {
    final EditStudySetPresenter presenter = new EditStudySetPresenter(
        editStudySetViewModel, createStudySetViewModel, studySetViewModel);
    final EditStudySetInteractor interactor =
        new EditStudySetInteractor(studySetDao, presenter);
    final EditStudySetController controller = new EditStudySetController(interactor);
    editStudySetView.setController(controller);
    createStudySetView.setMoveHandler((item, delta) ->
        controller.moveBy(currentUserId(), item.getId(), delta));
    return this;
  }

}
