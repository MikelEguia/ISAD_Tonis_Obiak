package eus.ehu.adsi.wordle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Jokoaren menu nagusia (<<boundary>>).
 * Erabiltzaile arruntaren eta administratzailearen aukerak bereizten ditu
 * administratzaileaDa parametroaren bidez.
 */
public class EI_MenuNagusia extends JFrame {

    private final Jokoa jokoa;
    private final Dictionary hiztegia;

    private EI_Profila eiProfila;
    private EI_ErabiltzaileenKudeaketa eiErabiltzaileenKudeaketa;

    private final JLabel erabiltzaileEtiketa;
    private final JButton kudeaketaBotoia;

    public EI_MenuNagusia(Jokoa jokoa, Dictionary hiztegia) {
        this.jokoa = jokoa;
        this.hiztegia = hiztegia;

        setTitle("WORDLE - Menu Nagusia");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel edukia = new JPanel(new BorderLayout(12, 12));
        edukia.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        JPanel goiburua = new JPanel();
        goiburua.setLayout(new BoxLayout(goiburua, BoxLayout.Y_AXIS));

        JLabel izenburua = new JLabel("WORDLE - MENU NAGUSIA", SwingConstants.CENTER);
        izenburua.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        izenburua.setAlignmentX(Component.CENTER_ALIGNMENT);

        erabiltzaileEtiketa = new JLabel(" ", SwingConstants.CENTER);
        erabiltzaileEtiketa.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        erabiltzaileEtiketa.setForeground(new Color(70, 70, 70));
        erabiltzaileEtiketa.setAlignmentX(Component.CENTER_ALIGNMENT);

        goiburua.add(izenburua);
        goiburua.add(Box.createVerticalStrut(6));
        goiburua.add(erabiltzaileEtiketa);

        JPanel botoiak = new JPanel();
        botoiak.setLayout(new BoxLayout(botoiak, BoxLayout.Y_AXIS));

        JButton jolastuBotoia = botoiaSortu("Jolastu (Wordle)");
        JButton profilaBotoia = botoiaSortu("Nire Profila");
        kudeaketaBotoia = botoiaSortu("Erabiltzaileen Kudeaketa");
        JButton saioaItxiBotoia = botoiaSortu("Saioa itxi");

        jolastuBotoia.addActionListener(e -> jolastu());
        profilaBotoia.addActionListener(e -> {
            if (eiProfila != null) {
                setVisible(false);
                eiProfila.erakutsiProfilaPantaila();
            }
        });
        kudeaketaBotoia.addActionListener(e -> {
            if (eiErabiltzaileenKudeaketa != null) {
                setVisible(false);
                eiErabiltzaileenKudeaketa.erakutsiErabiltzaileenKudeaketa();
            }
        });
        saioaItxiBotoia.addActionListener(e -> {
            dispose();
            jokoa.amaituSaioa();
        });

        botoiak.add(jolastuBotoia);
        botoiak.add(Box.createVerticalStrut(10));
        botoiak.add(profilaBotoia);
        botoiak.add(Box.createVerticalStrut(10));
        botoiak.add(kudeaketaBotoia);
        botoiak.add(Box.createVerticalStrut(10));
        botoiak.add(saioaItxiBotoia);

        edukia.add(goiburua, BorderLayout.NORTH);
        edukia.add(botoiak, BorderLayout.CENTER);

        setContentPane(edukia);
        pack();
        setMinimumSize(new Dimension(350, getPreferredSize().height));
        setLocationRelativeTo(null);
    }

    public void setNabigazioa(EI_Profila eiProfila,
                              EI_ErabiltzaileenKudeaketa eiErabiltzaileenKudeaketa) {
        this.eiProfila = eiProfila;
        this.eiErabiltzaileenKudeaketa = eiErabiltzaileenKudeaketa;
    }

    public void erakutsiMenuNagusia(boolean administratzaileaDa) {
        String izena = jokoa.getUnekoErabiltzailea();
        String rola = administratzaileaDa ? "Administratzailea" : "Erabiltzailea";
        erabiltzaileEtiketa.setText("Saioa: " + (izena != null ? izena : "") + " (" + rola + ")");

        kudeaketaBotoia.setVisible(administratzaileaDa);
        kudeaketaBotoia.setEnabled(administratzaileaDa);

        pack();
        setMinimumSize(new Dimension(350, getPreferredSize().height));
        setLocationRelativeTo(null);
        setVisible(true);
        toFront();
    }

    /**
     * Jatorrizko WordleFrame eta Game klaseekin integratzen da,
     * hasierako kodea aldatu gabe eta partiden emaitzak PARTIDA taulan gordez.
     */
    private void jolastu() {
        Game partida = new Game(hiztegia);
        WordleFrame wordleFrame = new WordleFrame(partida);
        wordleFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        AtomicBoolean partidaGordeta = new AtomicBoolean(false);
        Timer jarraipena = new Timer(200, evt -> {
            if (partida.isFinished() && !partidaGordeta.get()) {
                partidaGordeta.set(true);
                jokoa.gordePartida(
                        partida.hasWon(),
                        partida.getAttempts().size(),
                        partida.getTargetWord());
            } else if (!partida.isFinished() && partidaGordeta.get()) {
                partidaGordeta.set(false);
            }
        });
        jarraipena.start();

        wordleFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                jarraipena.stop();
                if (partida.isFinished() && !partidaGordeta.getAndSet(true)) {
                    jokoa.gordePartida(
                            partida.hasWon(),
                            partida.getAttempts().size(),
                            partida.getTargetWord());
                }
                erakutsiMenuNagusia(jokoa.isAdministratzaileaDa());
            }
        });

        setVisible(false);
        wordleFrame.setVisible(true);
    }

    private static JButton botoiaSortu(String testua) {
        JButton b = new JButton(testua);
        b.setAlignmentX(Component.CENTER_ALIGNMENT);
        b.setMaximumSize(new Dimension(250, 36));
        b.setPreferredSize(new Dimension(250, 36));
        return b;
    }
}
