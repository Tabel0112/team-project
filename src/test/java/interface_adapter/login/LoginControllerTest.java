package interface_adapter.login;

import entity.User;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;
import org.junit.Test;
import use_case.login.LoginDataAccessInterface;
import use_case.login.LoginInteractor;
import static org.junit.Assert.*;

public class LoginControllerTest {
  @Test public void authRunsOnWorkerAndResultsRunOnUiWhileBusyRejectsDuplicate() {
    Tasks worker = new Tasks(), ui = new Tasks();
    LoginViewModel model = new LoginViewModel();
    List<List<?>> notifications = new ArrayList<>();
    model.addPropertyChangeListener(event -> notifications.add(List.of(
        model.getUser() == null ? "" : model.getUser().getId(), model.isBusy(), model.getMessage())));
    Auth auth = new Auth();
    LoginPresenter presenter = new LoginPresenter(model, ui, () -> { });
    LoginController controller = new LoginController(new LoginInteractor(auth, () -> { }, presenter),
        presenter, worker);
    char[] password = "fixture".toCharArray();
    controller.login("a@example.test", password, false);
    assertTrue(model.isBusy()); assertEquals(0, auth.attempts); assertNull(model.getUser());
    char[] duplicate = "discard".toCharArray();
    controller.login("a@example.test", duplicate, false);
    assertEquals('\0', duplicate[0]); assertEquals(1, worker.tasks.size());
    controller.logout(); assertFalse(auth.forgot);
    worker.next(); assertEquals(1, auth.attempts); assertNull(model.getUser());
    assertEquals('\0', password[0]);
    assertEquals(List.of(List.of("", true, "Logging in...")), notifications);
    ui.next(); assertEquals("uid", model.getUser().getId()); assertFalse(model.isBusy());
    assertEquals(List.of(
        List.of("", true, "Logging in..."),
        List.of("uid", false, "Logged in. Preparing your study sets and flashcards...")), notifications);
    assertTrue(ui.tasks.isEmpty());
    controller.login("a@example.test", "again".toCharArray(), false);
    worker.next(); assertEquals("uid", auth.required); ui.drain();
  }
  @Test public void logoutForgetsSessionAndClearsLocalWorkBeforePublishingAnonymousState() {
    LoginViewModel model = new LoginViewModel(); model.setUser(new LoginViewModel.Account("uid", "a@example.test"));
    String oldScope = model.scope(); Auth auth = new Auth(); boolean[] cleared = {false};
    LoginPresenter presenter = new LoginPresenter(model, Runnable::run, () -> fail("Logout must not load"));
    LoginInteractor interactor = new LoginInteractor(auth, () -> {
      assertTrue(auth.forgot);
      assertNotNull(model.getUser());
      cleared[0] = true;
    }, presenter);
    LoginController controller = new LoginController(interactor, presenter, Runnable::run);
    controller.logout();
    assertTrue(auth.forgot); assertTrue(cleared[0]); assertNull(model.getUser()); assertNull(model.scope());
    model.setUser(new LoginViewModel.Account("uid", "a@example.test")); assertNotEquals(oldScope, model.scope());
  }

  @Test public void signupFinishesOnUiWithoutLoadingStudySets() {
    Tasks worker = new Tasks(), ui = new Tasks();
    LoginViewModel model = new LoginViewModel();
    Auth auth = new Auth();
    LoginPresenter presenter = new LoginPresenter(model, ui, () -> fail("Signup must not load"));
    LoginController controller = new LoginController(new LoginInteractor(auth, () -> { }, presenter),
        presenter, worker);
    char[] password = "fixture".toCharArray();
    controller.login("a@example.test", password, true);
    worker.next();
    assertTrue(model.isBusy());
    assertEquals(1, auth.signups);
    assertEquals('\0', password[0]);
    ui.next();
    assertFalse(model.isBusy());
    assertNull(model.getUser());
    assertTrue(model.getMessage().contains("check your email"));
  }

  @Test public void workerFailureFinishesOnUiWithoutLoadingStudySets() {
    Tasks worker = new Tasks(), ui = new Tasks();
    LoginViewModel model = new LoginViewModel();
    Auth auth = new Auth() {
      @Override public User login(String email, char[] password, String required) {
        throw new IllegalStateException("Internal details");
      }
    };
    LoginPresenter presenter = new LoginPresenter(model, ui, () -> fail("Failed login must not load"));
    LoginController controller = new LoginController(new LoginInteractor(auth, () -> { }, presenter),
        presenter, worker);
    char[] password = "fixture".toCharArray();
    controller.login("a@example.test", password, false);
    worker.next();
    assertTrue(model.isBusy());
    assertEquals('\0', password[0]);
    ui.next();
    assertFalse(model.isBusy());
    assertNull(model.getUser());
    assertEquals("Authentication could not finish. Retry when ready.", model.getMessage());
  }

  @Test public void rejectedWorkerClearsBusyAndWipesPasswordWithoutLoadingStudySets() {
    Tasks ui = new Tasks();
    LoginViewModel model = new LoginViewModel();
    Auth auth = new Auth();
    LoginPresenter presenter = new LoginPresenter(model, ui, () -> fail("Rejected login must not load"));
    LoginController controller = new LoginController(new LoginInteractor(auth, () -> { }, presenter),
        presenter, task -> { throw new RejectedExecutionException(); });
    char[] password = "fixture".toCharArray();
    controller.login("a@example.test", password, false);
    assertEquals(0, auth.attempts);
    assertEquals('\0', password[0]);
    assertFalse(model.isBusy());
    assertNull(model.getUser());
    assertTrue(ui.tasks.isEmpty());
    assertEquals("Authentication could not start. Retry when ready.", model.getMessage());
  }

  private static class Auth implements LoginDataAccessInterface {
    int attempts; int signups; String required; boolean forgot;
    public User login(String email, char[] password, String required) {
      attempts++; this.required = required; return new User("uid", email);
    }
    public void signup(String email, char[] password) { signups++; }
    public void forgetSession() { forgot = true; }
  }
  private static class Tasks implements Executor {
    final Queue<Runnable> tasks = new ArrayDeque<>();
    public void execute(Runnable task) { tasks.add(task); }
    void next() { tasks.remove().run(); }
    void drain() { while (!tasks.isEmpty()) { next(); } }
  }
}
