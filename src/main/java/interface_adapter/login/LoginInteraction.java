package interface_adapter.login;

/** Reads session state and presents login progress on the UI thread. */
public interface LoginInteraction {
  boolean isBusy();

  String requiredUserId();

  void authenticationStarted(boolean signup);

  void authenticationFailedToStart();

  void authenticationFailedToFinish();
}
