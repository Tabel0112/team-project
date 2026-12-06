package entity;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.atomic.AtomicLong;

/** Keeps the most recent 100 immutable snapshots for one working copy. */
public final class MementoHistory<T> {
  private final Deque<Entry<T>> past = new ArrayDeque<>();
  private final Deque<Entry<T>> future = new ArrayDeque<>();

  private static final AtomicLong SEQUENCE = new AtomicLong();
  private long lastEdit;

  private static final class Entry<T> {
    final long order = SEQUENCE.incrementAndGet();
    final T value;
    Entry(T value) { this.value = value; }
  }

  public long undoOrder() { return past.isEmpty() ? 0 : past.element().order; }
  public long redoOrder() { return future.isEmpty() ? 0 : future.element().order; }
  public long lastEdit() { return lastEdit; }

  public void record(T before) {
    if (past.size() == 100) { past.removeLast(); }
    past.push(new Entry<>(before));
    lastEdit = undoOrder();
    future.clear();
  }

  public boolean canUndo() { return !past.isEmpty(); }
  public boolean canRedo() { return !future.isEmpty(); }

  public T previous() { return past.element().value; }
  public T next() { return future.element().value; }

  public T undo(T current) {
    future.push(new Entry<>(current));
    return past.pop().value;
  }

  public T redo(T current) {
    past.push(new Entry<>(current));
    return future.pop().value;
  }
}
