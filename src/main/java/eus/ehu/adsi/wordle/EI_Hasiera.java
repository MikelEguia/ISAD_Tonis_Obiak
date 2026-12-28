package eus.ehu.adsi.wordle;

import javax.swing.*;
import java.awt.*;

public class EI_Hasiera extends JFrame {

    private EI_Identifikatu eiIdentifikatu;
    private EI_Erregistratu eiErregistratu;
    private EI_PasahitzaBerreskuratu eiPasahitzaBerreskuratu;

    public EI_Hasiera() {
        setTitle("WORDLE - Hasierako Menua");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel edukia = new JPanel(new BorderLayout(10, 12));
        edukia.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        JLabel izenburua = new JLabel("WORDLE", SwingConstants.CENTER);
        izenburua.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 26));

        JPanel botoiak = new JPanel(new GridLayout(3, 1, 8, 8));
        JButton identifikatuBotoia = new JButton("Identifikatu");
        JButton erregistratuBotoia = new JButton("Erregistratu");
        JButton berreskuratuBotoia = new JButton("Pasahitza ahaztu duzu?");

        identifikatuBotoia.addActionListener(e -> {
            setVisible(false);
            eiIdentifikatu.erakutsiIdentifikatuPantaila();
        });
        erregistratuBotoia.addActionListener(e -> {
            setVisible(false);
            eiErregistratu.erakutsiErregistroPantaila();
        });
        berreskuratuBotoia.addActionListener(e -> {
            setVisible(false);
            eiPasahitzaBerreskuratu.erakutsiBerreskuratuPantaila();
        });

        botoiak.add(identifikatuBotoia);
        botoiak.add(erregistratuBotoia);
        botoiak.add(berreskuratuBotoia);

        JLabel oharra = new JLabel(
                "<html><center><small>Proba: admin / Admin123! | ikasle / Ikasle123!</small></center></html>",
                SwingConstants.CENTER);

        edukia.add(izenburua, BorderLayout.NORTH);
        edukia.add(botoiak, BorderLayout.CENTER);
        edukia.add(oharra, BorderLayout.SOUTH);

        setContentPane(edukia);
        setSize(320, 240);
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
    }
}
