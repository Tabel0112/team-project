package use_case.login;
/** The input boundary for the Login use case. */
public interface LoginInputBoundary {
  void execute(LoginInputData input);

  /** Forgets the saved session so the next launch starts logged out. */
  void logout();
}
