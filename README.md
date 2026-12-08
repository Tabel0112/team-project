# Snipqet

## Team Information

### Team Members
- Wes
- Ryan
- Elia
- Olivia
- Abel
  
---
## Project Description

### Domain

Snipqet turns course materials into practice quizzes and flashcards to help students study. Students may upload notes and chooses what to practice, and the application creates flashcards based off the notes. The user can move and copy existing flashcards into another, new or already existing group of flashcards. Users' tests can be saved on an account which saves the previously created study materials to a cloud Users can also create multiple sets of study materials on each account.

---
## User Stories

### User Story 1: As a student, I want to be able to create flashcards, so that I can build a set of study material tailored to my courses.

### User Story 2: As a student, I want to upload lecture notes and have flashcards made for me, to make studying more efficient.

### User Story 3: As a student, I want to be able to edit my existing practice flashcards, so that I can keep them up to date and accurate.

### User Story 4: As a student, I want to be able to create multiple sets of study materials, so that I can study different subjects at the same time.

### User Story 5: As a student, I want to be able to log in to an account, so that I can access my own personal study sets.

### User Story 6: As a student, I want to save and reopen my study sets, so that I can return to them in later sessions.

### User Story 7: As a student, I want to be able to go through and practice with my study set, so that I can review my course material.

### User Story 8: As a student, I want to be able to edit my preexisting study sets, so that I can keep my materials organized. 

### User Story 9: As a student, I want to undo and redo changes I make to my study materials, so that I can return to an earlier version of my work or restore a change I undid.

### User Story 10: As a student, I want to make the text in the app larger or smaller, so that I can read my study materials comfortably.

---
## Use Cases

### Use Case 1: Add Flashcard to Study Set

**Name:** Add Flashcard to Study Set

**Primary actor:** Student (User)

**Preconditions:**
- The user has at least one existing study set.

**Trigger:** The user selects "Add Flashcard" within a study set.

**Main success scenario:**
1. The user opens an existing study set.
2. The user selects "Add Flashcard".
3. The system displays a form with a question field and an answer field.
4. The user enters a question and an answer, and confirms.
5. The system validates that neither field is empty.
6. The system creates the flashcard and adds it to the study set's cards list.
7. The system displays the updated study set, including the new flashcard.

**Extensions:**
- 5a. The question or answer field is empty: the system shows an error message and asks the user to fill in the missing field (return to step 4).
- 4a. The user cancels: no flashcard is created and the study set is unchanged.
- 7a. The user wants to add more flashcards: the user selects "Add Flashcard" again (return to step 2).

**Success outcome:** The new flashcard is part of the chosen study set, and the study set's other flashcards are unchanged.

---

### Use Case 2: Generate Flashcards from Lecture Notes

**Name:** Generate Flashcards from Lecture Notes

**Primary actor:** Student (User)

**Preconditions:**
- The user has a text-based copy of their lecture notes to upload.
- The AI API (OpenAI/Gemini) is reachable.

**Trigger:** The user selects "Upload Notes" and chooses a file.

**Main success scenario:**
1. The user selects "Upload Notes" and chooses a file containing lecture notes.
2. The system reads the text from the file.
3. The system sends the text to the AI API and requests question and answer pairs.
4. The AI API returns the generated question and answer pairs.
5. The system creates a flashcard for each pair and displays them to the user for review.
6. The user accepts the generated flashcards into a study set.

**Extensions:**
- 2a. The file is empty, unreadable, or in an unsupported format: the system shows an error message and asks the user to upload a different file.
- 4a. The AI API fails or times out: the system shows an error message and lets the user retry or create flashcards manually.
- 5a. The generated flashcards are inaccurate: the user can edit or delete them before accepting (see Use Case 3).

**Success outcome:** Flashcards based on the uploaded notes are created and added to the user's chosen study set.

---

### Use Case 3: Edit Flashcard

**Name:** Edit Flashcard

**Primary actor:** Student (User)

**Preconditions:**
- The user has a study set containing at least one flashcard.

**Trigger:** The user selects the "Edit" option on an existing flashcard.

**Main success scenario:**
1. The user opens a study set, selects "View Flashcards", chooses a flashcard, and selects "Edit".
2. The system displays the flashcard's current question and answer in editable fields.
3. The user changes the question, the answer, or both.
4. The user confirms the changes.
5. The system validates that neither field is empty.
6. The system updates the flashcard and returns to the study set with a confirmation message. The updated flashcard appears in "View Flashcards".

**Extensions:**
- 5a. A field is empty: the system shows an error message and asks the user to fix it (return to step 3).
- 4a. The user cancels: the system discards the changes and the flashcard stays as it was.
- 3a. The user chooses to delete the flashcard instead ("Delete" on the edit form): the system asks for confirmation, then removes it from the study set and returns to the study set with a confirmation message. If the user does not confirm, the flashcard is kept and the edit form stays open.
- 3b. The user chooses to change the order of the flashcards instead (in "View Flashcards"): the user drags a question by its drag handle (☰). The flashcard lifts off the list and follows the mouse, an empty slot shows where it will land, and the other flashcards slide out of its way. When the user lets go, the flashcard settles into the slot, and the system saves the new order with the moved flashcard still selected. The new order is used when the user reviews the study set. Releasing the flashcard at its original position leaves the order unchanged. If the study set can no longer be found, the system shows an error message and the list returns to its previous order. "Undo" puts the flashcard back in its previous position (see Use Case 9).

**Success outcome:** The flashcard in the study set reflects the user's edits, including any change to its position in the study set.

---

### Use Case 4: Create Study Set

**Name:** Create Study Set

**Primary actor:** Student (User)

**Preconditions:**
- The user is logged in to their account.

**Trigger:** The user selects "New Study Set".

**Main success scenario:**
1. The user selects "New Study Set".
2. The system prompts the user for a name for the study set (for example, a course or subject).
3. The user enters a name and confirms.
4. The system validates that the name is not empty and not already used by another of the user's study sets.
5. The system creates an empty study set and adds it to the user's list of study sets.
6. The system opens the new study set so the user can start adding flashcards.

**Extensions:**
- 4a. The name is empty: the system shows an error message and asks for a name (return to step 3).
- 4b. The user already has a study set with that name: the system asks the user to choose a different name (return to step 3).
- 3a. The user cancels: no study set is created.
- 6a. The user wants another study set for a different subject: the user returns to their list and selects "New Study Set" again (return to step 1). Each study set is kept separate from the others.

**Success outcome:** A new, empty study set opens as a local draft, ready for the user to add flashcards.

---

### Use Case 5: Login

**Name:** Login

**Primary actor:** Student (User)

**Preconditions:**
- The user has an account with a confirmed email address.

**Trigger:** The user selects "Log in".

**Main success scenario:**
1. The user enters their email and password and selects "Log in".
2. The system validates the email and password input.
3. The system verifies the credentials and signs the user in.
4. The system confirms the login and enables the account's study set features.

**Extensions:**
- 1a. The user needs an account: the user selects "Sign up", confirms their email, and returns to step 1.
- 2a. A field is missing or the email is invalid: the system asks the user to correct the input (return to step 1).
- 3a. The credentials are incorrect or the email is unconfirmed: the system shows an error and lets the user try again (return to step 1).
- 4a. If the session expires and automatic renewal fails, the user logs out and logs in again. The system asks before discarding unsaved local changes on logout.

**Success outcome:** The user is signed in and can access their account's study features.

---

### Use Case 6: Save and Load Study Sets

**Name:** Save and Load Study Sets

**Primary actor:** Student (User)

**Preconditions:**
- The user is logged in (see Use Case 5).
- The user has local study changes to save or wants to open a saved set.

**Trigger:** The user logs in, selects "Save All", opens a study set, or selects "Refresh".

**Main success scenario:**
1. The user selects "Save All". Changes stay local until this step.
2. The system submits queued study-set deletions first, then saves every new or changed set's name, flashcards, and card order to the user's account. Each set saves atomically and keeps its identity.
3. If the order of study sets changed, the system saves that order. It reports the order save and how many sets were saved and deleted.
4. In a later session, the user logs in. The system loads all saved study sets and their flashcards in the background, then shows the complete list in the saved order with card counts.
5. The user selects the saved study set.
6. The system opens the shared local working copy with its name, questions, answers, and card order, without another cloud request.

**Extensions:**
- 1a. The user only wants to open a previously saved set: the user selects it from the list (continue at step 6).
- 2a. An operation fails: the system continues with independent changes, reports partial results, and keeps failed changes or deletions for retry through "Save All" (return to step 1). A reordered draft keeps its place locally until its first save is confirmed, while changes to the order of already saved sets can succeed.
- 2b. A saved study set is deleted locally: it disappears and stays queued until "Save All" confirms deletion. A draft never submitted for saving is removed locally.
- 4a. The user selects "Refresh": the system asks "Discard all unsaved changes and reload from your account?" Cancel keeps the current work and screen without making a request. On confirmation, a successful reload discards all local edits, new drafts, pending saves, and queued deletions, then returns to the saved-set list. All sets and cards are downloaded and checked before local work is replaced together. A failed download or invalid response keeps local work, pending operations, and the current screen intact.
- 6a. A local working copy already exists: the system opens that copy with any unsaved changes intact.
- 4b. The initial load fails: the system keeps any local work and offers a retry through "Refresh". The list is populated only after the entire workspace is loaded and checked.
- 5a. The user renames a saved set from the list before opening it: Open uses the renamed local copy. "Save All" saves the changed name and keeps all its cards.
- 6b. The selected set is unavailable locally: the system explains that the user can return to the list or use "Refresh" to reload their saved sets.

**Success outcome:** The user can reopen their study sets in the saved list order with their flashcards intact.

---

### Use Case 7: Practice Study Set

**Name:** Practice Study Set

**Primary actor:** Student (User)

**Preconditions:**
- The user has a study set containing at least one flashcard.

**Trigger:** The user selects "Study" on a study set.

**Main success scenario:**
1. The user opens a study set and selects "Study".
2. The system displays the first flashcard with only the question visible.
3. The user tries to recall the answer and selects "Flip".
4. The system reveals the answer.
5. The user marks the flashcard as "Got it" or "Still learning".
6. The system records the result and displays the next flashcard.
7. The user repeats steps 3 to 6 until every flashcard has been reviewed.
8. The system displays a summary showing how many flashcards were marked "Got it" and how many "Still learning".

**Extensions:**
- 2a. The study set has no flashcards: the system shows a message and offers to add flashcards (see Use Case 1).
- 2b. The user chooses to shuffle: the system randomizes the order of the flashcards before starting.
- 6a. The user selects "Previous": the system displays the previous flashcard.
- 7a. The user ends the session early: the system displays a summary of the flashcards reviewed so far.
- 8a. The user selects "Practice missed cards": the system starts a new session with only the "Still learning" flashcards (return to step 2).

**Success outcome:** The user has gone through the flashcards in the study set and can see which ones they know and which they still need to review.

---
### Use Case 8: Edit Study Set

**Name:** Edit Study Set

**Primary actor:** Student (User)

**Preconditions:**
- The user has at least one study set.

**Trigger:** The user selects "Edit" on a study set.

**Main success scenario:**
1. The user views their list of study sets.
2. The user can choose to drag a study set up or down to change its position in the list.
3. Alternatively, the user selects a study set and presses "Edit".
4. The Edit menu displays the available editing options: delete the study set or edit its name.
5. The user selects an editing option.
6. The system performs the selected action.
7. The system displays the updated list of study sets.

**Extensions:**
- 4a. The user chooses to delete the study set: the system asks the user to confirm the deletion.
- 4b. The user chooses to edit the name: the system will reject the new name if the name is invalid.
- 7a. The user selects "Save All" to keep the new order in later sessions. "Undo" and "Redo" change the local order before or after saving.
  
**Success outcome:** The study set is deleted, renamed or moved, and the updated list is shown.

---
### Use Case 9: Undo and Redo Local Text Edits and Flashcard Changes

**Name:** Undo and Redo Local Text Edits and Flashcard Changes

**Primary actor:** Student (User)

**Preconditions:**
- The user is working on an open study set. The system uses the Memento design pattern to keep local snapshots of text edits and flashcard changes.

**Trigger:** The user chooses to undo a change or redo a previously undone change.

**Main success scenario:**
1. The user edits text or adds, edits, deletes, or reorders a flashcard.
2. The user selects "Undo".
3. The system keeps the current snapshot for redo and restores the state before the change. For example, undoing a deletion returns the flashcard to its original position with its question and answer intact.
4. The user selects "Redo".
5. The system restores the state immediately before the undo and displays the change again.

**Extensions:**
- 2a. If there are no local changes to undo, "Undo" is disabled.
- 4a. If the user makes a new edit after undoing a change, the system clears the redo history.
- 4b. If there are no undone changes to restore, "Redo" is disabled.

On the study-set home page, one Undo/Redo pair follows the order of name-field typing, study-set changes (create, rename, delete, or drag), and flashcard changes across loaded sets. The buttons and shortcuts use the same history, including when the name field has focus. Restoring a deleted local set restores its cards and list position. Typing a name is grouped by word. Collection history belongs to the signed-in user and is cleared at logout.

**Success outcome:** The user can continue working from the restored version of their text or flashcards.

---
### Use Case 10: Zoom Text

**Name:** Zoom Text

**Primary actor:** Student (User)

**Preconditions:**
- The application window is open. The zoom controls ("Zoom", "-", the current percentage, and "+") are shown at the bottom of the window, starting at 100%.

**Trigger:** The user selects "+" or "-", or presses Ctrl/Cmd and "+" or "-".

**Main success scenario:**
1. The user selects "+" (zoom in).
2. The system moves to the next zoom level (50%, 67%, 75%, 90%, 100%, 110%, 125%, 150%, 175%, or 200%) and shows the new percentage.
3. The system resizes the text throughout the window, including any open flashcard pop-up, and adds scroll bars where the larger content no longer fits.
4. The user selects "-" (zoom out).
5. The system moves to the previous zoom level and resizes the text again.

**Extensions:**
- 2a. If the zoom level is already 200%, "+" is disabled and the zoom level does not change.
- 5a. If the zoom level is already 50%, "-" is disabled and the zoom level does not change.

The zoom level applies to the whole window and is not saved between sessions; the application always starts at 100%.

**Success outcome:** The user can read the application's text at a comfortable size.

---
## Minimal Viable Product (MVP)

| Team Member | MVP Use Case |
|-------------|--------------|
| Wes | Create a Set of Flashcards |
| Ryan | Generate Flashcards from Lecture Notes |
| Elia | Edit Flashcard |
| Olivia | Create Multiple Sets of Flashcards |
| Abel | Login |
| Abel | Save and Load Study Sets |
| Wes | Practice Study Set |
| Olivia | Edit Study Set 
---
## Entities

### Flashcard

Stable UUID `id` and immutable `question` and `answer`. The getters expose these fields. The existing two-argument constructor creates an ID; the three-argument constructor rebuilds the same card from storage.

### StudySet

Stable UUID `id`, a `name`, and a `CardsList`. The getters expose the local working copy. `StudySetFactory.create` creates a new empty set.

### CardsList

Ordered flashcards with `addCard`, `removeCard`, `replaceCard`, `getCards`, and `size`. Replacing card text preserves its identity. Local changes are compared with the last acknowledged snapshot when Save is clicked.

### User

Authenticated UUID `id` and `email`. The `getId` and `getEmail` methods expose the account identity.

### CardsList

Ordered flashcards with `addCard`, `removeCard`, `replaceCard`, `moveCard`, `getCards`, `size`, and `isEmpty`. Replacing card text preserves its identity. Each change is recorded in a `MementoHistory`, so `undo` and `redo` restore earlier versions of the list.

### StudySetFactory

Creates new study sets. `create(name)` returns an empty `StudySet` with a generated UUID `id`.

### MementoHistory

Undo and redo history for one working copy, keeping up to 100 snapshots. `record` saves the state before an edit, and `undo` and `redo` return the previous or next snapshot.

### EditTimeline

Interface for anything that supports `undo` and `redo`. `EditTimeline.combine` merges several timelines, so one Undo or Redo on the Study sets screen applies the most recent change.

### PracticeSession

One practice session on a study set, with the flashcards in order, the current position, and each card's "Got it" or "Still learning" mark. `next`, `previous`, and `markCurrent` move through and mark flashcards, and `countGotIt`, `countStillLearning`, and `getStillLearningCards` give the summary and missed cards.

---

## API Usage

- **Gemini** generates questions and answers from uploaded notes. [Gemini API docs](https://ai.google.dev/gemini-api/docs/text-generation). Generation and blocked-response handling were tested with fixtures. A live PDF upload is still to be confirmed. [PDF upload PR](https://github.com/Tabel0112/team-project/pull/11)
- **Supabase Auth** handles signup and login. A live Java check verified login with a confirmed account. [Supabase Auth docs](https://supabase.com/docs/guides/auth)
- **Supabase Data API** stores and loads study sets. A live Java check saved a set and reopened it from a fresh process. [Supabase API docs](https://supabase.com/docs/guides/api) · [Verification details](database/README.md)

---
## Design Diagrams

### UML Class Diagram

Add Flashcard (Use Case 1) and View Flashcards depend on interfaces declared by their use cases. Both data access interfaces are implemented by the in-memory study set storage.

```mermaid
classDiagram
    AddFlashcardView --> AddFlashcardController
    AddFlashcardController --> AddFlashcardInputBoundary
    AddFlashcardInputBoundary <|.. AddFlashcardInteractor
    AddFlashcardInteractor --> AddFlashcardOutputBoundary
    AddFlashcardOutputBoundary <|.. AddFlashcardPresenter
    AddFlashcardInteractor --> AddFlashcardDataAccessInterface
    AddFlashcardDataAccessInterface <|.. InMemoryStudySetDataAccessObject
    StudySetView --> ShowCardsController
    ShowCardsController --> ShowCardsInputBoundary
    ShowCardsInputBoundary <|.. ShowCardsInteractor
    ShowCardsInteractor --> ShowCardsOutputBoundary
    ShowCardsOutputBoundary <|.. ShowCardsPresenter
    ShowCardsInteractor --> ShowCardsDataAccessInterface
    ShowCardsDataAccessInterface <|.. InMemoryStudySetDataAccessObject
```

Generate Flashcards from Lecture Notes (Use Case 2) starts when the user selects a PDF. The controller wraps its path in `UploadNotesInputData`. The interactor validates the file, reads its text, and generates candidate flashcards. It sends either the candidates or an error message to the presenter through the output boundary.

```mermaid
classDiagram
    UploadNotesPanel --> UploadNotesController
    UploadNotesController --> UploadNotesInputBoundary
    UploadNotesController ..> UploadNotesInputData : creates
    UploadNotesInputBoundary ..> UploadNotesInputData : accepts
    <<interface>> UploadNotesInputBoundary
    UploadNotesInputBoundary <|.. UploadNotesInteractor

    UploadNotesInteractor --> PdfTextReader
    <<interface>> PdfTextReader
    PdfTextReader <|.. PdfBoxTextReader
    UploadNotesInteractor --> QuestionGenerator
    <<interface>> QuestionGenerator
    QuestionGenerator <|.. GeminiQuestions

    UploadNotesInteractor --> UploadNotesOutputBoundary
    UploadNotesInteractor ..> UploadNotesOutputData : creates on success
    UploadNotesOutputBoundary ..> UploadNotesOutputData : accepts on success
    <<interface>> UploadNotesOutputBoundary
    UploadNotesOutputBoundary <|.. UploadNotesPresenter
    UploadNotesPresenter ..> UploadNotesState : creates ready or failed state
    UploadNotesPresenter --> UploadNotesViewModel : updates on UI thread
    UploadNotesViewModel --> UploadNotesState : stores
    UploadNotesPanel --> UploadNotesViewModel : observes
```

The panel displays the generated cards for review. Once the user confirms a nonempty selection, the panel invokes a callback supplied by `AppBuilder`. The callback passes the title and selected cards to `CreateStudySetController.createFromNotes` for the current session.

```mermaid
classDiagram
    AppBuilder --> UploadNotesPanel : supplies confirmation callback
    AppBuilder --> CreateStudySetController : calls createFromNotes
    CreateStudySetController ..> CreateStudySetInputData : creates from selection
    CreateStudySetController --> CreateStudySetInputBoundary
    <<interface>> CreateStudySetInputBoundary
    CreateStudySetInputBoundary <|.. CreateStudySetInteractor
    CreateStudySetInteractor --> CreateStudySetOutputBoundary
    CreateStudySetOutputBoundary <|.. CreateStudySetPresenter
    CreateStudySetInteractor --> CreateStudySetDataAccessInterface
    CreateStudySetDataAccessInterface <|.. InMemoryStudySetDataAccessObject
    CreateStudySetInteractor --> StudySetFactory
```

Edit Flashcard (Use Case 3), Delete Flashcard (3a), and Reorder Flashcards (3b) each depend on interfaces declared by their use cases. All three data access interfaces are implemented by the in-memory study set storage.

```mermaid
classDiagram
    EditFlashcardView --> EditFlashcardController
    EditFlashcardController --> EditFlashcardInputBoundary
    EditFlashcardInputBoundary <|.. EditFlashcardInteractor
    EditFlashcardInteractor --> EditFlashcardOutputBoundary
    EditFlashcardOutputBoundary <|.. EditFlashcardPresenter
    EditFlashcardInteractor --> EditFlashcardDataAccessInterface
    EditFlashcardDataAccessInterface <|.. InMemoryStudySetDataAccessObject
    EditFlashcardView --> DeleteFlashcardController
    DeleteFlashcardController --> DeleteFlashcardInputBoundary
    DeleteFlashcardInputBoundary <|.. DeleteFlashcardInteractor
    DeleteFlashcardInteractor --> DeleteFlashcardOutputBoundary
    DeleteFlashcardOutputBoundary <|.. DeleteFlashcardPresenter
    DeleteFlashcardInteractor --> DeleteFlashcardDataAccessInterface
    DeleteFlashcardDataAccessInterface <|.. InMemoryStudySetDataAccessObject
    ShowCardsView --> ReorderFlashcardsController
    ReorderFlashcardsController --> ReorderFlashcardsInputBoundary
    ReorderFlashcardsInputBoundary <|.. ReorderFlashcardsInteractor
    ReorderFlashcardsInteractor --> ReorderFlashcardsOutputBoundary
    ReorderFlashcardsOutputBoundary <|.. ReorderFlashcardsPresenter
    ReorderFlashcardsInteractor --> ReorderFlashcardsDataAccessInterface
    ReorderFlashcardsDataAccessInterface <|.. InMemoryStudySetDataAccessObject
```

Create Study Set (Use Case 4) depends on interfaces declared by its use case, and uses `StudySetFactory` to build new study sets.

```mermaid
classDiagram
    CreateStudySetView --> CreateStudySetController
    CreateStudySetController --> CreateStudySetInputBoundary
    CreateStudySetInputBoundary <|.. CreateStudySetInteractor
    CreateStudySetInteractor --> CreateStudySetOutputBoundary
    CreateStudySetOutputBoundary <|.. CreateStudySetPresenter
    CreateStudySetInteractor --> CreateStudySetDataAccessInterface
    CreateStudySetDataAccessInterface <|.. InMemoryStudySetDataAccessObject
    CreateStudySetInteractor --> StudySetFactory
```

Login (Use Case 5) and Save and Load Study Sets (Use Case 6) depend on interfaces declared by their use cases. The Supabase gateway implements their data access interfaces. `AppBuilder` connects them to Swing and shares a single worker and busy state across login, save, and load.

```mermaid
classDiagram
    LoginPanel --> LoginController
    LoginPanel --> LoginViewModel
    LoginController --> LoginInputBoundary
    LoginController --> LoginInteraction
    LoginInteraction <|.. LoginPresenter
    LoginInputBoundary <|.. LoginInteractor
    LoginInteractor --> LoginOutputBoundary
    LoginOutputBoundary <|.. LoginPresenter
    LoginPresenter --> LoginViewModel
    LoginInteractor --> LoginWorkspace
    LoginInteractor --> LoginDataAccessInterface
    LoginDataAccessInterface <|.. SupabaseGateway
    CloudPanel --> SaveStudySetController
    CloudPanel --> LoadStudySetsController
    SaveStudySetController --> SessionRequests
    LoadStudySetsController --> SessionRequests
    SaveStudySetController --> SaveStudySetInputBoundary
    SaveStudySetInputBoundary <|.. SaveStudySetInteractor
    SaveStudySetController --> SaveAllStudySetsInputBoundary
    SaveAllStudySetsInputBoundary <|.. SaveAllStudySetsInteractor
    LoadStudySetsController --> LoadStudySetsInputBoundary
    LoadStudySetsInputBoundary <|.. LoadStudySetsInteractor
    SaveStudySetInteractor --> SaveStudySetDataAccessInterface
    LoadStudySetsInteractor --> LoadStudySetsWorkspace
    LoadStudySetsWorkspace <|.. InMemoryStudySetDataAccessObject
    LoadStudySetsInteractor --> LoadStudySetsDataAccessInterface
    SaveStudySetDataAccessInterface <|.. SupabaseGateway
    SaveAllStudySetsInteractor --> SaveAllStudySetsDataAccessInterface
    SaveStudySetDataAccessInterface <|-- SaveAllStudySetsDataAccessInterface
    SaveAllStudySetsDataAccessInterface <|.. SupabaseGateway
    LoadStudySetsDataAccessInterface <|.. SupabaseGateway
    SaveStudySetInteractor --> SaveStudySetOutputBoundary
    LoadStudySetsInteractor --> LoadStudySetsOutputBoundary
    SaveStudySetOutputBoundary <|.. SaveStudySetPresenter
    SaveAllStudySetsInteractor --> SaveAllStudySetsOutputBoundary
    SaveAllStudySetsOutputBoundary <|.. SaveStudySetPresenter
    LoadStudySetsOutputBoundary <|.. LoadStudySetsPresenter
```

### Sequence Diagrams

```mermaid
sequenceDiagram
    actor Student
    participant UI as Swing UI
    participant Controller as SaveStudySetController
    participant Requests as SessionRequests
    participant Save as SaveAllStudySetsInteractor
    participant Store as WorkingStudySets
    participant Cloud as SupabaseGateway
    participant Presenter as SaveStudySetPresenter
    Student->>UI: Click Save All
    UI->>Controller: saveAll()
    Controller->>Requests: Submit save for the current account
    Requests->>Save: execute(userId) on the session worker
    loop Queued deletions first
        Save->>Cloud: Resolve any pending first-save receipt, then delete exact set ID
        alt Deletion confirmed
            Save->>Store: Clear confirmed deletion
        else Operation failed
            Save->>Store: Keep failed deletion for retry
        end
    end
    loop New or dirty study sets
        Save->>Store: Capture or reuse pending changes
        Save->>Cloud: Commit one set atomically
        alt Save confirmed
            Cloud-->>Save: Saved revision
            Save->>Store: Acknowledge the confirmed snapshot
        else Save failed
            Save->>Store: Keep pending save for retry
        end
    end
    opt Order of saved study sets changed
        Save->>Store: Capture or reuse pending list order
        Save->>Cloud: Save list order at the loaded order revision
        alt Save confirmed
            Cloud-->>Save: Saved order revision
            Save->>Store: Acknowledge the confirmed list order
        else Save failed
            Save->>Store: Keep the same order request for retry
        end
    end
    Save->>Presenter: savedAll(batch outcome)
    Presenter-->>UI: Show counts and any partial failure on the event thread
```

---
## How to Run

Requires Java 11+ and Maven. From the project directory:

```sh
mvn compile exec:java "-Dexec.mainClass=app.Main"
```

### Supabase setup

Follow the [Supabase setup guide](database/README.md) to install the schema or upgrade an existing project.

Set these environment variables or add them to the ignored `.env` file in the project directory:

```dotenv
SUPABASE_URL=https://<project-reference>.supabase.co
SUPABASE_ANON_KEY=<publishable-key-or-legacy-anon-key>
```

### Login and manual Save

Log in with a confirmed account, or sign up and confirm your email first. Login loads your saved study sets in order and downloads their flashcards before showing the list. Opening or reviewing a set uses the loaded working copy, including any unsaved rename or card edits. Changes stay local until you click **Save All**. It submits queued set deletions first, then saves all new and changed sets and any changed list order. **Refresh** asks before discarding all unsaved work and reloading the signed-in account's saved sets, order, and cards. It keeps you signed in and returns to the list after the complete download is checked and installed. Cancel or a failed reload preserves your work and pending operations. Use **Refresh** to retry a failed initial load. If some Save All operations fail, successful operations stay saved and failed work remains available for retry. The app also asks before discarding unsaved study changes when you log out or close it. If your session expires, click **Save All** first when possible, then log out and log in again.

### Validation

```sh
mvn test
```

Live Supabase login, set and card save, and reopen checks passed before the list-order migration. The [verification guide](database/README.md) records those checks and the list-order walkthrough.
