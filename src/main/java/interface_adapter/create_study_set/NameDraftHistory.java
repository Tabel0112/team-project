package interface_adapter.create_study_set;

import entity.EditTimeline;
import entity.MementoHistory;

/** Tracks word-sized edits to the uncommitted study set name. */
public final class NameDraftHistory implements EditTimeline {
  private MementoHistory<String> history = new MementoHistory<>();
  private String value = "";
  private int nextOffset = -1;

  public String value() { return value; }
  public long undoOrder() { return history.undoOrder(); }
  public long redoOrder() { return history.redoOrder(); }
  public long lastEdit() { return history.lastEdit(); }
  public void undo() { value = history.undo(value); endTypingGroup(); }
  public void redo() { value = history.redo(value); endTypingGroup(); }
  public void endTypingGroup() { nextOffset = -1; }

  public void reset() {
    history = new MementoHistory<>();
    value = "";
    endTypingGroup();
  }

  public void changed(String current, int offset, boolean typed) {
    if (!typed || offset != nextOffset || offset == 0
        || (Character.isWhitespace(value.charAt(offset - 1))
            && !Character.isWhitespace(current.charAt(offset)))) {
      history.record(value);
    }
    nextOffset = typed ? offset + 1 : -1;
    value = current;
  }
}
