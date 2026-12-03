package use_case.home_history;

import entity.EditTimeline;
import java.util.Collection;
import java.util.Comparator;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Stream;

/** Replays the most recent eligible edit across the draft and the current user's loaded sets. */
public final class HomeHistoryInteractor implements HomeHistory {
  private final Supplier<? extends Collection<EditTimeline>> saved;
  private final EditTimeline draft;

  public HomeHistoryInteractor(Supplier<? extends Collection<EditTimeline>> saved, EditTimeline draft) {
    this.saved = saved;
    this.draft = draft;
  }

  private Stream<EditTimeline> sources(Collection<EditTimeline> loaded) {
    return Stream.concat(loaded.stream(), Stream.of(draft));
  }

  private Optional<EditTimeline> latestUndo() {
    return sources(saved.get()).filter(source -> source.undoOrder() > 0)
        .max(Comparator.comparingLong(EditTimeline::undoOrder));
  }

  private Optional<EditTimeline> latestRedo() {
    Collection<EditTimeline> loaded = saved.get();
    long lastEdit = sources(loaded).mapToLong(EditTimeline::lastEdit).max().orElse(0);
    return sources(loaded).filter(source -> source.redoOrder() > lastEdit)
        .max(Comparator.comparingLong(EditTimeline::redoOrder));
  }

  public boolean canUndo() { return latestUndo().isPresent(); }
  public boolean canRedo() { return latestRedo().isPresent(); }
  public void undo() { latestUndo().ifPresent(EditTimeline::undo); }
  public void redo() { latestRedo().ifPresent(EditTimeline::redo); }
}
