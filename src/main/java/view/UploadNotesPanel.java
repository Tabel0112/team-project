package view;

import interface_adapter.upload_notes.UploadNotesController;
import interface_adapter.upload_notes.UploadNotesViewModel;
import interface_adapter.upload_notes.UploadNotesState;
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
    private Path pendingFile;
    private final JButton choose = new JButton("Generate questions from PDF");
    private final JLabel status = new JLabel(" ");
    private final JTextArea preview = new JTextArea();


    private final BiConsumer<String, List<UploadNotesState.Card>> onGenerated;

    /**
     * Builds the panel.
     *
     * @param controller  generates flashcards from the chosen PDF
     * @param model       the view model for the upload notes use case
     * @param onGenerated receives the study set title and the flashcards the user picked
     */
    public UploadNotesPanel(UploadNotesController controller, UploadNotesViewModel model,
                            BiConsumer<String, List<UploadNotesState.Card>> onGenerated) {
        super(new BorderLayout(0, 14));
        setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));
        this.onGenerated = onGenerated;
        model.addPropertyChangeListener(event -> showResult(pendingFile, model.getState()));
        JPanel controls = new JPanel(new BorderLayout(12, 8));
        controls.add(StudyStyle.heading("Import Study Notes", 22), BorderLayout.NORTH);
        controls.add(new JLabel("PDF with selectable text, up to " + controller.maxFileSizeMib() + " MiB"));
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
                read(controller, chooser.getSelectedFile().toPath());
            }
        });
    }

    private List<UploadNotesState.Card> reviewQuestions(List<UploadNotesState.Card> cards) {
        JPanel questions = new JPanel();
        questions.setLayout(new BoxLayout(questions, BoxLayout.Y_AXIS));
        List<JCheckBox> choices = new ArrayList<>();
        JButton create = new JButton("Create study set");
        create.setEnabled(false);
        for (UploadNotesState.Card card : cards) {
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

        List<UploadNotesState.Card> selected = new ArrayList<>();
        if (pane.getValue() == create) {
            for (int i = 0; i < choices.size(); i++) {
                if (choices.get(i).isSelected()) {
                    selected.add(cards.get(i));
                }
            }
        }
        return selected;
    }

    private void read(UploadNotesController controller, Path file) {
        if (pendingFile != null) {
            return;
        }
        pendingFile = file;
        choose.setEnabled(false);
        preview.setText("");
        status.setText("Generating questions with Gemini...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                controller.generate(file);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                } catch (ExecutionException e) {
                    showResult(file, UploadNotesState.failed(e.getCause().getMessage()));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    showResult(file, UploadNotesState.failed("Reading interrupted. Choose the file again."));
                }
            }
        }.execute();
    }

    private void showResult(Path file, UploadNotesState state) {
        try {
            if (state.hasFailed()) {
                status.setText(state.getError());
                return;
            }
            List<UploadNotesState.Card> cards = state.getCards();
            if (cards.isEmpty() || !isDisplayable()) {
                status.setText("No questions available to review.");
                return;
            }
            status.setText("Choose questions to include in your study set.");
            List<UploadNotesState.Card> selected = reviewQuestions(cards);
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
        } finally {
            pendingFile = null;
            choose.setEnabled(true);
        }
    }
}
