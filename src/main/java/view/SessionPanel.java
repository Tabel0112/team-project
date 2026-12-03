package view;

import interface_adapter.login.LoginController;
import interface_adapter.login.LoginViewModel;
import java.awt.*;
import java.util.Objects;
import javax.swing.*;

/** Switches between the credential screen and the signed-in workspace. */
public final class SessionPanel extends JPanel {
  private String scope;

  public SessionPanel(LoginViewModel model, LoginController controller, JTabbedPane pages,
                      JPanel cloudActions, Runnable onLogout) {
    CardLayout screens = new CardLayout();
    setLayout(screens);
    JPanel workspace = new JPanel(new BorderLayout(0, 12));
    workspace.setBorder(BorderFactory.createEmptyBorder(16, 22, 12, 22));
    JPanel header = new JPanel(new BorderLayout(16, 0));
    header.setBackground(StudyStyle.INK);
    header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
    JLabel title = StudyStyle.heading("Study App", 24);
    title.setForeground(Color.WHITE);
    header.add(title, BorderLayout.WEST);
    JPanel account = new JPanel(new BorderLayout(10, 0));
    account.setOpaque(false);
    JLabel identity = new JLabel();
    identity.setForeground(Color.WHITE);
    identity.setHorizontalAlignment(SwingConstants.TRAILING);
    identity.setMinimumSize(new Dimension(0, identity.getPreferredSize().height));
    JButton logout = new JButton("Log out");
    account.add(identity, BorderLayout.CENTER);
    account.add(logout, BorderLayout.EAST);
    header.add(account, BorderLayout.CENTER);
    workspace.add(header, BorderLayout.NORTH);
    workspace.add(pages, BorderLayout.CENTER);
    JTextArea status = StudyStyle.statusArea(50);
    status.setMinimumSize(new Dimension(0, status.getPreferredSize().height));
    JPanel footer = new JPanel(new BorderLayout(16, 0));
    footer.add(status, BorderLayout.CENTER);
    footer.add(cloudActions, BorderLayout.EAST);
    workspace.add(footer, BorderLayout.SOUTH);
    add(new PageScrollPane(new LoginPanel(model, controller, () -> screens.show(this, "workspace"))), "login");
    add(new PageScrollPane(workspace), "workspace");
    logout.addActionListener(event -> onLogout.run());

    Runnable update = () -> {
      String next = model.scope();
      if (next == null || !Objects.equals(scope, next)) {
        screens.show(this, next == null ? "login" : "workspace");
      }
      scope = next;
      identity.setText(model.getUser() == null ? "" : model.getUser().getEmail());
      identity.setToolTipText(identity.getText());
      status.setText(model.getMessage());
      logout.setEnabled(!model.isBusy());
    };
    model.addPropertyChangeListener(event -> update.run());
    update.run();
  }
}
