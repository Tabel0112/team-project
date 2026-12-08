package interface_adapter;

import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;

/**
 * Runs cloud requests for the signed-in account one at a time on a background
 * worker. While a request runs, the session is marked busy so no other login or
 * cloud request can start.
 */
public final class SessionRequests {
  private final AccountSession session;
  private final Executor worker;
  private final Executor ui;

  /**
   * Creates the request runner.
   *
   * @param session the signed-in account and whether a request is running
   * @param worker  runs requests in the background, one at a time
   * @param ui      runs updates on the user interface thread
   */
  public SessionRequests(AccountSession session, Executor worker, Executor ui) {
    this.session = session;
    this.worker = worker;
    this.ui = ui;
  }

  /**
   * Returns the signed-in user's id.
   *
   * @return the user's id, or null when nobody is signed in
   */
  public String userId() { return session.currentUserId(); }

  /**
   * Runs a request in the background unless another request is already running.
   *
   * @param message the status to show while it runs
   * @param task    the request to run
   */
  public void submit(String message, Runnable task) {
    submit(message, () -> true, task);
  }

  /**
   * Asks for confirmation, then runs a request in the background unless another
   * request is already running.
   *
   * @param message the status to show while it runs
   * @param confirm asks the user to confirm; returning false cancels the request
   * @param task    the request to run
   */
  public void submit(String message, BooleanSupplier confirm, Runnable task) {
    if (session.isBusy()) { return; }
    // The modal confirmation can run a nested EDT loop. Defer PDF completions
    // and block other cloud actions before asking, including when the user cancels.
    session.setBusy(true);
    try {
      if (!confirm.getAsBoolean()) { session.setBusy(false); return; }
      session.message(message);
      worker.execute(() -> {
        try { task.run(); }
        catch (RuntimeException exception) {
          ui.execute(() -> session.message(
              "The operation could not finish. Local changes were kept; retry when ready."));
        } finally { ui.execute(() -> session.setBusy(false)); }
      });
    } catch (RuntimeException exception) {
      session.setBusy(false);
      session.message("The operation could not start. Local changes were kept; retry when ready.");
    }
  }
}
