package eus.ehu.adsi.wordle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class EI_PasahitzaBerreskuratu extends JFrame {

    private final Jokoa jokoa;
    private final EI_Hasiera eiHasiera;
    private final EI_Identifikatu eiIdentifikatu;

    private final JTextField postaEremua = new JTextField(18);
    private final JTextField kodeaEremua = new JTextField(18);
    private final JPasswordField passBerriaEremua = new JPasswordField(18);
    private final JPasswordField errepikatuEremua = new JPasswordField(18);

    private final JPanel postaPanela;
    private final JPanel kodeaPanela;
    private String unekoPosta = "";

    public EI_PasahitzaBerreskuratu(Jokoa jokoa, EI_Hasiera eiHasiera, EI_Identifikatu eiIdentifikatu) {
        this.jokoa = jokoa;
        this.eiHasiera = eiHasiera;
        this.eiIdentifikatu = eiIdentifikatu;

        setTitle("WORDLE - Pasahitza Berreskuratu");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setResizable(false);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                itzuli();
            }
        });

        postaPanela = sortuPostaPanela();
        kodeaPanela = sortuKodeaPanela();
        setContentPane(postaPanela);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel sortuPostaPanela() {
        JPanel panel = new JPanel(new BorderLayout(10, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel izenburua = new JLabel("PASAHITZA BERRESKURATU", SwingConstants.CENTER);
        izenburua.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));

        JPanel erdian = new JPanel(new GridLayout(1, 2, 8, 8));
        erdian.add(new JLabel("Posta elektronikoa:"));
        erdian.add(postaEremua);

        JPanel botoiak = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton bidaliBotoia = new JButton("Bidali berreskuratze kodea");
        JButton itzuliBotoia = new JButton("Itzuli");

        bidaliBotoia.addActionListener(e -> eskatuKodea());
        postaEremua.addActionListener(e -> eskatuKodea());
        itzuliBotoia.addActionListener(e -> itzuli());

        botoiak.add(bidaliBotoia);
        botoiak.add(itzuliBotoia);

        panel.add(izenburua, BorderLayout.NORTH);
        panel.add(erdian, BorderLayout.CENTER);
        panel.add(botoiak, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel sortuKodeaPanela() {
        JPanel panel = new JPanel(new BorderLayout(10, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel izenburua = new JLabel("PASAHITZ BERRIA EZARRI", SwingConstants.CENTER);
        izenburua.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));

        JPanel erdian = new JPanel(new GridLayout(3, 2, 8, 8));
        erdian.add(new JLabel("Berreskuratze-kodea:"));
        erdian.add(kodeaEremua);
        erdian.add(new JLabel("Pasahitz berria:"));
        erdian.add(passBerriaEremua);
        erdian.add(new JLabel("Errepikatu pasahitza:"));
        erdian.add(errepikatuEremua);

        JPanel botoiak = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton gordeBotoia = new JButton("Gorde pasahitza");
        JButton utziBotoia = new JButton("Utzi");

        gordeBotoia.addActionListener(e -> gordePasahitza());
        errepikatuEremua.addActionListener(e -> gordePasahitza());
        utziBotoia.addActionListener(e -> itzuli());

        botoiak.add(gordeBotoia);
        botoiak.add(utziBotoia);

        panel.add(izenburua, BorderLayout.NORTH);
        panel.add(erdian, BorderLayout.CENTER);
        panel.add(botoiak, BorderLayout.SOUTH);
        return panel;
    }

    public void erakutsiBerreskuratuPantaila() {
        setContentPane(postaPanela);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void erakutsiKodeaEtaPassInprimakia() {
        setContentPane(kodeaPanela);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void erakutsiErrorea(String errorea) {
        JOptionPane.showMessageDialog(this, errorea, "Errorea", JOptionPane.ERROR_MESSAGE);
    }

    public void erakutsiArrakastaMezua(String mezua) {
        JOptionPane.showMessageDialog(this, mezua, "Arrakasta", JOptionPane.INFORMATION_MESSAGE);
    }

    private void eskatuKodea() {
        unekoPosta = postaEremua.getText().trim();
        String json = jokoa.eskatuBerreskuratzeKodea(unekoPosta);

        if (JsonLaguntzailea.booleanLortu(json, "bidalita")) {
            String kodea = jokoa.getErabiltzaileKudeatzailea().getAzkenKodea(unekoPosta);
            JOptionPane.showMessageDialog(this,
                    "Berreskuratze-kodea bidali da (" + unekoPosta + ").\nKodea: " + kodea,
                    "Kodea bidalia",
                    JOptionPane.INFORMATION_MESSAGE);
            erakutsiKodeaEtaPassInprimakia();
        } else {
            String errorea = JsonLaguntzailea.balioaLortu(json, "errorea");
            erakutsiErrorea(errorea != null ? errorea : "Ez da konturik aurkitu");
        }
    }

    private void gordePasahitza() {
        String kodea = kodeaEremua.getText();
        String passBerria = new String(passBerriaEremua.getPassword());
        String pass2 = new String(errepikatuEremua.getPassword());

        if (!passBerria.equals(pass2)) {
            erakutsiErrorea("Pasahitzak ez datoz bat");
            passBerriaEremua.setText("");
            errepikatuEremua.setText("");
            return;
        }

        String json = jokoa.berrezarriPasahitza(unekoPosta, kodea, passBerria);
        if (JsonLaguntzailea.booleanLortu(json, "arrakasta")) {
            erakutsiArrakastaMezua("Pasahitza berrezarri da");
            garbitu();
            dispose();
            eiIdentifikatu.erakutsiIdentifikatuPantaila();
        } else {
            String errorea = JsonLaguntzailea.balioaLortu(json, "errorea");
            erakutsiErrorea(errorea != null ? errorea : "Ezin izan da pasahitza berrezarri");
            passBerriaEremua.setText("");
            errepikatuEremua.setText("");
        }
    }

    private void itzuli() {
        garbitu();
        dispose();
        eiHasiera.erakutsiHasieraPantaila();
    }

    private void garbitu() {
        unekoPosta = "";
        postaEremua.setText("");
        kodeaEremua.setText("");
        passBerriaEremua.setText("");
        errepikatuEremua.setText("");
    }
}
