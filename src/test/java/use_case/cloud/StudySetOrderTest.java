package use_case.cloud;

import data_access.InMemoryStudySetDataAccessObject;
import entity.StudySet;
import interface_adapter.edit_study_set.EditStudySetController;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.Test;
import use_case.edit_study_set.EditStudySetInteractor;
import use_case.edit_study_set.EditStudySetOutputBoundary;
import use_case.edit_study_set.EditStudySetOutputData;
import use_case.load_study_sets.LoadStudySetsDataAccessInterface;
import use_case.load_study_sets.LoadStudySetsInteractor;
import use_case.load_study_sets.LoadStudySetsOutputBoundary;
import use_case.save_study_set.SaveAllStudySetsDataAccessInterface;
import use_case.save_study_set.SaveAllStudySetsInteractor;
import use_case.save_study_set.SaveAllStudySetsOutputBoundary;
import use_case.save_study_set.SaveAllStudySetsOutputData;
import use_case.save_study_set.SaveStudySetInputData;
import use_case.save_study_set.SaveStudySetInteractor;
import use_case.save_study_set.SaveStudySetOutputBoundary;
import use_case.save_study_set.SaveStudySetOutputData;

import static org.junit.Assert.*;

public class StudySetOrderTest {
  private static final String USER = "student";
  private static final List<SetSnapshot.Card> CARDS = List.of(
      new SetSnapshot.Card("first", "Q1", "A1", 0), new SetSnapshot.Card("second", "Q2", "A2", 1));
  private final InMemoryStudySetDataAccessObject local = new InMemoryStudySetDataAccessObject();
  private final Cloud cloud = new Cloud();
  private final Output output = new Output();
  private final SaveAllStudySetsInteractor save = new SaveAllStudySetsInteractor(local, cloud, output);
  private final LoadStudySetsInteractor load = new LoadStudySetsInteractor(local, cloud, output);

  @Test public void moveUndoRedoSaveAllAndLoadPreserveOrderAndCards() {
    load.list(USER);
    move("c", -2);
    assertEquals(List.of("c", "a", "b"), localOrder(local));
    assertTrue(local.hasUnsaved(USER));
    assertTrue(local.dirtySetIds(USER).isEmpty());
    assertFalse(local.hasUnsaved("other"));
    local.undo(USER);
    assertFalse(local.hasUnsaved(USER));
    local.redo(USER);
    assertTrue(local.hasUnsaved(USER));

    new SaveStudySetInteractor(local, cloud, new SaveStudySetOutputBoundary() {
      public void saved(SaveStudySetOutputData data) { assertFalse(data.stillDirty); }
      public void failed(String message) { fail(message); }
    }).execute(new SaveStudySetInputData(USER, "c"));
    assertTrue(cloud.orderWrites.isEmpty());
    assertTrue(local.hasUnsaved(USER));
    save.execute(USER);
    assertEquals(0, output.batch.savedCount);
    assertTrue(output.batch.orderSaved);
    assertFalse(output.batch.stillDirty);
    assertTrue(cloud.setWrites.isEmpty());
    save.execute(USER);
    assertEquals(1, cloud.orderWrites.size());

    InMemoryStudySetDataAccessObject fresh = new InMemoryStudySetDataAccessObject();
    LoadStudySetsInteractor reopen = new LoadStudySetsInteractor(fresh, cloud, output);
    reopen.list(USER);
    assertEquals(List.of("c", "a", "b"), localOrder(fresh));
    assertFalse(fresh.hasUnsaved(USER));
    reopen.open(USER, "b");
    assertEquals(CARDS, output.opened.cards);
    assertEquals(2, output.opened.revision);
  }

  @Test public void lostResponseRetriesOriginalOrderAndKeepsNewerMovesDirty() {
    load.list(USER);
    move("c", -2);
    cloud.loseOrderResponse = true;
    save.execute(USER);
    assertEquals(1, output.batch.failures.size());
    assertTrue(output.batch.stillDirty);
    StudySetOrderRequest first = cloud.orderWrites.get(0);

    move("b", -1);
    save.execute(USER);
    assertSame(first, cloud.orderWrites.get(1));
    assertTrue(output.batch.orderSaved);
    assertTrue(output.batch.stillDirty);
    assertEquals(List.of("c", "a", "b"), cloud.order);
    save.execute(USER);
    StudySetOrderRequest second = cloud.orderWrites.get(2);
    assertNotEquals(first.operationId, second.operationId);
    assertEquals(1, second.expectedRevision);
    assertEquals(List.of("c", "b", "a"), cloud.order);
    assertFalse(output.batch.stillDirty);
  }

  @Test public void movedDraftPlacementWaitsForFirstSaveAndIsIncludedOnRetry() {
    load.list(USER);
    local.save(USER, new StudySet("draft", "Draft"));
    move("draft", -3);
    cloud.failSetWrite = true;
    save.execute(USER);
    assertTrue(output.batch.stillDirty);
    assertTrue(cloud.orderWrites.isEmpty());
    assertEquals(List.of("draft", "a", "b", "c"), localOrder(local));

    move("c", -2);
    save.execute(USER);
    assertTrue(output.batch.orderSaved);
    assertTrue(output.batch.stillDirty);
    assertEquals(List.of("c", "a", "b"), cloud.order);
    assertEquals(List.of("draft", "c", "a", "b"), localOrder(local));

    cloud.failSetWrite = false;
    save.execute(USER);
    assertEquals(1, output.batch.savedCount);
    assertTrue(output.batch.orderSaved);
    assertFalse(output.batch.stillDirty);
    assertEquals(List.of("draft", "c", "a", "b"), cloud.order);
  }

  @Test public void failedOrderCanBeRetriedAfterDeletingOneOfItsSets() {
    load.list(USER);
    move("c", -2);
    cloud.failOrderBeforeCommit = true;
    save.execute(USER);
    StudySetOrderRequest original = cloud.orderWrites.get(0);
    assertTrue(output.batch.stillDirty);
    local.delete(USER, "c");
    save.execute(USER);
    assertEquals(1, output.batch.deletedCount);
    assertTrue(output.batch.orderSaved);
    assertFalse(output.batch.stillDirty);
    assertSame(original, cloud.orderWrites.get(1));
    assertEquals(List.of("a", "b"), cloud.order);
  }

  private void move(String id, int delta) {
    EditStudySetController edit = new EditStudySetController(new EditStudySetInteractor(local,
        new EditStudySetOutputBoundary() {
          public void prepareSuccessView(EditStudySetOutputData data) { }
          public void prepareFailView(String message) { fail(message); }
        }));
    edit.moveBy(USER, id, delta);
  }

  private static List<String> localOrder(InMemoryStudySetDataAccessObject dao) {
    return dao.summaries(USER).stream().map(summary -> summary.id).collect(Collectors.toList());
  }

  private static final class Output implements SaveAllStudySetsOutputBoundary, LoadStudySetsOutputBoundary {
    SaveAllStudySetsOutputData batch;
    SetSnapshot opened;

    public void savedAll(SaveAllStudySetsOutputData data) { batch = data; }
    public void listed(List<SetSummary> sets) { }
    public void refreshed(List<SetSummary> sets) { }
    public void opened(SetSnapshot set) { opened = set; }
    public void failed(String message) { fail(message); }
  }

  private static final class Cloud implements LoadStudySetsDataAccessInterface, SaveAllStudySetsDataAccessInterface {
    final List<StudySetOrderRequest> orderWrites = new ArrayList<>();
    final List<SaveRequest> setWrites = new ArrayList<>();
    final Map<String, SetSnapshot> sets = new LinkedHashMap<>();
    final Map<String, Long> receipts = new LinkedHashMap<>();
    List<String> order = List.of();
    long revision;
    boolean loseOrderResponse, failSetWrite, failOrderBeforeCommit;

    Cloud() {
      sets.put("a", new SetSnapshot("a", "A", 1, List.of()));
      sets.put("b", new SetSnapshot("b", "B", 2, CARDS));
      sets.put("c", new SetSnapshot("c", "C", 1, List.of()));
    }

    public WorkspaceSnapshot loadWorkspace(String userId) throws CloudException {
      Map<String, SetSnapshot> remaining = new LinkedHashMap<>(sets);
      List<SetSnapshot> ordered = new ArrayList<>();
      for (String id : order) {
        SetSnapshot set = remaining.remove(id);
        if (set != null) { ordered.add(set); }
      }
      ordered.addAll(remaining.values());
      return new WorkspaceSnapshot(revision, ordered);
    }

    public long save(SaveRequest request) throws CloudException {
      setWrites.add(request);
      if (failSetWrite) { throw new CloudException("offline"); }
      long next = request.expectedRevision + 1;
      SetSnapshot snapshot = request.snapshot;
      sets.put(snapshot.id, new SetSnapshot(snapshot.id, snapshot.name, next, snapshot.cards));
      return next;
    }

    public void delete(String userId, String id) { sets.remove(id); }

    public long saveOrder(StudySetOrderRequest request) throws CloudException {
      orderWrites.add(request);
      Long receipt = receipts.get(request.operationId);
      if (receipt != null) { return receipt; }
      if (failOrderBeforeCommit) {
        failOrderBeforeCommit = false;
        throw new CloudException("offline");
      }
      assertEquals(revision, request.expectedRevision);
      order = request.setIds.stream().filter(sets::containsKey).collect(Collectors.toList());
      receipts.put(request.operationId, ++revision);
      if (loseOrderResponse) {
        loseOrderResponse = false;
        throw new CloudException("response lost");
      }
      return revision;
    }
  }
}
