package eus.ehu.adsi.wordle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Map;

/**
 * EK-04: Pasahitza aldatzeko pantaila (<<boundary>>).
 */
public class EI_PasahitzaAldatu extends JFrame {

    private final Jokoa jokoa;

    private final JPasswordField passBerriaEremua;
    private final JPasswordField errepikatuEremua;

    public EI_PasahitzaAldatu(Jokoa jokoa) {
        this.jokoa = jokoa;

        setTitle("WORDLE - Pasahitza Aldatu");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setResizable(false);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                itzuli();
            }
        });

        JPanel edukia = new JPanel(new BorderLayout(10, 12));
        edukia.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        JLabel izenburua = new JLabel("PASAHITZA ALDATU", SwingConstants.CENTER);
        izenburua.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));

        JPanel formularioa = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        passBerriaEremua = new JPasswordField(18);
        errepikatuEremua = new JPasswordField(18);

        gbc.gridy = 0;
        gbc.gridx = 0;
        formularioa.add(new JLabel("Pasahitz berria:"), gbc);
        gbc.gridx = 1;
        formularioa.add(passBerriaEremua, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0;
        formularioa.add(new JLabel("Errepikatu pasahitza:"), gbc);
        gbc.gridx = 1;
        formularioa.add(errepikatuEremua, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JLabel baldintza = new JLabel(
                "<html><small>Gutxienez 8 karaktere, letra larri 1, xehe 1 eta zenbaki 1.</small></html>");
        baldintza.setForeground(new Color(90, 90, 90));
        formularioa.add(baldintza, gbc);

        JPanel botoiak = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        JButton aldatuBotoia = new JButton("Pasahitza aldatu");
        JButton utziBotoia = new JButton("Utzi");

        aldatuBotoia.addActionListener(e -> aldatuPasahitza());
        errepikatuEremua.addActionListener(e -> aldatuPasahitza());
        utziBotoia.addActionListener(e -> itzuli());

        botoiak.add(aldatuBotoia);
        botoiak.add(utziBotoia);

        edukia.add(izenburua, BorderLayout.NORTH);
        edukia.add(formularioa, BorderLayout.CENTER);
        edukia.add(botoiak, BorderLayout.SOUTH);

        setContentPane(edukia);
        pack();
        setLocationRelativeTo(null);
    }

    public void erakutsiPasahitzaAldatuPantaila() {
        setLocationRelativeTo(null);
        setVisible(true);
        passBerriaEremua.requestFocusInWindow();
    }

    public void erakutsiErrorea(String errorea) {
        JOptionPane.showMessageDialog(this, errorea, "Errorea", JOptionPane.ERROR_MESSAGE);
    }

    public void erakutsiArrakastaMezua(String mezua) {
        JOptionPane.showMessageDialog(this, mezua, "Arrakasta", JOptionPane.INFORMATION_MESSAGE);
    }

    private void aldatuPasahitza() {
        String passBerria = new String(passBerriaEremua.getPassword());
        String pass2 = new String(errepikatuEremua.getPassword());

        if (!passBerria.equals(pass2)) {
            erakutsiErrorea("Pasahitzak ez datoz bat");
            passBerriaEremua.setText("");
            errepikatuEremua.setText("");
            erakutsiPasahitzaAldatuPantaila();
            return;
        }

        String json = jokoa.aldatuPasahitza(jokoa.getUnekoErabiltzailea(), passBerria);
        Map<String, Object> erantzuna = JsonLaguntzailea.objektuaParseatu(json);

        if (JsonLaguntzailea.getBoolean(erantzuna, "arrakasta")) {
            erakutsiArrakastaMezua("Pasahitza ondo aldatu da");
            garbituEremuak();
            dispose();
            jokoa.itzuliProfilera();
        } else {
            String errorea = JsonLaguntzailea.getString(erantzuna, "errorea");
            erakutsiErrorea(errorea != null ? errorea : "Pasahitzak ez ditu segurtasun-baldintzak betetzen");
            passBerriaEremua.setText("");
            errepikatuEremua.setText("");
            erakutsiPasahitzaAldatuPantaila();
        }
    }

    private void itzuli() {
        garbituEremuak();
        dispose();
        jokoa.itzuliProfilera();
    }

    private void garbituEremuak() {
        passBerriaEremua.setText("");
        errepikatuEremua.setText("");
    }
}
