package interface_adapter;

/**
 * What controllers need to know about the signed-in account and the request in
 * progress. The login view model implements it, so controllers depend on this
 * abstraction instead of on a view model.
 */
public interface AccountSession {
  /**
   * Returns the signed-in user's id.
   *
   * @return the user's id, or null when nobody is signed in
   */
  String currentUserId();

  /**
   * Returns an id for the current sign-in. It changes on every login or logout, so a
   * request can tell whether the account changed while it was running.
   *
   * @return the current sign-in's id, or null when nobody is signed in
   */
  String scope();

  /**
   * Returns whether a login or cloud request is running.
   *
   * @return true while a request is running
   */
  boolean isBusy();

  /**
   * Marks whether a login or cloud request is running.
   *
   * @param busy true while a request is running
   */
  void setBusy(boolean busy);

  /**
   * Shows a status message to the user.
   *
   * @param message the message to show
   */
  void message(String message);

  /**
   * Signs the account out on screen and shows a message.
   *
   * @param message the message to show
   */
  void signOut(String message);
}
