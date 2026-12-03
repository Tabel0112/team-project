package view;

import interface_adapter.create_study_set.NameDraftHistory;

import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** Records word-sized name drafts on the same timeline as committed home-page edits. */
final class HomeNameHistory implements DocumentListener {
  private final JTextField field;
  private final Runnable refresh;
  final NameDraftHistory draft = new NameDraftHistory();
  private boolean applying;

  HomeNameHistory(JTextField field, Runnable refresh) {
    this.field = field;
    this.refresh = refresh;
    field.getDocument().addDocumentListener(this);
    field.addFocusListener(new java.awt.event.FocusAdapter() {
      @Override public void focusLost(java.awt.event.FocusEvent event) { draft.endTypingGroup(); }
    });
  }

  void reset() {
    draft.reset();
    render();
    refresh.run();
  }

  void render() {
    if (field.getText().equals(draft.value())) { return; }
    applying = true;
    try { field.setText(draft.value()); }
    finally { applying = false; }
  }

  public void insertUpdate(DocumentEvent event) { changed(event, true); }
  public void removeUpdate(DocumentEvent event) { changed(event, false); }
  public void changedUpdate(DocumentEvent event) { }

  private void changed(DocumentEvent event, boolean insert) {
    if (applying) { return; }
    draft.changed(field.getText(), event.getOffset(), insert && event.getLength() == 1);
    refresh.run();
  }
}
