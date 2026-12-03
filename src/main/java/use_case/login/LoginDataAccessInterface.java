package use_case.login;

import entity.User;
import use_case.cloud.CloudException;

/** The account operations the Login use case needs: logging in, signing up, and forgetting the session. */
public interface LoginDataAccessInterface {
  User login(String email, char[] password, String requiredUserId) throws CloudException;
  void signup(String email, char[] password) throws CloudException;
  void forgetSession();
}
