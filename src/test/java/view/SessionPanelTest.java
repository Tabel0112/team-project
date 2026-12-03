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
      boolean[] expired = {false};
      SessionPanel session = new SessionPanel(model, null, pages, new JPanel(), () -> model.setUser(null), () -> expired[0]);
      java.awt.Component login = session.getComponent(0);
      java.awt.Container workspace = pages.getParent();
      assertTrue(login.isVisible());
      assertFalse(workspace.isVisible());
      model.setBusy(true);
      model.message("Logging in...");
      assertTrue(login.isVisible());
      model.setUser(new User("id", "student@example.com"));
      assertTrue(workspace.isVisible());
      assertFalse(login.isVisible());
      model.setBusy(false);
      assertNull(button(workspace, "Log in"));
      JButton renew = button(workspace, "Renew session");
      assertFalse(renew.isVisible());
      expired[0] = true;
      model.message("Session expired");
      assertTrue(renew.isVisible());
      renew.doClick(0);
      assertTrue(login.isVisible());
      button((java.awt.Container) login, "Back to workspace").doClick(0);
      assertTrue(workspace.isVisible());
      button(workspace, "Log out").doClick(0);
      assertTrue(login.isVisible());
      assertFalse(workspace.isVisible());
    });
  }

  private static JButton button(java.awt.Container parent, String label) {
    for (java.awt.Component child : parent.getComponents()) {
      if (child instanceof JButton && label.equals(((JButton) child).getText())) {
        return (JButton) child;
      }
      if (child instanceof java.awt.Container) {
        JButton found = button((java.awt.Container) child, label);
        if (found != null) { return found; }
      }
    }
    return null;
  }
}
