package interface_adapter.upload_notes;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;

/** Stores the upload state and notifies listeners when it changes. */
public final class UploadNotesViewModel {
    private final PropertyChangeSupport changes = new PropertyChangeSupport(this);
    private UploadNotesState state;

    public UploadNotesState getState() { return state; }

    public void setState(UploadNotesState next) {
        UploadNotesState previous = state;
        state = next;
        changes.firePropertyChange("state", previous, next);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        changes.addPropertyChangeListener(listener);
    }
}
