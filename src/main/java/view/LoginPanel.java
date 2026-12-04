package view;

import interface_adapter.login.LoginController;
import interface_adapter.login.LoginViewModel;
import java.awt.*;
import javax.swing.*;

/** Credential screen shared by initial sign-in and same-account session renewal. */
public final class LoginPanel extends JPanel {
  public LoginPanel(LoginViewModel model, LoginController controller, Runnable returnToWorkspace) {
    super(new GridBagLayout());
    setBackground(StudyStyle.INK);
    JPanel form = new JPanel(new GridBagLayout());
    form.setBackground(Color.WHITE);
    form.setBorder(BorderFactory.createEmptyBorder(32, 40, 32, 40));
    GridBagConstraints row = new GridBagConstraints();
    row.gridx = 0;
    row.gridy = GridBagConstraints.RELATIVE;
    row.fill = GridBagConstraints.HORIZONTAL;
    row.insets = new Insets(4, 0, 4, 0);

    form.add(StudyStyle.heading("Snipqet", 30), row);
    JTextField email = new JTextField(28);
    JPasswordField password = new JPasswordField(28);
    JLabel emailLabel = new JLabel("Email");
    emailLabel.setLabelFor(email);
    JLabel passwordLabel = new JLabel("Password");
    passwordLabel.setLabelFor(password);
    form.add(emailLabel, row);
    form.add(email, row);
    form.add(passwordLabel, row);
    form.add(password, row);

    JButton login = new JButton("Log in");
    StudyStyle.primary(login);
    JButton signup = new JButton("Sign up");
    JButton back = new JButton("Back to workspace");
    JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
    actions.setOpaque(false);
    actions.add(login);
    actions.add(Box.createHorizontalStrut(8));
    actions.add(signup);
    actions.add(back);
    form.add(actions, row);
    JTextArea status = StudyStyle.statusArea(34);
    form.add(status, row);
    add(form);

    login.addActionListener(event -> submit(controller, email, password, false));
    signup.addActionListener(event -> submit(controller, email, password, true));
    password.addActionListener(event -> login.doClick());
    back.addActionListener(event -> {
      password.setText("");
      returnToWorkspace.run();
    });
    Runnable update = () -> {
      boolean signedIn = model.getUser() != null;
      if (signedIn) {
        email.setText(model.getUser().getEmail());
      }
      email.setEditable(!signedIn);
      signup.setVisible(!signedIn);
      back.setVisible(signedIn);
      for (JComponent control : new JComponent[]{email, password, login, signup, back}) {
        control.setEnabled(!model.isBusy());
      }
      status.setText(model.getMessage());
    };
    model.addPropertyChangeListener(event -> update.run());
    update.run();
  }

  private static void submit(LoginController controller, JTextField email,
                             JPasswordField password, boolean signup) {
    char[] value = password.getPassword();
    password.setText("");
    controller.login(email.getText(), value, signup);
  }
}
