package interface_adapter.study_set;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * Holds the {@link OpenSetState} and notifies the study set view when it changes.
 */
public class StudySetViewModel {
  public static final String VIEW_NAME = "study set";
  public static final String STATE_PROPERTY = "state";

  private final PropertyChangeSupport support = new PropertyChangeSupport(this);
  private final OpenSetState state = new OpenSetState();

  /**
   * Creates a view model with no study set open.
   */
  public StudySetViewModel() { }

  /**
   * Returns the current state.
   *
   * @return the current state
   */
  public OpenSetState getState() { return state; }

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