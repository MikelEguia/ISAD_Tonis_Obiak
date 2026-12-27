package eus.ehu.adsi.wordle;

import javax.swing.SwingUtilities;

public class WordleApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Dictionary dictionary = new Dictionary();
            // Menu nagusia oraindik ez dago inplementatuta: joko moduen
            // pantailako 'Itzuli' botoiak aplikazioa ixten du. Menu nagusia
            // dagoenean, hemen hura erakusten duen ekintza pasatu behar da.
            JokoModuenPantaila jokoModuenPantaila =
                    new JokoModuenPantaila(dictionary, () -> System.exit(0));
            jokoModuenPantaila.setVisible(true);
        });
    }
}
