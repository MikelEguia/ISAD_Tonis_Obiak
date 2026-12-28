package eus.ehu.adsi.wordle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class EI_PasahitzaAldatu extends JFrame {

    private final Jokoa jokoa;

    private final JPasswordField passBerriaEremua = new JPasswordField(16);
    private final JPasswordField errepikatuEremua = new JPasswordField(16);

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
        edukia.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel izenburua = new JLabel("PASAHITZA ALDATU", SwingConstants.CENTER);
        izenburua.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));

        JPanel formularioa = new JPanel(new GridLayout(3, 2, 8, 8));
        formularioa.add(new JLabel("Pasahitz berria:"));
        formularioa.add(passBerriaEremua);
        formularioa.add(new JLabel("Errepikatu pasahitza:"));
        formularioa.add(errepikatuEremua);
        formularioa.add(new JLabel("Baldintzak:"));
        formularioa.add(new JLabel("<html><small>8+ karaktere, larri, xehe, zenbaki</small></html>"));

        JPanel botoiak = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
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
            return;
        }

        String json = jokoa.aldatuPasahitza(jokoa.getUnekoErabiltzailea(), passBerria);
        if (JsonLaguntzailea.booleanLortu(json, "arrakasta")) {
            erakutsiArrakastaMezua("Pasahitza ondo aldatu da");
            garbitu();
            dispose();
            jokoa.itzuliProfilera();
        } else {
            String errorea = JsonLaguntzailea.balioaLortu(json, "errorea");
            erakutsiErrorea(errorea != null ? errorea : "Pasahitzak ez ditu baldintzak betetzen");
            passBerriaEremua.setText("");
            errepikatuEremua.setText("");
        }
    }

    private void itzuli() {
        garbitu();
        dispose();
        jokoa.itzuliProfilera();
    }

    private void garbitu() {
        passBerriaEremua.setText("");
        errepikatuEremua.setText("");
    }
}
