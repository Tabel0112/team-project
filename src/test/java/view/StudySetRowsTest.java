package view;

import interface_adapter.create_study_set.CreateStudySetState.Item;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

public class StudySetRowsTest {
  @Test public void appendingOneSetCreatesOnlyOneControlAndRestoresOrderAfterDrag() throws Exception {
    SwingUtilities.invokeAndWait(() -> {
      JPanel panel = new JPanel();
      StudySetRows rows = new StudySetRows(panel, "Empty");
      AtomicInteger created = new AtomicInteger();
      Function<Item, Component> create = item -> {
        created.incrementAndGet();
        return new JButton(item.getName());
      };
      List<Item> items = new ArrayList<>();
      for (int i = 0; i < 100; i++) {
        items.add(new Item(String.valueOf(i), "Set " + i, 0));
      }
      rows.update(items, create);
      Component first = panel.getComponent(0);
      items.add(new Item("new", "New set", 0));
      rows.update(items, create);
      panel.setComponentZOrder(first, 10);
      rows.update(items, create);
      assertSame(first, panel.getComponent(0));
      assertEquals(101, created.get());
      items.remove(0);
      rows.update(items, create);
      assertNull(first.getParent());
      assertEquals(100, panel.getComponentCount());
    });
  }
}
