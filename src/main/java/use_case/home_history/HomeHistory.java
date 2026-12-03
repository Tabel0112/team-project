package use_case.home_history;

public interface HomeHistory {
  boolean canUndo();
  boolean canRedo();
  void undo();
  void redo();
}
