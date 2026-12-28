package eus.ehu.adsi.wordle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Map;

/**
 * EK-01: Erabiltzaileen erregistro-pantaila (<<boundary>>).
 */
public class EI_Erregistratu extends JFrame {

    private final Jokoa jokoa;
    private final EI_Hasiera eiHasiera;

    private JTextField postaEremua;
    private JTextField izenaEremua;
    private JPasswordField pasahitzaEremua;
    private JPasswordField errepikatuEremua;

    public EI_Erregistratu(Jokoa jokoa, EI_Hasiera eiHasiera) {
        this.jokoa = jokoa;
        this.eiHasiera = eiHasiera;

        setTitle("WORDLE - Erregistratu");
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

        JLabel izenburua = new JLabel("ERABILTZAILE ERREGISTROA", SwingConstants.CENTER);
        izenburua.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));

        JPanel formularioa = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        postaEremua = new JTextField(20);
        izenaEremua = new JTextField(20);
        pasahitzaEremua = new JPasswordField(20);
        errepikatuEremua = new JPasswordField(20);

        errenkadaGehitu(formularioa, gbc, 0, "Posta elektronikoa:", postaEremua);
        errenkadaGehitu(formularioa, gbc, 1, "Erabiltzaile-izena:", izenaEremua);
        errenkadaGehitu(formularioa, gbc, 2, "Pasahitza:", pasahitzaEremua);
        errenkadaGehitu(formularioa, gbc, 3, "Errepikatu pasahitza:", errepikatuEremua);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        JLabel baldintza = new JLabel(
                "<html><small>Gutxienez 8 karaktere, letra larri 1, xehe 1 eta zenbaki 1.</small></html>");
        baldintza.setForeground(new Color(90, 90, 90));
        formularioa.add(baldintza, gbc);

        JPanel botoiak = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        JButton sortuBotoia = new JButton("Kontua sortu");
        JButton utziBotoia = new JButton("Utzi");

        sortuBotoia.addActionListener(e -> kontuaSortu());
        errepikatuEremua.addActionListener(e -> kontuaSortu());
        utziBotoia.addActionListener(e -> itzuliHasierara());

        botoiak.add(sortuBotoia);
        botoiak.add(utziBotoia);

        edukia.add(izenburua, BorderLayout.NORTH);
        edukia.add(formularioa, BorderLayout.CENTER);
        edukia.add(botoiak, BorderLayout.SOUTH);

        setContentPane(edukia);
        pack();
        setLocationRelativeTo(null);
    }

    public void erakutsiErregistroPantaila() {
        setLocationRelativeTo(null);
        setVisible(true);
        izenaEremua.requestFocusInWindow();
    }

    public void erakutsiErrorea(String errorea) {
        JOptionPane.showMessageDialog(this, errorea, "Errorea", JOptionPane.ERROR_MESSAGE);
    }

    private void kontuaSortu() {
        String posta = postaEremua.getText();
        String izena = izenaEremua.getText();
        String pass = new String(pasahitzaEremua.getPassword());
        String pass2 = new String(errepikatuEremua.getPassword());

        if (!pass.equals(pass2)) {
            erakutsiErrorea("Pasahitzak ez datoz bat");
            pasahitzaEremua.setText("");
            errepikatuEremua.setText("");
            erakutsiErregistroPantaila();
            return;
        }

        String json = jokoa.erregistratu(posta, izena, pass);
        Map<String, Object> erantzuna = JsonLaguntzailea.objektuaParseatu(json);

        if (JsonLaguntzailea.getBoolean(erantzuna, "arrakasta")) {
            garbituEremuak();
            dispose();
            jokoa.hasieratuSaioa(izena.trim(), JsonLaguntzailea.getBoolean(erantzuna, "administratzailea_da"));
        } else {
            String errorea = JsonLaguntzailea.getString(erantzuna, "errorea");
            erakutsiErrorea(errorea != null ? errorea : "Ezin izan da erregistroa burutu");
            pasahitzaEremua.setText("");
            errepikatuEremua.setText("");
            erakutsiErregistroPantaila();
        }
    }

    private void itzuliHasierara() {
        garbituEremuak();
        dispose();
        eiHasiera.erakutsiHasieraPantaila();
    }

    private void garbituEremuak() {
        postaEremua.setText("");
        izenaEremua.setText("");
        pasahitzaEremua.setText("");
        errepikatuEremua.setText("");
    }

    private static void errenkadaGehitu(JPanel panel, GridBagConstraints gbc,
                                        int row, String etiketa, JComponent eremua) {
        gbc.gridwidth = 1;
        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.weightx = 0;
        panel.add(new JLabel(etiketa), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(eremua, gbc);
    }
}
