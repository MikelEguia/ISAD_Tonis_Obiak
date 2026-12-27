package eus.ehu.adsi.wordle;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.AbstractDocument;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Jolasteko pantaila (dokumentazioko 21. irudia). Jolastu erabilpen kasua.
 */
public class WordleFrame extends JFrame {

    private static final Color BERDEA = new Color(106, 170, 100);
    private static final Color HORIA = new Color(201, 180, 88);
    private static final Color GRISA = new Color(120, 124, 126);

    private final Game game;
    private final Runnable itzuliEkintza;
    private final int hitzarenLuzera;
    private final int gehienezkoSaiakerak;

    private final JLabel[][] cells;
    private JTextField input;
    private JButton tryButton;
    private JLabel message;
    private JLabel saiakeraEtiketa;

    public WordleFrame(Game game) {
        this(game, () -> System.exit(0));
    }

    /**
     * @param game          jokatu beharreko partida (joko modua barne)
     * @param itzuliEkintza 'Itzuli' sakatzean edo leihoa ixtean exekutatzen dena
     *                      (normalean joko moduen pantaila berriro erakustea)
     */
    public WordleFrame(Game game, Runnable itzuliEkintza) {
        this.game = game;
        this.itzuliEkintza = itzuliEkintza;
        this.hitzarenLuzera = game.jokoModua().hitzarenLuzera();
        this.gehienezkoSaiakerak = game.jokoModua().gehienezkoSaiakerak();
        this.cells = new JLabel[gehienezkoSaiakerak][hitzarenLuzera];

        setTitle("WORDLE - Modu " + game.jokoModua().izena());
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                WordleFrame.this.itzuliEkintza.run();
            }
        });

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        content.add(createHeader(), BorderLayout.NORTH);
        // Taula bere tamaina naturalean zentratzen da (laukiak karratu mantentzeko).
        JPanel taulaZentratua = new JPanel(new GridBagLayout());
        taulaZentratua.add(createBoard());
        content.add(taulaZentratua, BorderLayout.CENTER);
        content.add(createControls(), BorderLayout.SOUTH);

        setContentPane(content);
        pack();
        setLocationRelativeTo(null);
    }

    private JComponent createHeader() {
        JPanel goiburua = new JPanel();
        goiburua.setLayout(new BoxLayout(goiburua, BoxLayout.Y_AXIS));

        JLabel title = new JLabel(
                "MODU " + game.jokoModua().izena().toUpperCase(Locale.ROOT),
                SwingConstants.CENTER);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        goiburua.add(title);

        JPanel informazioa = new JPanel(new BorderLayout());
        JLabel data = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd")));
        saiakeraEtiketa = new JLabel();
        saiakeraEtiketaEguneratu();
        informazioa.add(data, BorderLayout.WEST);
        informazioa.add(saiakeraEtiketa, BorderLayout.EAST);
        goiburua.add(informazioa);

        if (game.jokoModua() == JokoModua.ALDERANTZIZKOA) {
            goiburua.add(Box.createVerticalStrut(8));
            goiburua.add(pistaPanelaSortu());
        }

        return goiburua;
    }

    /**
     * Alderantzizko modua: ausazko hitza eta asmatu beharreko hitzaren koloreak
     * erakusten dira (Jolastu EKaren 1. urratsa).
     */
    private JPanel pistaPanelaSortu() {
        JPanel pista = new JPanel(new GridLayout(2, 2, 5, 5));
        pista.setBorder(BorderFactory.createTitledBorder("Pista"));

        pista.add(new JLabel("Ausazko hitza:"));
        pista.add(laukiErrenkadaSortu(game.pistaHitza(), null));
        pista.add(new JLabel("Asmatu beharrekoaren koloreak:"));
        pista.add(laukiErrenkadaSortu(null, game.pistaKoloreak()));

        return pista;
    }

    private JPanel laukiErrenkadaSortu(String hitza, List<LetterResult> koloreak) {
        JPanel errenkada = new JPanel(new GridLayout(1, hitzarenLuzera, 3, 3));
        for (int i = 0; i < hitzarenLuzera; i++) {
            JLabel laukia = new JLabel(
                    hitza == null ? "" : String.valueOf(hitza.charAt(i)),
                    SwingConstants.CENTER);
            laukia.setPreferredSize(new Dimension(30, 30));
            laukia.setOpaque(true);
            laukia.setBackground(Color.WHITE);
            laukia.setBorder(new LineBorder(Color.GRAY, 1));
            laukia.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
            if (koloreak != null) {
                laukiaMargotu(laukia, koloreak.get(i));
            }
            errenkada.add(laukia);
        }
        return errenkada;
    }

    private JPanel createBoard() {
        JPanel board = new JPanel(
                new GridLayout(gehienezkoSaiakerak, hitzarenLuzera, 5, 5));

        Font font = new Font(Font.SANS_SERIF, Font.BOLD, 24);

        for (int row = 0; row < gehienezkoSaiakerak; row++) {
            for (int column = 0; column < hitzarenLuzera; column++) {
                JLabel cell = new JLabel("", SwingConstants.CENTER);
                cell.setPreferredSize(new Dimension(55, 55));
                cell.setOpaque(true);
                cell.setBackground(Color.WHITE);
                cell.setBorder(new LineBorder(Color.GRAY, 1));
                cell.setFont(font);

                cells[row][column] = cell;
                board.add(cell);
            }
        }

        return board;
    }

    private JPanel createControls() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JPanel inputPanel = new JPanel(new FlowLayout());

        input = new JTextField(hitzarenLuzera + 1);
        ((AbstractDocument) input.getDocument()).setDocumentFilter(new WordFilter(hitzarenLuzera));

        tryButton = new JButton("Bidali");

        inputPanel.add(input);
        inputPanel.add(tryButton);

        message = new JLabel(initialMessage());
        message.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton itzuliBotoia = new JButton("Itzuli");
        itzuliBotoia.setAlignmentX(Component.CENTER_ALIGNMENT);

        tryButton.addActionListener(e -> submitWord());
        input.addActionListener(e -> submitWord());
        itzuliBotoia.addActionListener(e -> dispose());

        panel.add(inputPanel);
        panel.add(message);
        panel.add(Box.createVerticalStrut(8));
        panel.add(itzuliBotoia);

        return panel;
    }

    private void submitWord() {
        try {
            Attempt attempt = game.tryWord(input.getText());
            int row = game.getAttempts().size() - 1;
            paintAttempt(row, attempt);
            saiakeraEtiketaEguneratu();

            input.setText("");

            if (game.isFinished()) {
                finishGame();
            } else {
                message.setText(game.getRemainingAttempts() + " saiakera geratzen zaizkizu.");
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            message.setText(e.getMessage());
        }

        input.requestFocusInWindow();
    }

    private void paintAttempt(int row, Attempt attempt) {
        for (int column = 0; column < hitzarenLuzera; column++) {
            JLabel cell = cells[row][column];
            cell.setText(String.valueOf(attempt.getWord().charAt(column)));
            laukiaMargotu(cell, attempt.getResults().get(column));
        }
    }

    private static void laukiaMargotu(JLabel laukia, LetterResult emaitza) {
        if (emaitza == LetterResult.CORRECT) {
            laukia.setBackground(BERDEA);
        } else if (emaitza == LetterResult.PRESENT) {
            laukia.setBackground(HORIA);
        } else {
            laukia.setBackground(GRISA);
        }
        laukia.setForeground(Color.WHITE);
    }

    private void saiakeraEtiketaEguneratu() {
        saiakeraEtiketa.setText("Saiakerak: " + game.getAttempts().size() + "/" + gehienezkoSaiakerak);
    }

    private void finishGame() {
        input.setEnabled(false);
        tryButton.setEnabled(false);

        if (game.hasWon()) {
            message.setText("Zorionak! " + game.getAttempts().size() + " saiakeratan asmatu duzu.");
        } else {
            message.setText("Huts egin duzu. Hitza " + game.getTargetWord() + " zen.");
        }
    }

    private String initialMessage() {
        return "Idatzi " + hitzarenLuzera + " letrako hitz bat.";
    }

    private static class WordFilter extends DocumentFilter {

        private final int gehienezkoLuzera;

        WordFilter(int gehienezkoLuzera) {
            this.gehienezkoLuzera = gehienezkoLuzera;
        }

        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                throws BadLocationException {
            replace(fb, offset, 0, string, attr);
        }

        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                throws BadLocationException {
            String normalized = text == null ? "" : text.toUpperCase(Locale.ROOT);
            String current = fb.getDocument().getText(0, fb.getDocument().getLength());
            int newLength = current.length() - length + normalized.length();

            if (newLength <= gehienezkoLuzera && normalized.matches("[A-ZÑ]*")) {
                fb.replace(offset, length, normalized, attrs);
            }
        }
    }
}
