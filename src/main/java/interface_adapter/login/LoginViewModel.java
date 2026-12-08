package interface_adapter.login;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/** Authentication display state. Mutated only on Swing's event thread. */
public final class LoginViewModel {
  private final PropertyChangeSupport changes = new PropertyChangeSupport(this);
  private Account user;
  private boolean busy;
  private String message = "Log in to load your study sets. Local changes are saved only when you click Save All.";
  private long generation;
  public Account getUser() { return user; }
  public boolean isBusy() { return busy; }
  public String getMessage() { return message; }
  public String scope() { return user == null ? null : user.getId() + ":" + generation; }
  public void setUser(Account user) {
    changeAccount(user);
    fire();
  }
  public void setBusy(boolean busy) { this.busy = busy; fire(); }
  public void message(String message) { this.message = message; fire(); }

  void updateAuthentication(boolean busy, String message) {
    this.busy = busy;
    this.message = message;
    fire();
  }

  void finishAccountChange(Account user, String message) {
    changeAccount(user);
    updateAuthentication(false, message);
  }

  private void changeAccount(Account user) {
    this.user = user;
    // Reauthentication still invalidates callbacks started in the earlier session.
    generation++;
  }

  private void fire() { changes.firePropertyChange("state", null, this); }
  public void addPropertyChangeListener(PropertyChangeListener listener) {
    changes.addPropertyChangeListener(listener);
  }

  /** The logged-in account as shown on screen: its id and email. */
  public static final class Account {
    private final String id;
    private final String email;

    public Account(String id, String email) {
      this.id = id;
      this.email = email;
    }

    public String getId() { return id; }

    public String getEmail() { return email; }
  }
}
