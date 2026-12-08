package interface_adapter.login;

import java.util.concurrent.Executor;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;

/** Presents the login lifecycle and marshals authentication results onto the UI thread. */
public final class LoginPresenter implements LoginOutputBoundary, LoginInteraction {
  private final LoginViewModel model;
  private final Executor ui;
  private final Runnable authenticated;

  public LoginPresenter(LoginViewModel model, Executor ui, Runnable authenticated) {
    this.model = model;
    this.ui = ui;
    this.authenticated = authenticated;
  }

  @Override public boolean isBusy() { return model.isBusy(); }

  @Override public String requiredUserId() {
    LoginViewModel.Account user = model.getUser();
    return user == null ? null : user.getId();
  }

  @Override public void authenticationStarted(boolean signup) {
    model.updateAuthentication(true, signup ? "Submitting signup..." : "Logging in...");
  }

  @Override public void authenticationFailedToStart() {
    model.updateAuthentication(false, "Authentication could not start. Retry when ready.");
  }

  @Override public void authenticationFailedToFinish() {
    failed("Authentication could not finish. Retry when ready.");
  }

  @Override public void loggedIn(LoginOutputData output) {
    ui.execute(() -> {
      model.finishAccountChange(new LoginViewModel.Account(output.userId, output.email),
          "Logged in. Preparing your study sets and flashcards...");
      authenticated.run();
    });
  }

  @Override public void signupSubmitted(String message) {
    ui.execute(() -> model.updateAuthentication(false, message));
  }

  @Override public void failed(String message) {
    ui.execute(() -> model.updateAuthentication(false, message));
  }

  @Override public void loggedOut() {
    ui.execute(() -> model.finishAccountChange(null, "Logged out. Log in to load your saved study sets."));
  }
}
