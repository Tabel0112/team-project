package interface_adapter.login;

import java.util.concurrent.Executor;
import use_case.login.LoginOutputBoundary;
import use_case.login.LoginOutputData;

/** Presents the login lifecycle and marshals authentication results onto the UI thread. */
public final class LoginPresenter implements LoginOutputBoundary, LoginInteraction {
  private final LoginViewModel model;
  private final Executor ui;

  public LoginPresenter(LoginViewModel model, Executor ui) {
    this.model = model;
    this.ui = ui;
  }

  @Override public boolean isBusy() { return model.isBusy(); }

  @Override public String sessionScope() { return model.scope(); }

  @Override public String requiredUserId() {
    LoginViewModel.Account user = model.getUser();
    return user == null ? null : user.getId();
  }

  @Override public void authenticationStarted(boolean signup) {
    model.message(signup ? "Submitting signup..." : "Logging in...");
    model.setBusy(true);
  }

  @Override public void authenticationFinished() { model.setBusy(false); }

  @Override public void authenticationFailedToStart() {
    model.setBusy(false);
    model.message("Authentication could not start. Retry when ready.");
  }

  @Override public void authenticationFailedToFinish() {
    model.message("Authentication could not finish. Retry when ready.");
  }

  @Override public void signedOut() {
    model.setUser(null);
    model.message("Logged out. Log in to load your saved study sets.");
  }

  @Override public void loggedIn(LoginOutputData output) {
    ui.execute(() -> {
      model.setUser(new LoginViewModel.Account(output.userId, output.email));
      model.message("Logged in. Preparing your study sets and flashcards...");
    });
  }
  @Override public void signupSubmitted(String message) { ui.execute(() -> model.message(message)); }
  @Override public void failed(String message) { ui.execute(() -> model.message(message)); }
}
