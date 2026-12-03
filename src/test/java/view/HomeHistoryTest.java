package view;

import data_access.InMemoryStudySetDataAccessObject;
import entity.Flashcard;
import entity.StudySet;
import interface_adapter.create_study_set.CreateStudySetViewModel;
import java.awt.BorderLayout;
import java.awt.Container;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class HomeHistoryTest {
  @Test public void clickingTheListBackgroundRequestsHomeFocus() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      boolean[] requested = {false};
      CreateStudySetView home = new CreateStudySetView(new CreateStudySetViewModel(),
          () -> "user", item -> { }) {
        @Override public boolean requestFocusInWindow() { requested[0] = true; return true; }
      };
      BorderLayout layout = (BorderLayout) home.getLayout();
      Container library = (Container) layout.getLayoutComponent(BorderLayout.CENTER);
      BorderLayout libraryLayout = (BorderLayout) library.getLayout();
      javax.swing.JScrollPane list = (javax.swing.JScrollPane) libraryLayout.getLayoutComponent(BorderLayout.CENTER);
      java.awt.Component background = list.getViewport().getView();
      background.dispatchEvent(new java.awt.event.MouseEvent(background,
          java.awt.event.MouseEvent.MOUSE_PRESSED, 1, 0, 10, 40, 1, false,
          java.awt.event.MouseEvent.BUTTON1));
      assertTrue(requested[0]);
    });
  }

  @Test public void onePairReplaysTypingCardEditsAndRenamesInOrder() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      InMemoryStudySetDataAccessObject repo = new InMemoryStudySetDataAccessObject();
      StudySet set = new StudySet("set", "Biology");
      repo.save("user", set);
      set.getCardsList().addCard(new Flashcard("Old question", "Old answer"));
      CreateStudySetViewModel model = new CreateStudySetViewModel();
      CreateStudySetView home = new CreateStudySetView(model, () -> "user", ignored -> { });
      home.bindHomeHistory(new use_case.home_history.HomeHistoryInteractor(
          () -> repo.homeHistories("user"), home.nameDraftHistory()), model::firePropertyChanged);
      BorderLayout layout = (BorderLayout) home.getLayout();
      HistoryControls controls = (HistoryControls) layout.getLayoutComponent(BorderLayout.SOUTH);
      Container form = (Container) layout.getLayoutComponent(BorderLayout.NORTH);
      Container input = (Container) ((BorderLayout) form.getLayout()).getLayoutComponent(BorderLayout.CENTER);
      JTextField name = (JTextField) input.getComponent(1);
      name.setText("Draft");
      repo.rename("user", "set", "Genetics");
      set.getCardsList().replaceCard(0, new Flashcard("New question", "New answer"));
      model.firePropertyChanged();
      controls.undo.doClick(0);
      assertEquals("Old question", set.getCardsList().getCards().get(0).getQuestion());
      assertEquals("Old answer", set.getCardsList().getCards().get(0).getAnswer());
      controls.undo.doClick(0);
      assertEquals("Biology", repo.getStudySetById("set").getName());
      controls.undo.doClick(0);
      assertEquals("", name.getText());
      controls.redo.doClick(0);
      assertEquals("Draft", name.getText());
      controls.redo.doClick(0);
      controls.redo.doClick(0);
      assertEquals("Genetics", repo.getStudySetById("set").getName());
      assertEquals("New question", set.getCardsList().getCards().get(0).getQuestion());
      controls.undo.doClick(0);
      name.setText("Another draft");
      assertFalse(controls.redo.isEnabled());
    });
  }
}
