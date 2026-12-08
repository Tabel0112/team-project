package interface_adapter;

import data_access.InMemoryStudySetDataAccessObject;
import entity.StudySet;
import entity.User;
import interface_adapter.login.LoginController;
import interface_adapter.login.LoginPresenter;
import interface_adapter.login.LoginViewModel;
import interface_adapter.create_study_set.CreateStudySetViewModel;
import interface_adapter.load_study_sets.LoadStudySetsController;
import interface_adapter.load_study_sets.LoadStudySetsPresenter;
import interface_adapter.save_study_set.SaveStudySetController;
import interface_adapter.save_study_set.SaveStudySetPresenter;
import interface_adapter.study_set.StudySetViewModel;
import java.util.ArrayDeque;
import java.util.Queue;
import java.util.List;
import java.util.concurrent.Executor;
import javax.swing.JButton;
import javax.swing.SwingUtilities;
import org.junit.Test;
import use_case.cloud.CloudException;
import use_case.cloud.SetSummary;
import use_case.cloud.WorkspaceSnapshot;
import use_case.save_study_set.SaveAllStudySetsOutputData;
import view.CloudPanel;
import use_case.load_study_sets.LoadStudySetsInputBoundary;
import use_case.login.LoginDataAccessInterface;
import use_case.login.LoginInteractor;
import static org.junit.Assert.*;

public class StudySetSessionTest {
  @Test public void asyncCloudRequestBlocksDuplicateSaveLogoutAndAuthOnSharedModel() {
    LoginViewModel model = new LoginViewModel(); model.setUser(new LoginViewModel.Account("user", "email"));
    Tasks worker = new Tasks(), ui = new Tasks();
    InMemoryStudySetDataAccessObject local = new InMemoryStudySetDataAccessObject();
    local.save("user", new StudySet("set", "Course"));
    final int[] calls = {0}; Auth auth = new Auth();
    SaveStudySetController controller = new SaveStudySetController(input -> {
      assertEquals("user", input.userId);
      assertEquals("set", input.setId);
      calls[0]++;
    }, user -> fail("No batch save expected"), requests(model, worker, ui));
    LoginPresenter presenter = new LoginPresenter(model, ui, () -> fail("No login expected"));
    LoginController login = new LoginController(new LoginInteractor(auth, local::clear, presenter),
        presenter, worker);
    controller.save("set");
    assertTrue(model.isBusy()); assertEquals(0, calls[0]);
    controller.save("different"); login.logout();
    char[] password = "discard".toCharArray(); login.login("email", password, false);
    assertEquals('\0', password[0]);
    assertEquals(1, worker.tasks.size()); assertTrue(local.hasUnsaved("user"));
    worker.drain(); assertEquals(1, calls[0]); assertTrue(model.isBusy());
    ui.drain(); assertFalse(model.isBusy()); assertEquals("user", model.getUser().getId());
  }
  @Test public void successfulLoginLoadsListAfterUiResultsAndFailedReauthKeepsErrorAndDrafts() {
    LoginViewModel model = new LoginViewModel();
    Tasks worker = new Tasks(), ui = new Tasks();
    final int[] lists = {0}; final boolean[] failAuth = {false};
    Auth auth = new Auth() {
      @Override public User login(String email, char[] password, String required) throws CloudException {
        if (failAuth[0]) { throw new CloudException("Reauthentication failed; drafts kept"); }
        return new User("user", email);
      }
    };
    LoadStudySetsController load = new LoadStudySetsController(
        new LoadStub() { @Override public void list(String user) { lists[0]++; } }, requests(model, worker, ui));
    LoginPresenter loginPresenter = new LoginPresenter(model, ui, load::list);
    LoginController controller = new LoginController(
        new LoginInteractor(auth, () -> fail("Login must keep the workspace"), loginPresenter),
        loginPresenter, worker);
    controller.login("student@example.test", "example".toCharArray(), false);
    load.list(); assertEquals(1, worker.tasks.size());
    worker.drain(); assertNull(model.getUser()); ui.drain();
    assertEquals("user", model.getUser().getId()); assertTrue(model.isBusy());
    worker.drain(); ui.drain(); assertEquals(1, lists[0]); assertFalse(model.isBusy());
    failAuth[0] = true;
    controller.login("student@example.test", "example".toCharArray(), false);
    worker.drain(); ui.drain();
    assertEquals(1, lists[0]); assertEquals("Reauthentication failed; drafts kept", model.getMessage());
  }
  @Test public void successfulSameAccountReauthenticationReusesFullWorkspaceAndPendingEdits() throws Exception {
    LoginViewModel model = new LoginViewModel(); Tasks worker = new Tasks(), ui = new Tasks();
    InMemoryStudySetDataAccessObject local = new InMemoryStudySetDataAccessObject();
    final int[] downloads = {0};
    final int[] completedLogins = {0};
    Auth auth = new Auth() {
      @Override public User login(String email, char[] password, String required) {
        if (required != null) { assertEquals("user", required); }
        return new User("user", email);
      }
    };
    CreateStudySetViewModel list = new CreateStudySetViewModel();
    LoadStudySetsPresenter presenter = new LoadStudySetsPresenter(model::message, list, new StudySetViewModel(),
        new ViewManagerModel(), ui, () -> fail("Reauthentication must not reset views"));
    LoadStudySetsController load = new LoadStudySetsController(
        new use_case.load_study_sets.LoadStudySetsInteractor(local, user -> {
          downloads[0]++;
          return new WorkspaceSnapshot(0, List.of(new use_case.cloud.SetSnapshot("set", "Saved", 3,
              List.of(new use_case.cloud.SetSnapshot.Card("card", "Q", "A", 0)))));
        }, presenter), requests(model, worker, ui));
    LoginPresenter loginPresenter = new LoginPresenter(model, ui, () -> {
      assertEquals("user", model.getUser().getId());
      assertFalse(model.isBusy());
      completedLogins[0]++;
      load.list();
    });
    LoginController login = new LoginController(
        new LoginInteractor(auth, () -> fail("No clearing on reauthentication"), loginPresenter),
        loginPresenter, worker);
    login.login("student@example.test", "fixture".toCharArray(), false);
    worker.drain(); ui.drain();
    assertTrue(model.isBusy()); assertTrue(list.getState().getStudySets().isEmpty());
    worker.drain(); assertTrue(list.getState().getStudySets().isEmpty()); ui.drain();
    assertEquals(1, list.getState().getStudySets().get(0).getCardCount());
    local.rename("user", "set", "Keep rename");
    StudySet working = local.getStudySetById("set");
    working.getCardsList().addCard(new entity.Flashcard("Unsaved", "Answer"));
    use_case.cloud.SaveRequest pending = local.pendingOrCapture("user", "set");
    String oldScope = model.scope();
    login.login("student@example.test", "fixture".toCharArray(), false);
    worker.drain(); ui.drain(); worker.drain(); ui.drain();
    assertNotEquals(oldScope, model.scope()); assertEquals(1, downloads[0]);
    assertEquals(2, completedLogins[0]);
    assertSame(working, local.getStudySetById("set")); assertSame(pending, local.pendingOrCapture("user", "set"));
    assertTrue(local.hasUnsaved("user")); assertFalse(model.isBusy());
    assertEquals("Keep rename", list.getState().getStudySets().get(0).getName());
    assertEquals(2, list.getState().getStudySets().get(0).getCardCount());
  }
  @Test public void saveAllButtonNeedsNoOpenSetAndBusyWorkerGuardsQueuedDeletionUntilExplicitLogout() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      LoginViewModel model = new LoginViewModel(); model.setUser(new LoginViewModel.Account("user", "email"));
      Tasks worker = new Tasks(), ui = new Tasks();
      InMemoryStudySetDataAccessObject local = new InMemoryStudySetDataAccessObject();
      local.mergeSummaries("user", List.of(new SetSummary("remote", "Remote")));
      local.delete("user", "remote");
      assertTrue(local.hasUnsaved("user")); assertTrue(local.summaries("user").isEmpty());
      final int[] batches = {0};
      SessionRequests requests = requests(model, worker, ui);
      SaveStudySetController controller = new SaveStudySetController(input -> fail("No single-set save"), user -> {
        assertEquals("user", user); batches[0]++;
      }, requests);
      LoadStudySetsController load = new LoadStudySetsController(new LoadStub(), requests);
      LoginPresenter presenter = new LoginPresenter(model, Runnable::run, () -> fail("No login expected"));
      LoginController login = new LoginController(new LoginInteractor(new Auth(), local::clear, presenter),
          presenter, worker);
      CloudPanel panel = new CloudPanel(model, controller, load, () -> true);
      JButton saveAll = null;
      for (java.awt.Component child : panel.getComponents()) {
        if (child instanceof JButton && "Save All".equals(((JButton) child).getText())) {
          saveAll = (JButton) child;
        }
      }
      assertNotNull(saveAll); saveAll.doClick(); assertFalse(saveAll.isEnabled());
      controller.saveAll(); login.logout();
      assertTrue(model.isBusy()); assertEquals(1, worker.tasks.size()); assertEquals(0, batches[0]);
      assertTrue(local.hasUnsaved("user")); assertNotNull(model.getUser());
      worker.drain(); assertTrue(model.isBusy()); ui.drain();
      assertEquals(1, batches[0]); assertFalse(model.isBusy()); assertTrue(saveAll.isEnabled());
      assertTrue(local.hasUnsaved("user"));
      login.logout(); // AppBuilder calls this only after explicit discard confirmation.
      assertNull(model.getUser()); assertFalse(local.hasUnsaved("user"));
      assertTrue(local.pendingDeletions("user").isEmpty());
    });
  }
  @Test public void batchPresenterReportsPartialCountsOnceOnUi() {
    LoginViewModel model = new LoginViewModel(); Tasks ui = new Tasks();
    StudySetViewModel set = new StudySetViewModel();
    SaveStudySetPresenter presenter = new SaveStudySetPresenter(model::message, set, ui);
    String previous = model.getMessage();
    presenter.savedAll(new SaveAllStudySetsOutputData(2, 1, false, List.of("Delete: offline"), true));
    assertEquals(previous, model.getMessage()); assertEquals(1, ui.tasks.size());
    ui.drain();
    assertTrue(model.getMessage().contains("Saved 2 study sets. Deleted 1 study set."));
    assertTrue(model.getMessage().contains("1 operation failed"));
    assertTrue(model.getMessage().contains("Pending work was kept"));
    assertEquals(model.getMessage(), set.getState().getMessage());
    presenter.savedAll(new SaveAllStudySetsOutputData(0, 0, false, List.of(), false)); ui.drain();
    assertEquals("No unsaved study changes.", model.getMessage());
    presenter.savedAll(new SaveAllStudySetsOutputData(0, 0, true, List.of(), false)); ui.drain();
    assertEquals("Saved study set order.", model.getMessage());
  }
  @Test public void cancelledRefreshMarksBusyBeforePromptAndDoesNotChangeStatusOrQueueAnyRequest() {
    LoginViewModel model = new LoginViewModel(); model.setUser(new LoginViewModel.Account("user", "email"));
    Tasks worker = new Tasks(), ui = new Tasks(); String previous = model.getMessage();
    SessionRequests requests = requests(model, worker, ui);
    LoadStudySetsController controller = new LoadStudySetsController(new LoadStub() {
      @Override public void list(String user) { fail("No list on cancellation"); }
      @Override public void refresh(String user) { fail("No refresh on cancellation"); }
    }, requests);
    SaveStudySetController save = new SaveStudySetController(input -> fail("No single-set save"),
        user -> fail("No batch save on cancellation"), requests);
    controller.refresh(() -> {
      assertTrue(model.isBusy());
      controller.list(); save.saveAll();
      controller.refresh(() -> { fail("No nested confirmation while busy"); return true; });
      return false;
    });
    assertFalse(model.isBusy()); assertEquals(previous, model.getMessage());
    assertTrue(worker.tasks.isEmpty()); assertTrue(ui.tasks.isEmpty());
    assertEquals("user", model.getUser().getId());
  }
  @Test public void acceptedRefreshUsesSeparateBackgroundBoundaryUntilUiResultsFinish() {
    LoginViewModel model = new LoginViewModel(); model.setUser(new LoginViewModel.Account("user", "email"));
    Tasks worker = new Tasks(), ui = new Tasks(); final int[] refreshes = {0};
    LoadStudySetsController controller = new LoadStudySetsController(new LoadStub() {
      @Override public void list(String user) { fail("Explicit refresh must reset through its own boundary"); }
      @Override public void refresh(String user) { assertEquals("user", user); refreshes[0]++; }
    }, requests(model, worker, ui));
    controller.refresh(() -> true); assertTrue(model.isBusy()); assertEquals(0, refreshes[0]);
    controller.refresh(() -> { fail("No duplicate prompt"); return true; });
    assertEquals(1, worker.tasks.size()); worker.drain();
    assertTrue(model.isBusy()); assertEquals(1, refreshes[0]);
    ui.drain(); assertFalse(model.isBusy()); assertEquals("user", model.getUser().getId());
  }
  private static SessionRequests requests(LoginViewModel model, Executor worker, Executor ui) {
    return new SessionRequests(() -> model.getUser() == null ? null : model.getUser().getId(),
        model::isBusy, model::setBusy, model::message, worker, ui);
  }
  private static class Tasks implements Executor {
    final Queue<Runnable> tasks = new ArrayDeque<>();
    public void execute(Runnable task) { tasks.add(task); }
    void drain() { while (!tasks.isEmpty()) { tasks.remove().run(); } }
  }
  private static class LoadStub implements LoadStudySetsInputBoundary {
    public void list(String user) { }
    public void refresh(String user) { }
    public void open(String user, String set) { }
  }
  private static class Auth implements LoginDataAccessInterface {
    public User login(String email, char[] password, String required) throws CloudException { return null; }
    public void signup(String email, char[] password) { }
    public void forgetSession() { }
  }
}
