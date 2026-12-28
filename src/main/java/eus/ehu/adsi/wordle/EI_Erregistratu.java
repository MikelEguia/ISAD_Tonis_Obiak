package eus.ehu.adsi.wordle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class EI_Erregistratu extends JFrame {

    private final Jokoa jokoa;
    private final EI_Hasiera eiHasiera;

    private final JTextField postaEremua = new JTextField(18);
    private final JTextField izenaEremua = new JTextField(18);
    private final JPasswordField passEremua = new JPasswordField(18);
    private final JPasswordField errepikatuEremua = new JPasswordField(18);

    public EI_Erregistratu(Jokoa jokoa, EI_Hasiera eiHasiera) {
        this.jokoa = jokoa;
        this.eiHasiera = eiHasiera;

        setTitle("WORDLE - Erregistratu");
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

        JLabel izenburua = new JLabel("ERABILTZAILE ERREGISTROA", SwingConstants.CENTER);
        izenburua.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));

        JPanel formularioa = new JPanel(new GridLayout(5, 2, 8, 8));
        formularioa.add(new JLabel("Posta elektronikoa:"));
        formularioa.add(postaEremua);
        formularioa.add(new JLabel("Erabiltzaile-izena:"));
        formularioa.add(izenaEremua);
        formularioa.add(new JLabel("Pasahitza:"));
        formularioa.add(passEremua);
        formularioa.add(new JLabel("Errepikatu pasahitza:"));
        formularioa.add(errepikatuEremua);
        formularioa.add(new JLabel("Baldintzak:"));
        formularioa.add(new JLabel("<html><small>8+ karaktere, larri, xehe, zenbaki</small></html>"));

        JPanel botoiak = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton sortuBotoia = new JButton("Kontua sortu");
        JButton utziBotoia = new JButton("Utzi");

        sortuBotoia.addActionListener(e -> kontuaSortu());
        errepikatuEremua.addActionListener(e -> kontuaSortu());
        utziBotoia.addActionListener(e -> itzuli());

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
    }

    public void erakutsiErrorea(String errorea) {
        JOptionPane.showMessageDialog(this, errorea, "Errorea", JOptionPane.ERROR_MESSAGE);
    }

    private void kontuaSortu() {
        String posta = postaEremua.getText();
        String izena = izenaEremua.getText();
        String pass = new String(passEremua.getPassword());
        String pass2 = new String(errepikatuEremua.getPassword());

        if (!pass.equals(pass2)) {
            erakutsiErrorea("Pasahitzak ez datoz bat");
            passEremua.setText("");
            errepikatuEremua.setText("");
            return;
        }

        String json = jokoa.erregistratu(posta, izena, pass);
        if (JsonLaguntzailea.booleanLortu(json, "arrakasta")) {
            garbitu();
            dispose();
            jokoa.hasieratuSaioa(izena.trim(), JsonLaguntzailea.booleanLortu(json, "administratzailea_da"));
        } else {
            String errorea = JsonLaguntzailea.balioaLortu(json, "errorea");
            erakutsiErrorea(errorea != null ? errorea : "Ezin izan da kontua sortu");
            passEremua.setText("");
            errepikatuEremua.setText("");
        }
    }

    private void itzuli() {
        garbitu();
        dispose();
        eiHasiera.erakutsiHasieraPantaila();
    }

    private void garbitu() {
        postaEremua.setText("");
        izenaEremua.setText("");
        passEremua.setText("");
        errepikatuEremua.setText("");
    }
}
