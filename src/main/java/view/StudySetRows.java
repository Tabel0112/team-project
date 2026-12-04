package view;

import interface_adapter.create_study_set.CreateStudySetState.Item;
import java.awt.Component;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Keeps existing study-set controls attached when their displayed data is unchanged. */
final class StudySetRows {
  private final JPanel panel;
  private final JLabel empty;
  private Map<String, Entry> entries = new HashMap<>();

  StudySetRows(JPanel panel, String emptyMessage) {
    this.panel = panel;
    empty = new JLabel(emptyMessage);
  }

  void update(List<Item> items, Function<Item, Component> create) {
    // Creation preserves the existing prefix. Avoid rebuilding the lookup table on this hot path.
    if (!entries.isEmpty() && items.size() >= entries.size()) {
      int prefix = 0;
      while (prefix < entries.size()) {
        Item item = items.get(prefix);
        Entry entry = entries.get(item.getId());
        if (entry == null || !entry.matches(item) || panel.getComponent(prefix) != entry.row) { break; }
        prefix++;
      }
      if (prefix == entries.size()) {
        if (prefix == items.size()) { return; }
        for (int index = prefix; index < items.size(); index++) {
          Item item = items.get(index);
          Component row = create.apply(item);
          entries.put(item.getId(), new Entry(item, row));
          panel.add(row);
        }
        panel.revalidate();
        panel.repaint();
        return;
      }
    }
    Map<String, Entry> next = new HashMap<>();
    boolean changed = false;
    if (!items.isEmpty() && empty.getParent() == panel) {
      panel.remove(empty);
      changed = true;
    }
    for (int index = 0; index < items.size(); index++) {
      Item item = items.get(index);
      Entry entry = entries.remove(item.getId());
      if (entry == null || !entry.matches(item)) {
        if (entry != null) {
          panel.remove(entry.row);
        }
        entry = new Entry(item, create.apply(item));
        panel.add(entry.row, index);
        changed = true;
      } else if (panel.getComponent(index) != entry.row) {
        panel.setComponentZOrder(entry.row, index);
        changed = true;
      }
      next.put(item.getId(), entry);
    }
    for (Entry removed : entries.values()) {
      panel.remove(removed.row);
      changed = true;
    }
    entries = next;
    if (items.isEmpty() && empty.getParent() == null) {
      panel.add(empty);
      changed = true;
    }
    if (changed) {
      panel.revalidate();
      panel.repaint();
    }
  }

  private static final class Entry {
    final Item item;
    final Component row;

    Entry(Item item, Component row) {
      this.item = item;
      this.row = row;
    }

    boolean matches(Item other) {
      return item.getCardCount() == other.getCardCount() && Objects.equals(item.getName(), other.getName());
    }
  }
}
