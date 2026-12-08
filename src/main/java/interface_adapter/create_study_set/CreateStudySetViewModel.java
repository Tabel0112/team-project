package interface_adapter.create_study_set;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * The View Model for the Create Study Set use case.
 */
public class CreateStudySetViewModel {
  public static final String STATE_PROPERTY = "state";
  private final PropertyChangeSupport support = new PropertyChangeSupport(this);
  private CreateSetState state = new CreateSetState();

  /**
   * Creates a view model with an empty state.
   */
  public CreateStudySetViewModel() { }

  /**
   * Returns the current state.
   *
   * @return the current state
   */
  public CreateSetState getState() { return state; }

  /**
   * Replaces the current state.
   *
   * @param state the new state
   */
  public void setState(CreateSetState state) { this.state = state; }

  /**
   * Notifies all listeners that the state has changed.
   */
  public void firePropertyChanged() {
    support.firePropertyChange(STATE_PROPERTY, null, state);
  }

  /**
   * Registers a listener for state changes.
   *
   * @param listener the listener to notify when the state changes
   */
  public void addPropertyChangeListener(PropertyChangeListener listener) {
    support.addPropertyChangeListener(listener);
  }
}