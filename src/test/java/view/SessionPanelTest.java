package view;

import entity.User;
import interface_adapter.login.LoginViewModel;
import javax.swing.*;
import org.junit.Test;
import static org.junit.Assert.*;

public class SessionPanelTest {
  @Test
  public void workspaceAppearsOnlyAfterAuthenticationAndClosesOnLogout() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      LoginViewModel model = new LoginViewModel();
      JTabbedPane pages = new JTabbedPane();
      SessionPanel session = new SessionPanel(model, null, pages, new JPanel(), () -> { });
      java.awt.Component login = session.getComponent(0);
      java.awt.Component workspace = session.getComponent(1);
      assertTrue(SwingUtilities.isDescendingFrom(pages, workspace));
      assertTrue(login.isVisible());
      assertFalse(workspace.isVisible());
      model.setBusy(true);
      model.message("Logging in...");
      assertTrue(login.isVisible());
      model.setUser(new User("id", "student@example.com"));
      assertTrue(workspace.isVisible());
      assertFalse(login.isVisible());
      model.setBusy(false);
      model.setUser(null);
      assertTrue(login.isVisible());
      assertFalse(workspace.isVisible());
    });
  }
}
