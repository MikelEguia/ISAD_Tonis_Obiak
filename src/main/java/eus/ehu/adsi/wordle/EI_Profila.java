package eus.ehu.adsi.wordle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.Locale;
import java.util.Map;

/**
 * EK-04 sarrera eta EK-05: Erabiltzailearen profila eta joko-estatistiken pantaila (<<boundary>>).
 */
public class EI_Profila extends JFrame {

    private final Jokoa jokoa;
    private EI_PasahitzaAldatu eiPasahitzaAldatu;

    private final JLabel izenaEtiketa;
    private final JLabel postaEtiketa;
    private final JLabel jokatutakoakBalioa;
    private final JLabel irabazitakoakBalioa;
    private final JLabel ehunekoaBalioa;
    private final JLabel unekoBoladaBalioa;
    private final JLabel boladaMaximoaBalioa;
    private final JPanel estatistikaPanela;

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

        JPanel edukia = new JPanel(new BorderLayout(12, 12));
        edukia.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));

        JLabel izenburua = new JLabel("NIRE PROFILA", SwingConstants.CENTER);
        izenburua.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));

        JPanel datuPanela = new JPanel();
        datuPanela.setLayout(new BoxLayout(datuPanela, BoxLayout.Y_AXIS));

        JPanel infoPanela = new JPanel(new GridLayout(2, 1, 4, 4));
        infoPanela.setBorder(BorderFactory.createTitledBorder("Erabiltzailearen datuak"));
        izenaEtiketa = new JLabel("Erabiltzaile-izena: -");
        postaEtiketa = new JLabel("Posta elektronikoa: -");
        infoPanela.add(izenaEtiketa);
        infoPanela.add(postaEtiketa);

        estatistikaPanela = new JPanel(new GridLayout(5, 2, 10, 6));
        estatistikaPanela.setBorder(BorderFactory.createTitledBorder("Joko Estatistikak"));
        jokatutakoakBalioa = new JLabel("0", SwingConstants.RIGHT);
        irabazitakoakBalioa = new JLabel("0", SwingConstants.RIGHT);
        ehunekoaBalioa = new JLabel("% 0.0", SwingConstants.RIGHT);
        unekoBoladaBalioa = new JLabel("0", SwingConstants.RIGHT);
        boladaMaximoaBalioa = new JLabel("0", SwingConstants.RIGHT);

        estatistikaPanela.add(new JLabel("Jokatutako partida kopurua:"));
        estatistikaPanela.add(jokatutakoakBalioa);
        estatistikaPanela.add(new JLabel("Irabazitako partida kopurua:"));
        estatistikaPanela.add(irabazitakoakBalioa);
        estatistikaPanela.add(new JLabel("Garaipenen ehunekoa:"));
        estatistikaPanela.add(ehunekoaBalioa);
        estatistikaPanela.add(new JLabel("Uneko garaipen-bolada:"));
        estatistikaPanela.add(unekoBoladaBalioa);
        estatistikaPanela.add(new JLabel("Garaipen-bolada handiena:"));
        estatistikaPanela.add(boladaMaximoaBalioa);

        datuPanela.add(infoPanela);
        datuPanela.add(Box.createVerticalStrut(10));
        datuPanela.add(estatistikaPanela);

        JPanel botoiak = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        JButton estatistikakBotoia = new JButton("Joko estatistikak");
        JButton aldatuPassBotoia = new JButton("Pasahitza aldatu");
        JButton bueltatuBotoia = new JButton("Bueltatu");

        estatistikakBotoia.addActionListener(e -> kargatuEstatistikak());
        aldatuPassBotoia.addActionListener(e -> {
            if (eiPasahitzaAldatu != null) {
                setVisible(false);
                eiPasahitzaAldatu.erakutsiPasahitzaAldatuPantaila();
            }
        });
        bueltatuBotoia.addActionListener(e -> bueltatu());

        botoiak.add(estatistikakBotoia);
        botoiak.add(aldatuPassBotoia);
        botoiak.add(bueltatuBotoia);

        edukia.add(izenburua, BorderLayout.NORTH);
        edukia.add(datuPanela, BorderLayout.CENTER);
        edukia.add(botoiak, BorderLayout.SOUTH);

        setContentPane(edukia);
        pack();
        setLocationRelativeTo(null);
    }

    public void setEiPasahitzaAldatu(EI_PasahitzaAldatu eiPasahitzaAldatu) {
        this.eiPasahitzaAldatu = eiPasahitzaAldatu;
    }

    public void erakutsiProfilaPantaila() {
        String izena = jokoa.getUnekoErabiltzailea();
        String posta = jokoa.getUnekoErabiltzailearenPosta();
        izenaEtiketa.setText("Erabiltzaile-izena: " + (izena != null ? izena : "-"));
        postaEtiketa.setText("Posta elektronikoa: " + (posta != null && !posta.isBlank() ? posta : "-"));

        kargatuEstatistikak();

        pack();
        setMinimumSize(new Dimension(420, getPreferredSize().height));
        setLocationRelativeTo(null);
        setVisible(true);
        toFront();
    }

    public void bistaratuEstatistikak(String estatistikakJson) {
        Map<String, Object> datuak = JsonLaguntzailea.objektuaParseatu(estatistikakJson);
        jokatutakoakBalioa.setText(String.valueOf(JsonLaguntzailea.getInt(datuak, "jokatutakoak")));
        irabazitakoakBalioa.setText(String.valueOf(JsonLaguntzailea.getInt(datuak, "irabazitakoak")));
        double ehunekoa = JsonLaguntzailea.getDouble(datuak, "garaipenEhunekoa");
        ehunekoaBalioa.setText(String.format(Locale.ROOT, "%% %.1f", ehunekoa));
        unekoBoladaBalioa.setText(String.valueOf(JsonLaguntzailea.getInt(datuak, "unekoBolada")));
        boladaMaximoaBalioa.setText(String.valueOf(JsonLaguntzailea.getInt(datuak, "boladaMaximoa")));
        estatistikaPanela.revalidate();
        estatistikaPanela.repaint();
    }

    private void kargatuEstatistikak() {
        String json = jokoa.getErabiltzaileEstatistikak(jokoa.getUnekoErabiltzailea());
        bistaratuEstatistikak(json);
    }

    private void bueltatu() {
        dispose();
        jokoa.itzuliMenuNagusira(jokoa.isAdministratzaileaDa());
    }
}
