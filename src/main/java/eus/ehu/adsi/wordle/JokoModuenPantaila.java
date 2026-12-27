package eus.ehu.adsi.wordle;

import javax.swing.*;
import java.awt.*;

/**
 * Joko moduen pantaila (dokumentazioko 20. irudia).
 *
 * Erabiltzaileak modu bat hautatzen du, sistemak haren deskribapena erakusten
 * du eta 'Jokatu' sakatzean partida hasten da (Jolastu erabilpen kasua).
 * 'Itzuli' sakatzean aurreko pantailara itzultzen da.
 */
public class JokoModuenPantaila extends JFrame {

    private final Dictionary hiztegia;
    private final Runnable itzuliEkintza;

    private JokoModua hautatutakoModua;
    private JTextArea deskribapenArea;
    private JButton jokatuBotoia;

    /**
     * @param hiztegia      partidetan erabiliko den hiztegia
     * @param itzuliEkintza 'Itzuli' sakatzean exekutatzen dena (adib. menu nagusia erakustea)
     */
    public JokoModuenPantaila(Dictionary hiztegia, Runnable itzuliEkintza) {
        this.hiztegia = hiztegia;
        this.itzuliEkintza = itzuliEkintza;

        setTitle("WORDLE - Joko Moduak");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel edukia = new JPanel(new BorderLayout(10, 10));
        edukia.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        edukia.add(goiburuaSortu(), BorderLayout.NORTH);
        edukia.add(moduenPanelaSortu(), BorderLayout.CENTER);
        edukia.add(botoienPanelaSortu(), BorderLayout.SOUTH);

        setContentPane(edukia);
        pack();
        setLocationRelativeTo(null);
    }

    private JComponent goiburuaSortu() {
        JLabel izenburua = new JLabel("AUKERATU JOKO MODUA", SwingConstants.CENTER);
        izenburua.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        return izenburua;
    }

    private JPanel moduenPanelaSortu() {
        JPanel panela = new JPanel();
        panela.setLayout(new BoxLayout(panela, BoxLayout.Y_AXIS));

        ButtonGroup taldea = new ButtonGroup();
        for (JokoModua modua : JokoModua.values()) {
            JToggleButton botoia = new JToggleButton(modua.izena());
            botoia.setAlignmentX(Component.CENTER_ALIGNMENT);
            botoia.setMaximumSize(new Dimension(200, 32));
            botoia.addActionListener(e -> moduaHautatu(modua));
            taldea.add(botoia);
            panela.add(botoia);
            panela.add(Box.createVerticalStrut(8));
        }

        deskribapenArea = new JTextArea(4, 28);
        deskribapenArea.setEditable(false);
        deskribapenArea.setLineWrap(true);
        deskribapenArea.setWrapStyleWord(true);
        deskribapenArea.setText("Hautatu joko modu bat bere deskribapena ikusteko.");
        deskribapenArea.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)));

        panela.add(Box.createVerticalStrut(4));
        panela.add(deskribapenArea);
        return panela;
    }

    private JPanel botoienPanelaSortu() {
        JPanel panela = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));

        jokatuBotoia = new JButton("Jokatu");
        jokatuBotoia.setEnabled(false);
        jokatuBotoia.addActionListener(e -> jokatu());

        JButton itzuliBotoia = new JButton("Itzuli");
        itzuliBotoia.addActionListener(e -> itzuli());

        panela.add(jokatuBotoia);
        panela.add(itzuliBotoia);
        return panela;
    }

    /** EK urratsa: erabiltzaileak modua hautatzen du eta sistemak deskribapena erakusten du. */
    private void moduaHautatu(JokoModua modua) {
        hautatutakoModua = modua;
        deskribapenArea.setText(modua.izena() + ": " + modua.deskribapena());
        jokatuBotoia.setEnabled(true);
    }

    /** EK urratsa: 'Jokatu' sakatzean Jolastu erabilpen kasua exekutatzen da («include»). */
    private void jokatu() {
        if (hautatutakoModua == null) {
            return;
        }
        Game partida = new Game(hiztegia, hautatutakoModua);
        WordleFrame jolastekoPantaila = new WordleFrame(partida, () -> setVisible(true));
        setVisible(false);
        jolastekoPantaila.setVisible(true);
    }

    /** «Identifikazio pantailara bueltatu» erabilpen kasua. */
    private void itzuli() {
        dispose();
        itzuliEkintza.run();
    }
}
