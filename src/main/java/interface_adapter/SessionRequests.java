package interface_adapter;

import java.util.concurrent.Executor;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Runs study set requests on the session worker and holds the UI busy until they finish. */
public final class SessionRequests {
  private final Supplier<String> currentUserId;
  private final BooleanSupplier isBusy;
  private final Consumer<Boolean> setBusy;
  private final Consumer<String> showMessage;
  private final Executor worker;
  private final Executor ui;

  public SessionRequests(Supplier<String> currentUserId, BooleanSupplier isBusy, Consumer<Boolean> setBusy,
      Consumer<String> showMessage, Executor worker, Executor ui) {
    this.currentUserId = currentUserId;
    this.isBusy = isBusy;
    this.setBusy = setBusy;
    this.showMessage = showMessage;
    this.worker = worker;
    this.ui = ui;
  }

  public void submit(String message, Consumer<String> task) {
    submit(message, () -> true, task);
  }

  /** Captures the account on the UI thread and optionally confirms before queuing the request. */
  public void submit(String message, BooleanSupplier confirm, Consumer<String> task) {
    if (isBusy.getAsBoolean()) {
      return;
    }
    String userId = currentUserId.get();
    // A modal confirmation can run a nested event loop. Hold the busy state
    // while asking so other requests and pending PDF results wait.
    setBusy.accept(true);
    try {
      if (!confirm.getAsBoolean()) {
        setBusy.accept(false);
        return;
      }
      showMessage.accept(message);
      worker.execute(() -> {
        try {
          task.accept(userId);
        } catch (RuntimeException exception) {
          ui.execute(() -> showMessage.accept(
              "The operation could not finish. Local changes were kept; retry when ready."));
        } finally {
          ui.execute(() -> setBusy.accept(false));
        }
      });
    } catch (RuntimeException exception) {
      setBusy.accept(false);
      showMessage.accept("The operation could not start. Local changes were kept; retry when ready.");
    }
  }
}
