package eus.ehu.adsi.wordle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Map;

/**
 * EK-03: Pasahitza berreskuratzeko pantaila (<<boundary>>).
 */
public class EI_PasahitzaBerreskuratu extends JFrame {

    private static final String POSTA_KARTA = "POSTA";
    private static final String KODEA_KARTA = "KODEA";

    private final Jokoa jokoa;
    private final EI_Hasiera eiHasiera;
    private final EI_Identifikatu eiIdentifikatu;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel txartelPanela = new JPanel(cardLayout);

    private JTextField postaEremua;
    private JTextField kodeaEremua;
    private JPasswordField passBerriaEremua;
    private JPasswordField errepikatuPassEremua;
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
                itzuliHasierara();
            }
        });

        JPanel edukia = new JPanel(new BorderLayout(10, 12));
        edukia.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        JLabel izenburua = new JLabel("PASAHITZA BERRESKURATU", SwingConstants.CENTER);
        izenburua.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));

        txartelPanela.add(sortuPostaPanela(), POSTA_KARTA);
        txartelPanela.add(sortuKodeaPanela(), KODEA_KARTA);

        edukia.add(izenburua, BorderLayout.NORTH);
        edukia.add(txartelPanela, BorderLayout.CENTER);

        setContentPane(edukia);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel sortuPostaPanela() {
        JPanel panel = new JPanel(new BorderLayout(10, 12));

        JPanel erdian = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        postaEremua = new JTextField(22);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        erdian.add(new JLabel("Sartu zure kontuari lotutako posta elektronikoa:"), gbc);

        gbc.gridy = 1;
        gbc.gridwidth = 1;
        erdian.add(new JLabel("Posta elektronikoa:"), gbc);
        gbc.gridx = 1;
        erdian.add(postaEremua, gbc);

        JPanel botoiak = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        JButton bidaliBotoia = new JButton("Bidali berreskuratze kodea");
        JButton itzuliBotoia = new JButton("Itzuli");

        bidaliBotoia.addActionListener(e -> eskatuKodea());
        postaEremua.addActionListener(e -> eskatuKodea());
        itzuliBotoia.addActionListener(e -> itzuliHasierara());

        botoiak.add(bidaliBotoia);
        botoiak.add(itzuliBotoia);

        panel.add(erdian, BorderLayout.CENTER);
        panel.add(botoiak, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel sortuKodeaPanela() {
        JPanel panel = new JPanel(new BorderLayout(10, 12));

        JPanel erdian = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        kodeaEremua = new JTextField(18);
        passBerriaEremua = new JPasswordField(18);
        errepikatuPassEremua = new JPasswordField(18);

        gbc.gridy = 0;
        gbc.gridx = 0;
        erdian.add(new JLabel("Berreskuratze-kodea:"), gbc);
        gbc.gridx = 1;
        erdian.add(kodeaEremua, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0;
        erdian.add(new JLabel("Pasahitz berria:"), gbc);
        gbc.gridx = 1;
        erdian.add(passBerriaEremua, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        erdian.add(new JLabel("Errepikatu pasahitza:"), gbc);
        gbc.gridx = 1;
        erdian.add(errepikatuPassEremua, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JLabel baldintza = new JLabel(
                "<html><small>Gutxienez 8 karaktere, letra larri 1, xehe 1 eta zenbaki 1.</small></html>");
        baldintza.setForeground(new Color(90, 90, 90));
        erdian.add(baldintza, gbc);

        JPanel botoiak = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        JButton gordeBotoia = new JButton("Gorde pasahitza");
        JButton utziBotoia = new JButton("Utzi");

        gordeBotoia.addActionListener(e -> gordePasahitza());
        errepikatuPassEremua.addActionListener(e -> gordePasahitza());
        utziBotoia.addActionListener(e -> itzuliHasierara());

        botoiak.add(gordeBotoia);
        botoiak.add(utziBotoia);

        panel.add(erdian, BorderLayout.CENTER);
        panel.add(botoiak, BorderLayout.SOUTH);
        return panel;
    }

    public void erakutsiBerreskuratuPantaila() {
        cardLayout.show(txartelPanela, POSTA_KARTA);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
        postaEremua.requestFocusInWindow();
    }

    public void erakutsiKodeaEtaPassInprimakia() {
        cardLayout.show(txartelPanela, KODEA_KARTA);
        pack();
        setLocationRelativeTo(null);
        setVisible(true);
        kodeaEremua.requestFocusInWindow();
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
        Map<String, Object> erantzuna = JsonLaguntzailea.objektuaParseatu(json);

        if (JsonLaguntzailea.getBoolean(erantzuna, "bidalita")) {
            String kodea = jokoa.getErabiltzaileKudeatzailea().getAzkenKodea(unekoPosta);
            JOptionPane.showMessageDialog(this,
                    "Berreskuratze-kodea bidali da (" + unekoPosta + ").\n"
                            + "Zure kodea hau da: " + kodea,
                    "Posta bidalia",
                    JOptionPane.INFORMATION_MESSAGE);
            erakutsiKodeaEtaPassInprimakia();
        } else {
            String errorea = JsonLaguntzailea.getString(erantzuna, "errorea");
            erakutsiErrorea(errorea != null ? errorea : "Ez da datu horrekin bat datorren konturik aurkitu");
            erakutsiBerreskuratuPantaila();
        }
    }

    private void gordePasahitza() {
        String kodea = kodeaEremua.getText();
        String passBerria = new String(passBerriaEremua.getPassword());
        String pass2 = new String(errepikatuPassEremua.getPassword());

        if (!passBerria.equals(pass2)) {
            erakutsiErrorea("Pasahitzak ez datoz bat");
            passBerriaEremua.setText("");
            errepikatuPassEremua.setText("");
            return;
        }

        String json = jokoa.berrezarriPasahitza(unekoPosta, kodea, passBerria);
        Map<String, Object> erantzuna = JsonLaguntzailea.objektuaParseatu(json);

        if (JsonLaguntzailea.getBoolean(erantzuna, "arrakasta")) {
            erakutsiArrakastaMezua("Pasahitza berrezarri da");
            garbituEremuak();
            dispose();
            eiIdentifikatu.erakutsiIdentifikatuPantaila();
        } else {
            String errorea = JsonLaguntzailea.getString(erantzuna, "errorea");
            erakutsiErrorea(errorea != null ? errorea : "Ezin izan da pasahitza berrezarri");
            passBerriaEremua.setText("");
            errepikatuPassEremua.setText("");
        }
    }

    private void itzuliHasierara() {
        garbituEremuak();
        dispose();
        eiHasiera.erakutsiHasieraPantaila();
    }

    private void garbituEremuak() {
        unekoPosta = "";
        postaEremua.setText("");
        kodeaEremua.setText("");
        passBerriaEremua.setText("");
        errepikatuPassEremua.setText("");
    }
}
