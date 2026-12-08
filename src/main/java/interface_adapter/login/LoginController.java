package interface_adapter.login;

import java.util.Arrays;
import java.util.Objects;
import java.util.concurrent.Executor;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInputData;

/** Captures login input on the UI thread and runs authentication on a serial worker. */
public final class LoginController {
  private final LoginInputBoundary login;
  private final LoginInteraction interaction;
  private final Executor worker;
  private final Executor ui;
  private final Runnable clearLocal;
  private final Runnable authenticated;

  public LoginController(LoginInputBoundary login,
      LoginInteraction interaction, Executor worker, Executor ui, Runnable clearLocal) {
    this(login, interaction, worker, ui, clearLocal, () -> { });
  }

  public LoginController(LoginInputBoundary login,
      LoginInteraction interaction, Executor worker, Executor ui, Runnable clearLocal, Runnable authenticated) {
    this.authenticated = authenticated;
    this.login = login;
    this.interaction = interaction;
    this.worker = worker;
    this.ui = ui;
    this.clearLocal = clearLocal;
  }

  public void login(String email, char[] password, boolean signup) {
    if (interaction.isBusy()) {
      if (password != null) { Arrays.fill(password, '\0'); }
      return;
    }
    String previousScope = interaction.sessionScope();
    LoginInputData input = new LoginInputData(email, password, signup, interaction.requiredUserId());
    interaction.authenticationStarted(signup);
    try {
      worker.execute(() -> {
        try { login.execute(input); }
        catch (RuntimeException exception) {
          ui.execute(interaction::authenticationFailedToFinish);
        } finally {
          if (password != null) { Arrays.fill(password, '\0'); }
          ui.execute(() -> {
            interaction.authenticationFinished();
            if (!signup && !Objects.equals(previousScope, interaction.sessionScope())) {
              authenticated.run();
            }
          });
        }
      });
    } catch (RuntimeException exception) {
      if (password != null) { Arrays.fill(password, '\0'); }
      interaction.authenticationFailedToStart();
    }
  }

  /** Called only after the application has confirmed discarding local work. */
  public void logout() {
    if (interaction.isBusy()) { return; }
    login.logout();
    clearLocal.run();
    interaction.signedOut();
  }
}
