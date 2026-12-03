package view;

import java.awt.*;
import javax.swing.*;
import javax.swing.text.JTextComponent;

/** Compact, centered form shared by the study set and flashcard editors. */
final class EditorForm extends JPanel {
  private final GridBagConstraints row = new GridBagConstraints();

  EditorForm(JPanel page, JLabel title) {
    super(new GridBagLayout());
    page.setLayout(new GridBagLayout());
    page.add(this);
    setBackground(Color.WHITE);
    setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createLineBorder(StudyStyle.BORDER),
        BorderFactory.createEmptyBorder(14, 28, 14, 28)));
    row.gridx = 0;
    row.gridy = GridBagConstraints.RELATIVE;
    row.fill = GridBagConstraints.HORIZONTAL;
    row.insets = new Insets(3, 0, 3, 0);
    title.setHorizontalAlignment(JLabel.CENTER);
    title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
    title.setForeground(StudyStyle.INK);
    add(title, row);
  }

  void field(String caption, JTextComponent input) {
    JLabel label = StudyStyle.heading(caption, 16);
    label.setLabelFor(input);
    label.setHorizontalAlignment(JLabel.CENTER);
    add(label, row);
    input.setFont(input.getFont().deriveFont(18f));
    input.setMargin(new Insets(5, 9, 5, 9));
    if (input instanceof JTextArea) {
      JTextArea area = (JTextArea) input;
      area.setRows(3);
      area.setColumns(26);
      area.setLineWrap(true);
      area.setWrapStyleWord(true);
      add(new JScrollPane(area), row);
    } else {
      add(input, row);
    }
  }

  void controls(JPanel controls) {
    controls.setOpaque(false);
    add(controls, row);
  }

  void actions(JLabel error, JButton primary, JButton... others) {
    error.setHorizontalAlignment(JLabel.CENTER);
    error.setForeground(new Color(159, 43, 48));
    add(error, row);
    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
    buttons.setOpaque(false);
    StudyStyle.primary(primary);
    buttons.add(primary);
    for (JButton other : others) {
      buttons.add(other);
    }
    add(buttons, row);
  }
}
