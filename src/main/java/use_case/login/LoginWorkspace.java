package use_case.login;

/** Access to the local work that must be cleared on sign-out. */
@FunctionalInterface
public interface LoginWorkspace {
  void clear();
}
