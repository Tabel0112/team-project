package interface_adapter.login;

/** Reads session state and presents login progress on the UI thread. */
public interface LoginInteraction {
  boolean isBusy();

  String sessionScope();

  String requiredUserId();

  void authenticationStarted(boolean signup);

  void authenticationFinished();

  void authenticationFailedToStart();

  void authenticationFailedToFinish();

  void signedOut();
}
