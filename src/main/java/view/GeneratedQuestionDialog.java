package view;

import entity.Flashcard;
import java.awt.Component;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;

/** Collects the questions selected for a new study set. */
final class GeneratedQuestionDialog {
    private GeneratedQuestionDialog() { }

    static List<Flashcard> select(Component parent, List<Flashcard> cards) {
        JPanel questions = new JPanel();
        questions.setLayout(new BoxLayout(questions, BoxLayout.Y_AXIS));
        List<JCheckBox> choices = new ArrayList<>();
        JButton create = new JButton("Create study set");
        create.setEnabled(false);
        for (Flashcard card : cards) {
            String question = card.getQuestion().replace("&", "&amp;")
                    .replace("<", "&lt;").replace(">", "&gt;");
            JCheckBox choice = new JCheckBox("<html><body width='320'>" + question + "</body></html>");
            choice.getAccessibleContext().setAccessibleName(card.getQuestion());
            choices.add(choice);
            questions.add(choice);
            choice.addItemListener(event -> create.setEnabled(choices.stream().anyMatch(JCheckBox::isSelected)));
        }

        JScrollPane scroll = new JScrollPane(questions);
        scroll.setPreferredSize(new Dimension(500, Math.min(360, questions.getPreferredSize().height + 8)));
        JOptionPane pane = new JOptionPane(new Object[]{"Select questions to include in your study set.", scroll},
                JOptionPane.PLAIN_MESSAGE, JOptionPane.DEFAULT_OPTION, null, new Object[]{create, "Cancel"});
        create.addActionListener(event -> pane.setValue(create));
        JDialog dialog = pane.createDialog(parent, "Review generated questions");
        dialog.setVisible(true);
        dialog.dispose();

        List<Flashcard> selected = new ArrayList<>();
        if (pane.getValue() == create) {
            for (int i = 0; i < choices.size(); i++) {
                if (choices.get(i).isSelected()) {
                    selected.add(cards.get(i));
                }
            }
        }
        return selected;
    }
}
