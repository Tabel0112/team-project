package interface_adapter.text_zoom;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/** Stores the zoom control state and notifies listeners when it changes. */
public final class TextZoomViewModel {
    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);
    private TextZoomState state;

    public TextZoomState getState() { return state; }

    public void setState(TextZoomState next) {
        TextZoomState previous = state;
        state = next;
        changes.firePropertyChange("state", previous, next);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }
}
