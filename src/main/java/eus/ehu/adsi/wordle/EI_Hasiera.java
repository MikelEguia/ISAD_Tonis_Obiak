package eus.ehu.adsi.wordle;

import javax.swing.*;
import java.awt.*;

/**
 * Hasierako pantaila (<<boundary>>).
 * Identifikatu, Erregistratu eta Pasahitza berreskuratu aukerak eskaintzen ditu.
 */
public class EI_Hasiera extends JFrame {

    private EI_Identifikatu eiIdentifikatu;
    private EI_Erregistratu eiErregistratu;
    private EI_PasahitzaBerreskuratu eiPasahitzaBerreskuratu;

    public EI_Hasiera() {
        setTitle("WORDLE - Hasierako Menua");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel edukia = new JPanel(new BorderLayout(12, 12));
        edukia.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        JLabel izenburua = new JLabel("WORDLE", SwingConstants.CENTER);
        izenburua.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 28));
        JLabel azpiizenburua = new JLabel("Ongi etorri! Aukeratu ekintza bat:", SwingConstants.CENTER);
        azpiizenburua.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));

        JPanel goiburua = new JPanel();
        goiburua.setLayout(new BoxLayout(goiburua, BoxLayout.Y_AXIS));
        izenburua.setAlignmentX(Component.CENTER_ALIGNMENT);
        azpiizenburua.setAlignmentX(Component.CENTER_ALIGNMENT);
        goiburua.add(izenburua);
        goiburua.add(Box.createVerticalStrut(6));
        goiburua.add(azpiizenburua);

        JPanel botoiak = new JPanel();
        botoiak.setLayout(new BoxLayout(botoiak, BoxLayout.Y_AXIS));

        JButton identifikatuBotoia = botoiaSortu("Identifikatu");
        JButton erregistratuBotoia = botoiaSortu("Erregistratu");
        JButton berreskuratuBotoia = botoiaSortu("Pasahitza ahaztu duzu?");

        identifikatuBotoia.addActionListener(e -> {
            if (eiIdentifikatu != null) {
                setVisible(false);
                eiIdentifikatu.erakutsiIdentifikatuPantaila();
            }
        });
        erregistratuBotoia.addActionListener(e -> {
            if (eiErregistratu != null) {
                setVisible(false);
                eiErregistratu.erakutsiErregistroPantaila();
            }
        });
        berreskuratuBotoia.addActionListener(e -> {
            if (eiPasahitzaBerreskuratu != null) {
                setVisible(false);
                eiPasahitzaBerreskuratu.erakutsiBerreskuratuPantaila();
            }
        });

        botoiak.add(identifikatuBotoia);
        botoiak.add(Box.createVerticalStrut(10));
        botoiak.add(erregistratuBotoia);
        botoiak.add(Box.createVerticalStrut(10));
        botoiak.add(berreskuratuBotoia);

        JLabel oharra = new JLabel(
                "<html><center><small>Proba-kontuak: <b>admin</b> / Admin123! | <b>ikasle</b> / Ikasle123!</small></center></html>",
                SwingConstants.CENTER);
        oharra.setForeground(new Color(90, 90, 90));

        edukia.add(goiburua, BorderLayout.NORTH);
        edukia.add(botoiak, BorderLayout.CENTER);
        edukia.add(oharra, BorderLayout.SOUTH);

        setContentPane(edukia);
        pack();
        setMinimumSize(new Dimension(340, getPreferredSize().height));
        setLocationRelativeTo(null);
    }

    public void setNabigazioa(EI_Identifikatu eiIdentifikatu,
                              EI_Erregistratu eiErregistratu,
                              EI_PasahitzaBerreskuratu eiPasahitzaBerreskuratu) {
        this.eiIdentifikatu = eiIdentifikatu;
        this.eiErregistratu = eiErregistratu;
        this.eiPasahitzaBerreskuratu = eiPasahitzaBerreskuratu;
    }

    public void erakutsiHasieraPantaila() {
        setLocationRelativeTo(null);
        setVisible(true);
        toFront();
    }

    private static JButton botoiaSortu(String testua) {
        JButton b = new JButton(testua);
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setMaximumSize(new Dimension(240, 36));
        b.setPreferredSize(new Dimension(240, 36));
        return b;
    }
}
