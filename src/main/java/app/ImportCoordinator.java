package app;

import entity.Flashcard;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;

/** Coordinates reviewed imports with workspace refresh and logout on the UI thread. */
final class ImportCoordinator {
  private final BooleanSupplier busy;
  private final BooleanSupplier signedIn;
  private final BiConsumer<String, List<Flashcard>> create;
  private final List<Runnable> pending = new ArrayList<>();
  private long generation;

  ImportCoordinator(BooleanSupplier busy, BooleanSupplier signedIn, BiConsumer<String, List<Flashcard>> create) {
    this.busy = busy;
    this.signedIn = signedIn;
    this.create = create;
  }

  BiConsumer<String, List<Flashcard>> forCurrentSession() {
    long session = generation;
    return (title, cards) -> accept(session, title, cards);
  }

  private void accept(long session, String title, List<Flashcard> cards) {
    if (session != generation || !signedIn.getAsBoolean()) { return; }
    if (busy.getAsBoolean()) {
      List<Flashcard> snapshot = List.copyOf(cards);
      pending.add(() -> accept(session, title, snapshot));
    } else {
      create.accept(title, cards);
    }
  }

  void drain() {
    if (busy.getAsBoolean() || pending.isEmpty()) { return; }
    List<Runnable> ready = List.copyOf(pending);
    pending.clear();
    ready.forEach(Runnable::run);
  }

  void reset() {
    generation++;
    pending.clear();
  }
}
