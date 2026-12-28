package eus.ehu.adsi.wordle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Map;

/**
 * EK-02: Identifikazio-pantaila (<<boundary>>).
 */
public class EI_Identifikatu extends JFrame {

    private final Jokoa jokoa;
    private final EI_Hasiera eiHasiera;

    private JTextField izenaEremua;
    private JPasswordField pasahitzaEremua;

    public EI_Identifikatu(Jokoa jokoa, EI_Hasiera eiHasiera) {
        this.jokoa = jokoa;
        this.eiHasiera = eiHasiera;

        setTitle("WORDLE - Identifikatu");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setResizable(false);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                itzuliHasierara();
            }
        });

        JPanel edukia = new JPanel(new BorderLayout(10, 12));
        edukia.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        JLabel izenburua = new JLabel("IDENTIFIKAZIOA", SwingConstants.CENTER);
        izenburua.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));

        JPanel formularioa = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        izenaEremua = new JTextField(18);
        pasahitzaEremua = new JPasswordField(18);

        gbc.gridy = 0;
        gbc.gridx = 0;
        formularioa.add(new JLabel("Erabiltzaile-izena:"), gbc);
        gbc.gridx = 1;
        formularioa.add(izenaEremua, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0;
        formularioa.add(new JLabel("Pasahitza:"), gbc);
        gbc.gridx = 1;
        formularioa.add(pasahitzaEremua, gbc);

        JPanel botoiak = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        JButton identifikatuBotoia = new JButton("Identifikatu");
        JButton utziBotoia = new JButton("Utzi");

        identifikatuBotoia.addActionListener(e -> identifikatu());
        pasahitzaEremua.addActionListener(e -> identifikatu());
        utziBotoia.addActionListener(e -> itzuliHasierara());

        botoiak.add(identifikatuBotoia);
        botoiak.add(utziBotoia);

        edukia.add(izenburua, BorderLayout.NORTH);
        edukia.add(formularioa, BorderLayout.CENTER);
        edukia.add(botoiak, BorderLayout.SOUTH);

        setContentPane(edukia);
        pack();
        setLocationRelativeTo(null);
    }

    public void erakutsiIdentifikatuPantaila() {
        setLocationRelativeTo(null);
        setVisible(true);
        izenaEremua.requestFocusInWindow();
    }

    public void erakutsiErrorea(String errorea) {
        JOptionPane.showMessageDialog(this, errorea, "Errorea", JOptionPane.ERROR_MESSAGE);
    }

    private void identifikatu() {
        String izena = izenaEremua.getText();
        String pass = new String(pasahitzaEremua.getPassword());

        String json = jokoa.identifikatu(izena, pass);
        Map<String, Object> erantzuna = JsonLaguntzailea.objektuaParseatu(json);

        if (JsonLaguntzailea.getBoolean(erantzuna, "arrakasta")) {
            boolean adminDa = JsonLaguntzailea.getBoolean(erantzuna, "administratzailea_da");
            izenaEremua.setText("");
            pasahitzaEremua.setText("");
            dispose();
            jokoa.hasieratuSaioa(izena.trim(), adminDa);
        } else {
            String errorea = JsonLaguntzailea.getString(erantzuna, "errorea");
            erakutsiErrorea(errorea != null ? errorea : "Kredentzial okerrak");
            pasahitzaEremua.setText("");
            erakutsiIdentifikatuPantaila();
        }
    }

    private void itzuliHasierara() {
        izenaEremua.setText("");
        pasahitzaEremua.setText("");
        dispose();
        eiHasiera.erakutsiHasieraPantaila();
    }
}
