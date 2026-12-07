package use_case.load_study_sets;

import data_access.InMemoryPracticeSessionDataAccessObject;
import data_access.InMemoryStudySetDataAccessObject;
import entity.Flashcard;
import entity.StudySet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.Test;
import use_case.cloud.*;
import use_case.edit_study_set.*;
import use_case.practice_study_set.PracticeStudySetInputData;
import use_case.practice_study_set.PracticeStudySetInteractor;
import use_case.practice_study_set.PracticeStudySetOutputBoundary;
import use_case.practice_study_set.PracticeStudySetOutputData;
import use_case.practice_study_set.PracticeSummaryOutputData;
import use_case.save_study_set.*;
import static org.junit.Assert.*;

/** Full workspace loads, teammate rename integration, and atomic failure boundaries. */
public class LoadStudySetsTest {
  private final String user = "student";
  private final InMemoryStudySetDataAccessObject local = new InMemoryStudySetDataAccessObject();
  private final Output output = new Output();
  private final SetSnapshot saved = new SetSnapshot("set", "Original", 4, List.of(
      new SetSnapshot.Card("first", "Q1", "A1", 0), new SetSnapshot.Card("second", "Q2", "A2", 1)));

  @Test public void renameBeforeFirstOpenChangesSharedCopyAndSaveAllPersistsNameWithoutDroppingCards() {
    final int[] loads = {0};
    LoadStudySetsInteractor load = new LoadStudySetsInteractor(local, owner -> {
      assertEquals(user, owner); loads[0]++; return new WorkspaceSnapshot(0, List.of(saved));
    }, output);
    load.list(user);
    assertEquals(1, loads[0]); assertEquals(2, output.listed.get(0).cardCount);
    assertNotNull(local.getStudySetById(saved.id)); assertFalse(local.hasUnsaved(user));
    assertNull(output.opened);
    new EditStudySetInteractor(local, new EditStudySetOutputBoundary() {
      public void prepareSuccessView(EditStudySetOutputData data) {
        assertEquals("Renamed", data.getName());
        assertEquals(2, data.getStudySets().get(0).getCardCount());
      }
      public void prepareFailView(String message) { fail(message); }
    }).execute(new EditStudySetInputData(user, saved.id, EditStudySetAction.RENAME, "Renamed"));
    assertTrue(local.isDirty(user, saved.id)); assertEquals("Original", saved.name);
    assertEquals("Renamed", local.getStudySets(user).get(0).getName());
    assertNull(output.opened); // Save All must also work before the first Open.
    List<SaveRequest> requests = new ArrayList<>();
    new SaveAllStudySetsInteractor(local, new SaveAllStudySetsDataAccessInterface() {
      public long save(SaveRequest request) {
        requests.add(request);
        assertEquals(4, request.expectedRevision); assertEquals("Renamed", request.snapshot.name);
        assertEquals(saved.cards, request.snapshot.cards);
        assertTrue(request.upserts.isEmpty()); assertTrue(request.deletedIds.isEmpty());
        return 5;
      }
      public void delete(String owner, String id) { fail("No deletion expected"); }
      public long saveOrder(StudySetOrderRequest request) { throw new AssertionError("No order change expected"); }
    }, new SaveAllStudySetsOutputBoundary() {
      public void savedAll(SaveAllStudySetsOutputData data) {
        assertEquals(1, data.savedCount); assertEquals(0, data.deletedCount);
        assertTrue(data.failures.isEmpty()); assertFalse(data.stillDirty);
      }
      public void failed(String message) { fail(message); }
    }).execute(user);
    assertEquals(1, requests.size()); assertFalse(local.hasUnsaved(user));
    assertEquals(5, local.local(user, saved.id).revision);
    assertEquals(saved.cards, local.local(user, saved.id).cards);
    assertEquals("Renamed", local.summaries(user).get(0).name);
    load.open(user, saved.id);
    assertEquals("Renamed", output.opened.name); assertEquals(saved.cards, output.opened.cards);
    assertEquals(1, loads[0]);
  }

  @Test public void reviewStartsFromTheLoadedWorkingCopyBeforeTheFirstOpen() {
    LoadStudySetsInteractor load = new LoadStudySetsInteractor(local,
        owner -> new WorkspaceSnapshot(0, List.of(saved)), output);
    load.list(user);
    assertNull(output.opened);
    local.rename(user, saved.id, "Local name");

    List<PracticeStudySetOutputData> cards = new ArrayList<>();
    PracticeStudySetInteractor review = new PracticeStudySetInteractor(
        local, new InMemoryPracticeSessionDataAccessObject(), new PracticeStudySetOutputBoundary() {
          public void prepareCardView(PracticeStudySetOutputData card) { cards.add(card); }
          public void prepareSummaryView(PracticeSummaryOutputData summary) { fail("Review has just started"); }
          public void prepareFailView(String message) { fail(message); }
        });
    review.start(new PracticeStudySetInputData(user, saved.id, false));

    assertEquals(1, cards.size());
    PracticeStudySetOutputData first = cards.get(0);
    assertEquals("Local name", first.getStudySetName());
    assertEquals("Q1", first.getQuestion());
    assertEquals("A1", first.getAnswer());
    assertEquals(2, first.getCardCount());
    assertNull(output.opened);
  }

  @Test public void openAlwaysReadsMemoryAndMissingOrDeletedSetHasFriendlyFailure() throws Exception {
    local.install(user, saved);
    LoadStudySetsInteractor load = new LoadStudySetsInteractor(local, owner -> {
      throw new AssertionError("Open must never invoke the cloud, even for a missing set");
    }, output);
    local.rename(user, saved.id, "Local name");
    local.getStudySetById(saved.id).getCardsList().addCard(new Flashcard("added", "Q3", "A3"));
    load.open(user, saved.id); load.open(user, saved.id);
    assertEquals("Local name", output.opened.name); assertEquals(3, output.opened.cards.size());
    output.opened = null; load.open(user, "missing");
    assertNull(output.opened); assertTrue(output.error.contains("unavailable locally"));
    local.delete(user, saved.id); load.open(user, saved.id);
    assertNull(output.opened); assertEquals(List.of(saved.id), local.pendingDeletions(user));
    load.open("other-account", saved.id); assertNull(output.opened);
    load.open(null, saved.id); assertTrue(output.error.contains("Log in"));
  }

  @Test public void repeatedListAfterSameAccountLoginPreservesWorkingCopiesPendingSavesAndDeletions() throws Exception {
    final int[] downloads = {0};
    LoadStudySetsInteractor load = new LoadStudySetsInteractor(local, owner -> {
      downloads[0]++;
      return new WorkspaceSnapshot(0, List.of(saved, new SetSnapshot("deleted", "Delete me", 2, List.of())));
    }, output);
    load.list(user);
    StudySet working = local.getStudySetById(saved.id);
    working.getCardsList().addCard(new Flashcard("unsaved", "answer"));
    SaveRequest pending = local.pendingOrCapture(user, saved.id);
    local.delete(user, "deleted");
    local.save(user, new StudySet("draft", "Keep draft"));
    load.list(user);
    assertEquals(1, downloads[0]); assertSame(working, local.getStudySetById(saved.id));
    assertSame(pending, local.pendingOrCapture(user, saved.id));
    assertEquals(List.of("deleted"), local.pendingDeletions(user));
    assertEquals(2, output.listed.size()); assertTrue(local.hasUnsaved(user));
  }

  @Test public void failedInitialDownloadCanRetryWithoutLosingDraftsAndPublishesOnlyCompleteList() {
    final int[] attempts = {0};
    LoadStudySetsInteractor load = new LoadStudySetsInteractor(local, owner -> {
      assertNull(output.listed); assertNull(local.local(user, saved.id));
      if (++attempts[0] == 1) { throw new CloudException("late page failed"); }
      return new WorkspaceSnapshot(0, List.of(saved, new SetSnapshot("empty", "Empty", 1, List.of())));
    }, output);
    load.list(user);
    assertFalse(local.hasWorkspace(user)); assertNull(output.listed);
    assertEquals("late page failed", output.error); assertFalse(local.contains(user, saved.id));
    StudySet draft = new StudySet("draft", "Keep draft"); local.save(user, draft);
    load.list(user);
    assertEquals(2, attempts[0]); assertTrue(local.hasWorkspace(user));
    assertEquals(3, output.listed.size()); assertSame(draft, local.getStudySetById("draft"));
    assertEquals(saved.cards, local.local(user, saved.id).cards);
    assertFalse(local.isDirty(user, saved.id)); assertTrue(local.isDirty(user, "draft"));
  }

  @Test public void invalidWorkspaceCannotPartlyInstallOrDiscardEditsReceiptsOrQueuedDeletes() throws Exception {
    local.install(user, saved);
    local.rename(user, saved.id, "Keep edit");
    SaveRequest pending = local.pendingOrCapture(user, saved.id);
    local.save(user, new StudySet("first-save", "Unresolved create"));
    SaveRequest creation = local.pendingOrCapture(user, "first-save"); local.delete(user, "first-save");
    local.install(user, new SetSnapshot("deleted", "Deleted", 1, List.of())); local.delete(user, "deleted");
    StudySet draft = new StudySet("draft", "Draft"); local.save(user, draft);
    StudySet working = local.getStudySetById(saved.id);
    SetSnapshot valid = new SetSnapshot("fresh", "Fresh", 1, List.of());
    for (List<SetSnapshot> invalid : List.of(
        Arrays.asList(valid, null),
        List.of(valid, valid),
        List.of(valid, new SetSnapshot("bad", "Bad revision", 0, List.of())),
        List.of(valid, new SetSnapshot("bad", "Bad order", 1,
            List.of(new SetSnapshot.Card("card", "Q", "A", 1)))),
        List.of(valid, new SetSnapshot("bad", "Bad text", 1,
            List.of(new SetSnapshot.Card("card", " ", "A", 0)))))) {
      LoadStudySetsInteractor load = new LoadStudySetsInteractor(local, owner -> new WorkspaceSnapshot(0, invalid), output);
      load.refresh(user);
      assertNotNull(output.error); assertNull(output.refreshed); assertNull(local.local(user, "fresh"));
      assertSame(working, local.getStudySetById(saved.id)); assertSame(draft, local.getStudySetById("draft"));
      assertSame(pending, local.pendingOrCapture(user, saved.id));
      assertSame(creation, local.pendingCreationForDeletion(user, "first-save"));
      assertEquals(List.of("first-save", "deleted"), local.pendingDeletions(user));
      assertEquals("Keep edit", local.local(user, saved.id).name);
    }
    assertFalse(local.hasWorkspace(user));
  }

  @Test public void emptyWorkspaceSuccessIsRememberedAndRefreshRemovesAllLocalWork() {
    final int[] loads = {0};
    LoadStudySetsInteractor load = new LoadStudySetsInteractor(local, owner -> {
      loads[0]++; return new WorkspaceSnapshot(0, List.of());
    }, output);
    load.list(user); assertTrue(local.hasWorkspace(user)); assertTrue(output.listed.isEmpty());
    local.save(user, new StudySet("draft", "Draft")); load.list(user);
    assertEquals(1, loads[0]); assertTrue(local.hasUnsaved(user));
    load.refresh(user);
    assertEquals(2, loads[0]); assertTrue(output.refreshed.isEmpty()); assertFalse(local.hasUnsaved(user));
    assertTrue(local.hasWorkspace(user)); local.clear(); assertFalse(local.hasWorkspace(user));
  }

  private static final class Output implements LoadStudySetsOutputBoundary {
    List<SetSummary> listed, refreshed; SetSnapshot opened; String error;
    public void listed(List<SetSummary> sets) { listed = sets; }
    public void refreshed(List<SetSummary> sets) { refreshed = sets; }
    public void opened(SetSnapshot snapshot) { opened = snapshot; }
    public void failed(String message) { error = message; }
  }
}
