package use_case.login;
/** The output boundary for the Login use case. */
public interface LoginOutputBoundary {
  void loggedIn(LoginOutputData user);
  void signupSubmitted(String message);
  void failed(String message);
  void loggedOut();
}
