package eus.ehu.adsi.wordle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class EI_Identifikatu extends JFrame {

    private final Jokoa jokoa;
    private final EI_Hasiera eiHasiera;

    private final JTextField izenaEremua = new JTextField(16);
    private final JPasswordField passEremua = new JPasswordField(16);

    public EI_Identifikatu(Jokoa jokoa, EI_Hasiera eiHasiera) {
        this.jokoa = jokoa;
        this.eiHasiera = eiHasiera;

        setTitle("WORDLE - Identifikatu");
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

        JLabel izenburua = new JLabel("IDENTIFIKAZIOA", SwingConstants.CENTER);
        izenburua.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));

        JPanel formularioa = new JPanel(new GridLayout(2, 2, 8, 8));
        formularioa.add(new JLabel("Erabiltzaile-izena:"));
        formularioa.add(izenaEremua);
        formularioa.add(new JLabel("Pasahitza:"));
        formularioa.add(passEremua);

        JPanel botoiak = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton identifikatuBotoia = new JButton("Identifikatu");
        JButton utziBotoia = new JButton("Utzi");

        identifikatuBotoia.addActionListener(e -> identifikatu());
        passEremua.addActionListener(e -> identifikatu());
        utziBotoia.addActionListener(e -> itzuli());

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
    }

    public void erakutsiErrorea(String errorea) {
        JOptionPane.showMessageDialog(this, errorea, "Errorea", JOptionPane.ERROR_MESSAGE);
    }

    private void identifikatu() {
        String izena = izenaEremua.getText();
        String pass = new String(passEremua.getPassword());

        String json = jokoa.identifikatu(izena, pass);
        if (JsonLaguntzailea.booleanLortu(json, "arrakasta")) {
            boolean adminDa = JsonLaguntzailea.booleanLortu(json, "administratzailea_da");
            izenaEremua.setText("");
            passEremua.setText("");
            dispose();
            jokoa.hasieratuSaioa(izena.trim(), adminDa);
        } else {
            String errorea = JsonLaguntzailea.balioaLortu(json, "errorea");
            erakutsiErrorea(errorea != null ? errorea : "Kredentzial okerrak");
            passEremua.setText("");
        }
    }

    private void itzuli() {
        izenaEremua.setText("");
        passEremua.setText("");
        dispose();
        eiHasiera.erakutsiHasieraPantaila();
    }
}
