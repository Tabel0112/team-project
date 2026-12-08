package view;

import interface_adapter.load_study_sets.LoadStudySetsController;
import interface_adapter.login.LoginViewModel;
import interface_adapter.save_study_set.SaveStudySetController;
import java.util.function.BooleanSupplier;
import javax.swing.JButton;
import javax.swing.JPanel;

/** Explicit cloud actions; local study-set controls stay in their existing views. */
public final class CloudPanel extends JPanel {
  public CloudPanel(LoginViewModel model, SaveStudySetController saveController,
      LoadStudySetsController loadController, BooleanSupplier confirmRefresh) {
    JButton refresh = new JButton("Refresh All");
    JButton save = new JButton("Save All");
    save.setToolTipText("Save all local changes to your account");
    StudyStyle.primary(save);
    add(refresh); add(save);
    refresh.addActionListener(event -> loadController.refresh(confirmRefresh));
    save.addActionListener(event -> saveController.saveAll());
    Runnable update = () -> {
      boolean enabled = model.getUser() != null && !model.isBusy();
      refresh.setEnabled(enabled); save.setEnabled(enabled);
    };
    model.addPropertyChangeListener(event -> update.run()); update.run();
  }
}
