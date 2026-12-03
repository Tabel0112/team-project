package interface_adapter.create_study_set;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

/**
 * The View Model for the Create Study Set use case.
 */
public class CreateStudySetViewModel {
  public static final String STATE_PROPERTY = "state";
  private final PropertyChangeSupport support = new PropertyChangeSupport(this);
  private CreateStudySetState state = new CreateStudySetState();

  /**
   * Creates a view model with an empty state.
   */
  public CreateStudySetViewModel() { }

  /**
   * Returns the current state.
   *
   * @return the current state
   */
  public CreateStudySetState getState() { return state; }

  /**
   * Replaces the current state.
   *
   * @param state the new state
   */
  public void setState(CreateStudySetState state) { this.state = state; }

  /** Updates the overview after adding, deleting, or restoring cards. */
  public void updateCardCount(String studySetId, int count) {
    List<CreateStudySetState.Item> items = new ArrayList<>(state.getStudySets());
    items.replaceAll(item -> item.getId().equals(studySetId)
        ? new CreateStudySetState.Item(item.getId(), item.getName(), count) : item);
    state.setStudySets(items);
    firePropertyChanged();
  }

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