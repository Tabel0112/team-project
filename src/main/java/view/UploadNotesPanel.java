package view;

<<<<<<< HEAD
import use_case.upload_notes.GenerateQuestions;
=======
>>>>>>> main
import entity.Flashcard;
import interface_adapter.upload_notes.UploadNotesController;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.nio.file.Path;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * The Upload PDF tab: the user chooses a PDF of lecture notes, reviews the generated
 * questions, and picks which ones to turn into a new study set.
 */
public final class UploadNotesPanel extends JPanel {
    private final JButton choose = new JButton("Generate questions from PDF");
    private final JLabel status = new JLabel(" ");
    private final JTextArea preview = new JTextArea();

    private final BiConsumer<String, List<Flashcard>> onGenerated;

<<<<<<< HEAD
    public UploadNotesPanel(GenerateQuestions questions, BiConsumer<String, List<Flashcard>> onGenerated) {
=======
    /**
     * Builds the panel.
     *
     * @param controller  generates flashcards from the chosen PDF
     * @param onGenerated receives the study set title and the flashcards the user picked
     */
    public UploadNotesPanel(UploadNotesController controller, BiConsumer<String, List<Flashcard>> onGenerated) {
>>>>>>> main
        super(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        this.onGenerated = onGenerated;
        JPanel controls = new JPanel(new BorderLayout(12, 8));
        controls.add(StudyStyle.heading("Import study notes", 22), BorderLayout.NORTH);
<<<<<<< HEAD
        controls.add(new JLabel("PDF with selectable text, up to " + GenerateQuestions.MAX_MIB + " MiB"));
=======
        controls.add(new JLabel("PDF with selectable text, up to " + controller.maxFileSizeMib() + " MiB"));
>>>>>>> main
        StudyStyle.primary(choose);
        controls.add(choose, BorderLayout.EAST);
        add(controls, BorderLayout.NORTH);
        preview.setMargin(new java.awt.Insets(14, 16, 14, 16));
        preview.setEditable(false);
        preview.setLineWrap(true);
        preview.setWrapStyleWord(true);
        add(new JScrollPane(preview), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
        choose.addActionListener(event -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter("PDF documents", "pdf"));
            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
<<<<<<< HEAD
                read(questions, chooser.getSelectedFile().toPath());
=======
                read(controller, chooser.getSelectedFile().toPath());
>>>>>>> main
            }
        });
    }

    private List<Flashcard> reviewQuestions(List<Flashcard> cards) {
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
        JDialog dialog = pane.createDialog(this, "Review generated questions");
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

<<<<<<< HEAD
    private void read(GenerateQuestions questions, Path file) {
=======
    private void read(UploadNotesController controller, Path file) {
>>>>>>> main
        choose.setEnabled(false);
        preview.setText("");
        status.setText("Generating questions...");
        new SwingWorker<List<Flashcard>, Void>() {
            @Override
            protected List<Flashcard> doInBackground() throws Exception {
<<<<<<< HEAD
                return questions.execute(file);
=======
                return controller.generate(file);
>>>>>>> main
            }

            @Override
            protected void done() {
                try {
                    List<Flashcard> cards = get();
                    if (cards.isEmpty() || !isDisplayable()) {
                        status.setText("No questions available to review.");
                        return;
                    }
                    status.setText("Choose questions to include in your study set.");
                    List<Flashcard> selected = reviewQuestions(cards);
                    if (selected.isEmpty()) {
                        status.setText("Import cancelled. No study set was created.");
                        return;
                    }
                    String filename = file.getFileName().toString();
                    String title = filename.substring(0, filename.length() - 4).strip();
                    onGenerated.accept(title.isEmpty() ? "Uploaded notes" : title, selected);
                    StringBuilder display = new StringBuilder();
                    for (int i = 0; i < selected.size(); i++) {
                        display.append(i + 1).append(". ").append(selected.get(i).getQuestion()).append("\n\n");
                    }
                    preview.setText(display.toString());
                    preview.setCaretPosition(0);
                    status.setText("Selected " + selected.size() + " questions from " + filename);
                } catch (ExecutionException e) {
                    status.setText(e.getCause().getMessage());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    status.setText("Reading interrupted. Choose the file again.");
                } finally {
                    choose.setEnabled(true);
                }
            }
        }.execute();
    }
}
