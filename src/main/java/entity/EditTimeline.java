package entity;

/** A reversible edit history with positions on the shared memento sequence. */
public interface EditTimeline {
  long undoOrder();
  long redoOrder();
  long lastEdit();
  void undo();
  void redo();
}
