package interface_adapter.show_cards;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/**
 * The View Model for the View Flashcards use case.
 */
public class ShowCardsViewModel {
  public static final String STATE_PROPERTY = "state";

  private final PropertyChangeSupport support = new PropertyChangeSupport(this);
  private final ShowCardsState state = new ShowCardsState();

  /**
   * Creates a view model with no flashcards.
   */
  public ShowCardsViewModel() { }

  /**
   * Returns the current state.
   *
   * @return the current state
   */
  public ShowCardsState getState() { return state; }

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
