package interface_adapter.login;

import java.util.Arrays;
import java.util.concurrent.Executor;
import use_case.login.LoginInputBoundary;
import use_case.login.LoginInputData;

/** Captures login input on the UI thread and runs authentication on a serial worker. */
public final class LoginController {
  private final LoginInputBoundary login;
  private final LoginInteraction interaction;
  private final Executor worker;

  public LoginController(LoginInputBoundary login, LoginInteraction interaction, Executor worker) {
    this.login = login;
    this.interaction = interaction;
    this.worker = worker;
  }

  public void login(String email, char[] password, boolean signup) {
    if (interaction.isBusy()) {
      if (password != null) { Arrays.fill(password, '\0'); }
      return;
    }
    LoginInputData input = new LoginInputData(email, password, signup, interaction.requiredUserId());
    interaction.authenticationStarted(signup);
    try {
      worker.execute(() -> {
        try { login.execute(input); }
        catch (RuntimeException exception) {
          interaction.authenticationFailedToFinish();
        } finally {
          if (password != null) { Arrays.fill(password, '\0'); }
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
  }
}
