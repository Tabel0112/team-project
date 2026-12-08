package view;

import interface_adapter.load_study_sets.LoadStudySetsController;
import interface_adapter.login.LoginViewModel;
import interface_adapter.save_study_set.SaveStudySetController;
import java.util.function.BooleanSupplier;
import javax.swing.JButton;

import javax.swing.JPanel;

/** Explicit cloud actions; local study-set controls stay in their existing views. */
public final class CloudPanel extends JPanel {
  public CloudPanel(LoginViewModel model, LoadStudySetsController load, SaveStudySetController save,
      BooleanSupplier confirmRefresh) {
    JButton refresh = new JButton("Refresh All");
    JButton saveAll = new JButton("Save All");
    saveAll.setToolTipText("Save all local changes to your account");
    StudyStyle.primary(saveAll);
    add(refresh); add(saveAll);
    refresh.addActionListener(event -> load.refresh(confirmRefresh));
    saveAll.addActionListener(event -> save.saveAll());
    Runnable update = () -> {
      boolean enabled = model.getUser() != null && !model.isBusy();
      refresh.setEnabled(enabled); saveAll.setEnabled(enabled);
    };
    model.addPropertyChangeListener(event -> update.run()); update.run();
  }
}
