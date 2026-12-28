package eus.ehu.adsi.wordle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Locale;

public class EI_Profila extends JFrame {

    private final Jokoa jokoa;
    private EI_PasahitzaAldatu eiPasahitzaAldatu;

    private final JLabel izenaEtiketa = new JLabel();
    private final JLabel postaEtiketa = new JLabel();
    private final JLabel jokatutakoakBalioa = new JLabel("0", SwingConstants.RIGHT);
    private final JLabel irabazitakoakBalioa = new JLabel("0", SwingConstants.RIGHT);
    private final JLabel ehunekoaBalioa = new JLabel("% 0.0", SwingConstants.RIGHT);
    private final JLabel unekoBoladaBalioa = new JLabel("0", SwingConstants.RIGHT);
    private final JLabel boladaMaximoaBalioa = new JLabel("0", SwingConstants.RIGHT);

    public EI_Profila(Jokoa jokoa) {
        this.jokoa = jokoa;

        setTitle("WORDLE - Nire Profila");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setResizable(false);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                bueltatu();
            }
        });

        JPanel edukia = new JPanel(new BorderLayout(10, 12));
        edukia.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel izenburua = new JLabel("NIRE PROFILA", SwingConstants.CENTER);
        izenburua.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 16));

        JPanel erdian = new JPanel();
        erdian.setLayout(new BoxLayout(erdian, BoxLayout.Y_AXIS));

        JPanel infoPanela = new JPanel(new GridLayout(2, 1, 4, 4));
        infoPanela.setBorder(BorderFactory.createTitledBorder("Datuak"));
        infoPanela.add(izenaEtiketa);
        infoPanela.add(postaEtiketa);

        JPanel statsPanela = new JPanel(new GridLayout(5, 2, 12, 6));
        statsPanela.setBorder(BorderFactory.createTitledBorder("Joko Estatistikak"));
        statsPanela.add(new JLabel("Jokatutako partidak:"));
        statsPanela.add(jokatutakoakBalioa);
        statsPanela.add(new JLabel("Irabazitako partidak:"));
        statsPanela.add(irabazitakoakBalioa);
        statsPanela.add(new JLabel("Garaipenen ehunekoa:"));
        statsPanela.add(ehunekoaBalioa);
        statsPanela.add(new JLabel("Uneko bolada:"));
        statsPanela.add(unekoBoladaBalioa);
        statsPanela.add(new JLabel("Bolada handiena:"));
        statsPanela.add(boladaMaximoaBalioa);

        erdian.add(infoPanela);
        erdian.add(Box.createVerticalStrut(10));
        erdian.add(statsPanela);

        JPanel botoiak = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        JButton estatistikakBotoia = new JButton("Joko estatistikak");
        JButton aldatuPassBotoia = new JButton("Pasahitza aldatu");
        JButton bueltatuBotoia = new JButton("Bueltatu");

        estatistikakBotoia.addActionListener(e ->
                bistaratuEstatistikak(jokoa.getErabiltzaileEstatistikak(jokoa.getUnekoErabiltzailea())));
        aldatuPassBotoia.addActionListener(e -> {
            setVisible(false);
            eiPasahitzaAldatu.erakutsiPasahitzaAldatuPantaila();
        });
        bueltatuBotoia.addActionListener(e -> bueltatu());

        botoiak.add(estatistikakBotoia);
        botoiak.add(aldatuPassBotoia);
        botoiak.add(bueltatuBotoia);

        edukia.add(izenburua, BorderLayout.NORTH);
        edukia.add(erdian, BorderLayout.CENTER);
        edukia.add(botoiak, BorderLayout.SOUTH);

        setContentPane(edukia);
        pack();
        setLocationRelativeTo(null);
    }

    public void setEiPasahitzaAldatu(EI_PasahitzaAldatu eiPasahitzaAldatu) {
        this.eiPasahitzaAldatu = eiPasahitzaAldatu;
    }

    public void erakutsiProfilaPantaila() {
        izenaEtiketa.setText("Erabiltzailea: " + jokoa.getUnekoErabiltzailea());
        postaEtiketa.setText("Posta: " + jokoa.getUnekoErabiltzailearenPosta());
        bistaratuEstatistikak(jokoa.getErabiltzaileEstatistikak(jokoa.getUnekoErabiltzailea()));

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void bistaratuEstatistikak(String estatistikakJson) {
        jokatutakoakBalioa.setText(String.valueOf(JsonLaguntzailea.intLortu(estatistikakJson, "jokatutakoak")));
        irabazitakoakBalioa.setText(String.valueOf(JsonLaguntzailea.intLortu(estatistikakJson, "irabazitakoak")));
        double ehunekoa = JsonLaguntzailea.doubleLortu(estatistikakJson, "garaipenEhunekoa");
        ehunekoaBalioa.setText(String.format(Locale.ROOT, "%% %.1f", ehunekoa));
        unekoBoladaBalioa.setText(String.valueOf(JsonLaguntzailea.intLortu(estatistikakJson, "unekoBolada")));
        boladaMaximoaBalioa.setText(String.valueOf(JsonLaguntzailea.intLortu(estatistikakJson, "boladaMaximoa")));
    }

    private void bueltatu() {
        dispose();
        jokoa.itzuliMenuNagusira(jokoa.isAdministratzaileaDa());
    }
}
