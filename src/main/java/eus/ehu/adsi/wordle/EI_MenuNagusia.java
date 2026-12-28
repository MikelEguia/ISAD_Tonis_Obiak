package eus.ehu.adsi.wordle;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class EI_MenuNagusia extends JFrame {

    private final Jokoa jokoa;
    private final Dictionary hiztegia;

    private EI_Profila eiProfila;
    private EI_ErabiltzaileenKudeaketa eiErabiltzaileenKudeaketa;

    private final JLabel erabiltzaileEtiketa = new JLabel("", SwingConstants.CENTER);
    private final JButton kudeaketaBotoia = new JButton("Erabiltzaileen Kudeaketa");

    public EI_MenuNagusia(Jokoa jokoa, Dictionary hiztegia) {
        this.jokoa = jokoa;
        this.hiztegia = hiztegia;

        setTitle("WORDLE - Menu Nagusia");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel edukia = new JPanel(new BorderLayout(10, 12));
        edukia.setBorder(BorderFactory.createEmptyBorder(20, 28, 20, 28));

        JPanel goiburua = new JPanel(new GridLayout(2, 1, 4, 4));
        JLabel izenburua = new JLabel("MENU NAGUSIA", SwingConstants.CENTER);
        izenburua.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        goiburua.add(izenburua);
        goiburua.add(erabiltzaileEtiketa);

        JPanel botoiak = new JPanel();
        botoiak.setLayout(new BoxLayout(botoiak, BoxLayout.Y_AXIS));

        JButton jolastuBotoia = new JButton("Jolastu (Wordle)");
        JButton profilaBotoia = new JButton("Nire Profila");
        JButton saioaItxiBotoia = new JButton("Saioa itxi");

        for (JButton b : new JButton[]{jolastuBotoia, profilaBotoia, kudeaketaBotoia, saioaItxiBotoia}) {
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            b.setMaximumSize(new Dimension(230, 34));
        }

        jolastuBotoia.addActionListener(e -> jolastu());
        profilaBotoia.addActionListener(e -> {
            setVisible(false);
            eiProfila.erakutsiProfilaPantaila();
        });
        kudeaketaBotoia.addActionListener(e -> {
            setVisible(false);
            eiErabiltzaileenKudeaketa.erakutsiErabiltzaileenKudeaketa();
        });
        saioaItxiBotoia.addActionListener(e -> {
            dispose();
            jokoa.amaituSaioa();
        });

        botoiak.add(jolastuBotoia);
        botoiak.add(Box.createVerticalStrut(8));
        botoiak.add(profilaBotoia);
        botoiak.add(Box.createVerticalStrut(8));
        botoiak.add(kudeaketaBotoia);
        botoiak.add(Box.createVerticalStrut(8));
        botoiak.add(saioaItxiBotoia);

        edukia.add(goiburua, BorderLayout.NORTH);
        edukia.add(botoiak, BorderLayout.CENTER);

        setContentPane(edukia);
        setSize(330, 270);
        setLocationRelativeTo(null);
    }

    public void setNabigazioa(EI_Profila eiProfila,
                              EI_ErabiltzaileenKudeaketa eiErabiltzaileenKudeaketa) {
        this.eiProfila = eiProfila;
        this.eiErabiltzaileenKudeaketa = eiErabiltzaileenKudeaketa;
    }

    public void erakutsiMenuNagusia(boolean administratzaileaDa) {
        String rola = administratzaileaDa ? "Administratzailea" : "Erabiltzailea";
        erabiltzaileEtiketa.setText(jokoa.getUnekoErabiltzailea() + " (" + rola + ")");
        kudeaketaBotoia.setVisible(administratzaileaDa);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void jolastu() {
        Game partida = new Game(hiztegia);
        WordleFrame wordleFrame = new WordleFrame(partida);
        wordleFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        boolean[] gordeta = {false};
        Timer jarraipena = new Timer(250, e -> {
            if (partida.isFinished() && !gordeta[0]) {
                gordeta[0] = true;
                jokoa.gordePartida(partida.hasWon(), partida.getAttempts().size(), partida.getTargetWord());
            } else if (!partida.isFinished()) {
                gordeta[0] = false;
            }
        });
        jarraipena.start();

        wordleFrame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                jarraipena.stop();
                if (partida.isFinished() && !gordeta[0]) {
                    gordeta[0] = true;
                    jokoa.gordePartida(partida.hasWon(), partida.getAttempts().size(), partida.getTargetWord());
                }
                erakutsiMenuNagusia(jokoa.isAdministratzaileaDa());
            }
        });

        setVisible(false);
        wordleFrame.setVisible(true);
    }
}
