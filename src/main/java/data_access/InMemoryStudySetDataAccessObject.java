package data_access;

import entity.EditTimeline;
import use_case.card_history.CardHistoryDataAccessInterface;
import entity.StudySet;
import entity.MementoHistory;
import use_case.edit_study_set.LocalHistory;
import use_case.add_flashcard.AddFlashcardDataAccessInterface;
import use_case.create_study_set.CreateStudySetDataAccessInterface;
import use_case.edit_study_set.EditStudySetDataAccessInterface;
import use_case.delete_flashcard.DeleteFlashcardDataAccessInterface;
import use_case.edit_flashcard.EditFlashcardDataAccessInterface;
import use_case.load_study_sets.LoadStudySetsWorkspace;
import use_case.practice_study_set.PracticeStudySetDataAccessInterface;
import use_case.reorder_flashcards.ReorderFlashcardsDataAccessInterface;
import use_case.show_cards.ShowCardsDataAccessInterface;
import use_case.cloud.*;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Shared local working repository. Its legacy save method registers a draft, never a cloud write. */
public class InMemoryStudySetDataAccessObject implements CreateStudySetDataAccessInterface,
    AddFlashcardDataAccessInterface, ShowCardsDataAccessInterface,
    EditFlashcardDataAccessInterface, DeleteFlashcardDataAccessInterface,
    PracticeStudySetDataAccessInterface, ReorderFlashcardsDataAccessInterface,
    EditStudySetDataAccessInterface, LocalHistory, WorkingStudySets, LoadStudySetsWorkspace,
    CardHistoryDataAccessInterface {
  private final Map<String, Map<String, StudySet>> sets = new LinkedHashMap<>();
  private final Map<String, Map<String, SetSummary>> indexes = new LinkedHashMap<>();
  private final Map<String, SetSnapshot> baselines = new LinkedHashMap<>();
  private final Map<String, SaveRequest> pending = new LinkedHashMap<>();
  // Presentation indexes may contain drafts after local reorder. Only cloud list
  // responses establish that an unopened set may need a remote deletion.
  private final Map<String, Set<String>> cloudListedIds = new LinkedHashMap<>();
  private final Map<String, Set<String>> deletions = new LinkedHashMap<>();
  private final Map<String, SaveRequest> deletionCreates = new LinkedHashMap<>();
  private final Set<String> loadedWorkspaces = new LinkedHashSet<>();
  private final Map<String, OrderState> orders = new LinkedHashMap<>();

  private final Map<String, MementoHistory<SetEdit>> histories = new LinkedHashMap<>();

  private enum Change { MEMBERSHIP, NAME, POSITION }

  private static final class OrderState {
    // New sets append to the expected order. Membership alone is handled by set saves/deletes.
    private LinkedHashSet<String> baseline = new LinkedHashSet<>();
    private long revision;
    private StudySetOrderRequest pending;

    private void prioritize(List<String> ids) {
      LinkedHashSet<String> combined = new LinkedHashSet<>(ids);
      combined.addAll(baseline);
      baseline = combined;
    }
  }

  /** Only the affected entry is restored. Other sets keep their current cards and cloud state. */
  private static final class SetEdit {
    final Change change;
    final String id;
    final int position;
    final String name;
    final StudySet loaded;
    final SetSnapshot baseline;
    final SaveRequest pendingSave;

    SetEdit(Change change, String id, int position, String name, StudySet loaded,
            SetSnapshot baseline, SaveRequest pendingSave) {
      this.change = change;
      this.id = id;
      this.position = position;
      this.name = name;
      this.loaded = loaded;
      this.baseline = baseline;
      this.pendingSave = pendingSave;
    }
  }

  private SetEdit capture(String user, String id, Change change) {
    List<SetSummary> list = summaries(user);
    int position = 0;
    while (position < list.size() && !list.get(position).id.equals(id)) { position++; }
    boolean exists = position < list.size();
    return new SetEdit(change, id, exists ? position : -1, exists ? list.get(position).name : null,
        sets.getOrDefault(user, Map.of()).get(id), baselines.get(key(user, id)), pending.get(key(user, id)));
  }

  private void record(String user, SetEdit edit) {
    histories.computeIfAbsent(user, ignored -> new MementoHistory<>()).record(edit);
  }

  public synchronized boolean canUndo(String user) {
    return histories.containsKey(user) && histories.get(user).canUndo();
  }

  public synchronized boolean canRedo(String user) {
    return histories.containsKey(user) && histories.get(user).canRedo();
  }

  public synchronized void undo(String user) {
    if (!canUndo(user)) { return; }
    MementoHistory<SetEdit> history = histories.get(user);
    SetEdit edit = history.previous();
    restore(user, history.undo(capture(user, edit.id, edit.change)));
  }

  public synchronized void redo(String user) {
    if (!canRedo(user)) { return; }
    MementoHistory<SetEdit> history = histories.get(user);
    SetEdit edit = history.next();
    restore(user, history.redo(capture(user, edit.id, edit.change)));
  }

  /** Combines this user's collection changes with edits in every loaded set. */
  public synchronized List<EditTimeline> homeHistories(String user) {
    List<EditTimeline> timelines = new ArrayList<>();
    MementoHistory<SetEdit> collection = histories.get(user);
    if (collection != null) {
      timelines.add(new EditTimeline() {
        public long undoOrder() { return collection.undoOrder(); }
        public long redoOrder() { return collection.redoOrder(); }
        public long lastEdit() { return collection.lastEdit(); }
        public void undo() { InMemoryStudySetDataAccessObject.this.undo(user); }
        public void redo() { InMemoryStudySetDataAccessObject.this.redo(user); }
      });
    }
    for (StudySet set : sets.getOrDefault(user, Map.of()).values()) {
      timelines.add(set.getCardsList());
    }
    return timelines;
  }

  private void restore(String user, SetEdit edit) {
    if (edit.change == Change.NAME) {
      applyName(user, edit.id, edit.name);
    } else if (edit.change == Change.POSITION) {
      applyPosition(user, edit.id, edit.position);
    } else {
      if (edit.position < 0) {
        removeEntry(user, edit.id);
      } else {
        Set<String> queued = deletions.get(user);
        boolean stillQueued = queued != null && queued.remove(edit.id);
        deletionCreates.remove(key(user, edit.id));
        indexes.computeIfAbsent(user, ignored -> new LinkedHashMap<>())
            .put(edit.id, new SetSummary(edit.id, edit.name));
        orderState(user).baseline.add(edit.id);
        if (edit.loaded != null) { register(user, edit.loaded); }
        if (stillQueued && edit.baseline != null) { baselines.put(key(user, edit.id), edit.baseline); }
        if (stillQueued && edit.pendingSave != null) { pending.put(key(user, edit.id), edit.pendingSave); }
        applyPosition(user, edit.id, edit.position);
      }
    }
  }

  /** Whether any loaded/local sets exist, retained for the login session boundary. */
  public synchronized boolean hasStudySets() {
    return sets.values().stream().anyMatch(owned -> !owned.isEmpty());
  }

  private String key(String user, String id) { return user + "/" + id; }

  @Override public synchronized boolean existsByName(String userId, String name) {
    Map<String, StudySet> local = sets.getOrDefault(userId, Map.of());
    for (StudySet set : local.values()) {
      if (set.getName().equalsIgnoreCase(name)) { return true; }
    }
    for (SetSummary summary : indexes.getOrDefault(userId, Map.of()).values()) {
      if (!local.containsKey(summary.id) && !queuedForDeletion(userId, summary.id)
          && summary.name.equalsIgnoreCase(name)) { return true; }
    }
    return false;
  }
  @Override public synchronized void save(String userId, StudySet set) {
    if (userId == null || userId.isBlank()) { throw new IllegalArgumentException("Login required."); }
    if (queuedForDeletion(userId, set.getId())) {
      throw new IllegalStateException("This study set is queued for deletion.");
    }
    if (!contains(userId, set.getId()) && !indexes.getOrDefault(userId, Map.of()).containsKey(set.getId())) {
      record(userId, new SetEdit(Change.MEMBERSHIP, set.getId(), -1, null, null, null, null));
    }
    register(userId, set);
  }

  private void register(String userId, StudySet set) {
    sets.computeIfAbsent(userId, ignored -> new LinkedHashMap<>()).put(set.getId(), set);
    orderState(userId).baseline.add(set.getId());
  }
  /** Removes local state immediately and defers any remote deletion until Save All. */
  @Override public synchronized void delete(String userId, String studySetId) {
    if (userId == null || userId.isBlank()) { throw new IllegalArgumentException("Login required."); }
    SetEdit before = capture(userId, studySetId, Change.MEMBERSHIP);
    if (before.position < 0) { return; }
    record(userId, before);
    removeEntry(userId, studySetId);
  }

  private void removeEntry(String userId, String studySetId) {
    String key = key(userId, studySetId);
    if (baselines.containsKey(key) || pending.containsKey(key)
        || cloudListedIds.getOrDefault(userId, Set.of()).contains(studySetId)) {
      deletions.computeIfAbsent(userId, ignored -> new LinkedHashSet<>()).add(studySetId);
    }
    SaveRequest request = pending.get(key);
    if (request != null && request.expectedRevision == 0 && !baselines.containsKey(key)) {
      // Its first transaction may still be in flight. Resolve this same receipt
      // before deleting, so a late create cannot resurrect the removed set.
      deletionCreates.put(key, request);
    }
    Map<String, StudySet> owned = sets.get(userId);
    if (owned != null) { owned.remove(studySetId); }
    Map<String, SetSummary> index = indexes.get(userId);
    if (index != null) { index.remove(studySetId); }
    baselines.remove(key); pending.remove(key);
    if (!queuedForDeletion(userId, studySetId)) { orderState(userId).baseline.remove(studySetId); }
  }
  private boolean queuedForDeletion(String userId, String studySetId) {
    return deletions.getOrDefault(userId, Set.of()).contains(studySetId);
  }
  @Override public synchronized List<String> pendingDeletions(String userId) {
    return List.copyOf(deletions.getOrDefault(userId, Set.of()));
  }
  @Override public synchronized SaveRequest pendingCreationForDeletion(String userId, String setId) {
    return deletionCreates.get(key(userId, setId));
  }
  @Override public synchronized void acknowledgeCreationForDeletion(SaveRequest request) {
    String key = key(request.userId, request.snapshot.id);
    if (deletionCreates.get(key) == request) { deletionCreates.remove(key); }
  }
  @Override public synchronized void acknowledgeDeletion(String userId, String setId) {
    Set<String> queued = deletions.get(userId);
    if (queued == null || !queued.remove(setId)) { return; }
    Set<String> listed = cloudListedIds.get(userId);
    if (listed != null) { listed.remove(setId); }
    deletionCreates.remove(key(userId, setId));
    orderState(userId).baseline.remove(setId);
  }
  @Override public synchronized List<StudySet> getStudySets(String userId) {
    List<StudySet> result = new ArrayList<>();
    for (SetSummary summary : summaries(userId)) {
      StudySet loaded = sets.getOrDefault(userId, Map.of()).get(summary.id);
      result.add(loaded == null ? new StudySet(summary.id, summary.name) : loaded);
    }
    return List.copyOf(result);
  }
  @Override public synchronized StudySet getStudySetById(String setId) {
    for (Map<String, StudySet> owned : sets.values()) {
      if (owned.containsKey(setId)) { return owned.get(setId); }
    }
    return null;
  }
  @Override public synchronized boolean contains(String user, String id) {
    return sets.getOrDefault(user, Map.of()).containsKey(id);
  }
  @Override public synchronized SetSnapshot local(String user, String id) {
    StudySet set = sets.getOrDefault(user, Map.of()).get(id);
    if (set == null) { return null; }
    SetSnapshot base = baselines.get(key(user, id));
    return SetSnapshot.capture(set, base == null ? 0 : base.revision);
  }
  @Override public synchronized boolean isDirty(String user, String id) {
    SetSnapshot current = local(user, id);
    return current != null && (!current.sameContents(baselines.get(key(user, id)))
        || pending.containsKey(key(user, id)));
  }
  @Override public synchronized boolean hasUnsaved(String user) {
    if (!pendingDeletions(user).isEmpty() || !dirtySetIds(user).isEmpty()) { return true; }
    OrderState order = orders.get(user);
    return order != null && (order.pending != null || changedOrder(user, order) != null);
  }
  @Override public synchronized List<String> dirtySetIds(String user) {
    List<String> dirty = new ArrayList<>();
    for (String id : sets.getOrDefault(user, Map.of()).keySet()) {
      if (!queuedForDeletion(user, id) && isDirty(user, id)) { dirty.add(id); }
    }
    return List.copyOf(dirty);
  }
  @Override public synchronized SaveRequest pendingOrCapture(String user, String id) throws CloudException {
    if (queuedForDeletion(user, id)) {
      throw new CloudException("This study set is queued for deletion. Click Save All to finish.");
    }
    String key = key(user, id);
    if (pending.containsKey(key)) { return pending.get(key); }
    SetSnapshot snapshot = local(user, id);
    if (snapshot == null) { throw new CloudException("Open a study set before saving."); }
    if (!isDirty(user, id)) { return null; }
    SaveRequest request = new SaveRequest(user, snapshot, baselines.get(key));
    pending.put(key, request);
    return request;
  }
  @Override public synchronized void acknowledge(SaveRequest request, long revision) {
    String key = key(request.userId, request.snapshot.id);
    // Ignore a completion from a cleared/replaced working session.
    if (pending.get(key) != request) { return; }
    baselines.put(key, new SetSnapshot(request.snapshot.id, request.snapshot.name,
        revision, request.snapshot.cards));
    pending.remove(key);
  }

  private OrderState orderState(String user) {
    return orders.computeIfAbsent(user, ignored -> new OrderState());
  }

  private List<String> changedOrder(String user, OrderState order) {
    List<String> visible = new ArrayList<>();
    for (SetSummary summary : summaries(user)) { visible.add(summary.id); }
    return matchesExpectedOrder(order, visible) ? null : visible;
  }

  private boolean matchesExpectedOrder(OrderState order, List<String> ids) {
    List<String> expected = new ArrayList<>(order.baseline);
    expected.retainAll(new LinkedHashSet<>(ids));
    return ids.equals(expected);
  }

  @Override public synchronized StudySetOrderRequest pendingOrCaptureOrder(String user) {
    OrderState order = orders.get(user);
    if (order == null) { return null; }
    if (order.pending != null) { return order.pending; }
    List<String> changed = changedOrder(user, order);
    if (changed == null) { return null; }
    Set<String> listed = cloudListedIds.getOrDefault(user, Set.of());
    // Save existing sets' relative order even when a separate draft's first save failed.
    // The draft's own placement remains dirty until it can be included.
    changed.removeIf(id -> !listed.contains(id) && !baselines.containsKey(key(user, id)));
    if (matchesExpectedOrder(order, changed)) { return null; }
    order.pending = new StudySetOrderRequest(user, order.revision, changed);
    return order.pending;
  }

  @Override public synchronized void acknowledgeOrder(StudySetOrderRequest request, long revision) {
    OrderState order = orders.get(request.userId);
    if (order == null || order.pending != request) { return; }
    if (revision >= order.revision) {
      order.revision = revision;
      order.prioritize(request.setIds);
    }
    order.pending = null;
  }

  @Override public synchronized void install(String user, SetSnapshot snapshot) throws CloudException {
    if (queuedForDeletion(user, snapshot.id)) {
      throw new CloudException("This study set is queued for deletion. Click Save All to finish.");
    }
    if (contains(user, snapshot.id)) { throw new CloudException("A local copy is already open; it was kept."); }
    register(user, snapshot.toEntity());
    baselines.put(key(user, snapshot.id), snapshot);
  }
  @Override public synchronized void mergeSummaries(String user, List<SetSummary> summaries) {
    Map<String, SetSummary> replacement = new LinkedHashMap<>();
    Set<String> listed = new LinkedHashSet<>();
    for (SetSummary summary : summaries) {
      listed.add(summary.id);
      if (!queuedForDeletion(user, summary.id)) { replacement.put(summary.id, summary); }
    }
    cloudListedIds.put(user, listed);
    indexes.put(user, replacement);
    orderState(user).prioritize(new ArrayList<>(listed));
  }
  @Override public synchronized boolean hasWorkspace(String user) {
    return loadedWorkspaces.contains(user);
  }
  @Override public synchronized void installWorkspace(String user, WorkspaceSnapshot workspace,
      boolean discardLocal) {
    // The complete download was validated before this call.
    Map<String, StudySet> replacement = new LinkedHashMap<>();
    Map<String, SetSummary> index = new LinkedHashMap<>();
    Map<String, SetSnapshot> saved = new LinkedHashMap<>();
    Set<String> listed = new LinkedHashSet<>();
    for (SetSnapshot snapshot : workspace.sets) {
      listed.add(snapshot.id);
      if (discardLocal || !queuedForDeletion(user, snapshot.id)) {
        replacement.put(snapshot.id, snapshot.toEntity());
        index.put(snapshot.id, new SetSummary(snapshot.id, snapshot.name, snapshot.cards.size()));
        saved.put(key(user, snapshot.id), snapshot);
      }
    }
    OrderState order = new OrderState();
    order.revision = workspace.orderRevision;
    order.baseline.addAll(listed);
    if (discardLocal) {
      histories.remove(user);
      String prefix = user + "/";
      baselines.keySet().removeIf(key -> key.startsWith(prefix));
      pending.keySet().removeIf(key -> key.startsWith(prefix));
      deletionCreates.keySet().removeIf(key -> key.startsWith(prefix));
      deletions.remove(user);
    } else {
      // A retry after an initial failure may encounter drafts created in the meantime.
      Map<String, StudySet> current = sets.getOrDefault(user, Map.of());
      for (SetSummary summary : summaries(user)) {
        StudySet working = current.get(summary.id);
        if (working != null) {
          replacement.put(summary.id, working);
          index.putIfAbsent(summary.id, summary);
          saved.remove(key(user, summary.id));
        }
      }
      OrderState previous = orders.get(user);
      if (previous != null) {
        order.baseline.addAll(previous.baseline);
        order.pending = previous.pending;
      }
    }
    sets.put(user, replacement); indexes.put(user, index);
    orders.put(user, order);
    baselines.putAll(saved); cloudListedIds.put(user, listed);
    loadedWorkspaces.add(user);
  }
  @Override public synchronized List<SetSummary> summaries(String user) {
    Map<String, SetSummary> result = new LinkedHashMap<>(indexes.getOrDefault(user, Map.of()));
    for (StudySet set : sets.getOrDefault(user, Map.of()).values()) {
      result.put(set.getId(), new SetSummary(set.getId(), set.getName(), set.getCardsList().size()));
    }
    result.keySet().removeIf(id -> queuedForDeletion(user, id));
    return List.copyOf(result.values());
  }
  @Override public synchronized void clear() {
    histories.clear(); orders.clear();
    sets.clear(); indexes.clear(); baselines.clear(); pending.clear();
    cloudListedIds.clear(); deletions.clear(); deletionCreates.clear(); loadedWorkspaces.clear();
  }
  @Override public synchronized void rename(String userId, String studySetId, String newName) {
    SetEdit before = capture(userId, studySetId, Change.NAME);
    if (before.position < 0 || newName.equals(before.name)) { return; }
    record(userId, before);
    applyName(userId, studySetId, newName);
  }

  private void applyName(String userId, String studySetId, String newName) {
    Map<String, StudySet> owned = sets.get(userId);
    StudySet loaded = owned == null ? null : owned.get(studySetId);
    if (loaded != null) {
      // Same key, so the set keeps its position in the map.
      owned.put(studySetId, new StudySet(loaded.getId(), newName, loaded.getCardsList()));
    }
    Map<String, SetSummary> index = indexes.get(userId);
    if (index != null && index.containsKey(studySetId)) {
      index.put(studySetId, new SetSummary(studySetId, newName));
    }
  }
  @Override public synchronized void move(String userId, String studySetId, int newIndex) {
    SetEdit before = capture(userId, studySetId, Change.POSITION);
    if (before.position < 0 || before.position == newIndex) { return; }
    record(userId, before);
    applyPosition(userId, studySetId, newIndex);
  }

  private void applyPosition(String userId, String studySetId, int newIndex) {
    List<SetSummary> order = new ArrayList<>(summaries(userId));
    int from = -1;
    for (int i = 0; i < order.size(); i++) {
      if (order.get(i).id.equals(studySetId)) { from = i; break; }
    }
    if (from < 0) { return; }
    SetSummary moved = order.remove(from);
    order.add(Math.max(0, Math.min(newIndex, order.size())), moved);
    // summaries() lists the index first, so writing the new order there fixes the order
    // for every set, loaded or not.
    Map<String, SetSummary> replacement = new LinkedHashMap<>();
    for (SetSummary summary : order) { replacement.put(summary.id, summary); }
    indexes.put(userId, replacement);
  }
}

