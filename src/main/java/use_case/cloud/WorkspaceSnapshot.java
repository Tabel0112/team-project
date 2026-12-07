package use_case.cloud;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** A validated, complete account download in saved study-set order. */
public final class WorkspaceSnapshot {
  public final long orderRevision;
  public final List<SetSnapshot> sets;

  public WorkspaceSnapshot(long orderRevision, List<SetSnapshot> snapshots) throws CloudException {
    try {
      if (orderRevision < 0) { throw new IllegalArgumentException(); }
      Set<String> sets = new HashSet<>();
      Set<String> cards = new HashSet<>();
      Set<String> names = new HashSet<>();
      for (SetSnapshot snapshot : snapshots) {
        if (snapshot.id.isBlank() || snapshot.name.isBlank() || snapshot.revision <= 0
            || !sets.add(snapshot.id) || !names.add(snapshot.name.toLowerCase(java.util.Locale.ROOT))) {
          throw new IllegalArgumentException();
        }
        for (int i = 0; i < snapshot.cards.size(); i++) {
          SetSnapshot.Card card = snapshot.cards.get(i);
          if (card.id.isBlank() || card.question.isBlank() || card.answer.isBlank()
              || card.position != i || !cards.add(card.id)) {
            throw new IllegalArgumentException();
          }
        }
      }
      this.orderRevision = orderRevision;
      this.sets = List.copyOf(snapshots);
    } catch (RuntimeException exception) {
      throw new CloudException("The cloud returned an invalid workspace. "
          + "Local changes were kept; use Refresh to retry.");
    }
  }
}
