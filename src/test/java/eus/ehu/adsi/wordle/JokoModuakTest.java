package eus.ehu.adsi.wordle;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class JokoModuakTest {

    /**
     * Hiztegia sortzen du, randomWord() deiek hitzak ordenan itzul ditzaten:
     * lehenengo deiak lehen hitza, bigarrenak bigarrena, eta abar.
     */
    private Game partidaSortu(JokoModua modua, String... hitzak) {
        int[] deia = {0};
        Dictionary hiztegia = new Dictionary(new ArrayList<>(List.of(hitzak)), new Random() {
            @Override
            public int nextInt(int bound) {
                return deia[0]++ % bound;
            }
        });
        return new Game(hiztegia, modua);
    }

    @Test
    void hiruJokoModuDaude() {
        assertEquals(3, JokoModua.values().length);
    }

    @Test
    void moduKlasikoak5LetraEta6SaiakeraDitu() {
        assertEquals(5, JokoModua.KLASIKOA.hitzarenLuzera());
        assertEquals(6, JokoModua.KLASIKOA.gehienezkoSaiakerak());
    }

    @Test
    void moduGabekoPartidaKlasikoaDa() {
        Dictionary hiztegia = new Dictionary(List.of("PERRO"), new Random());
        assertEquals(JokoModua.KLASIKOA, new Game(hiztegia).jokoModua());
    }

    @Test
    void moduKlasikoanEzDagoPistarik() {
        Game partida = partidaSortu(JokoModua.KLASIKOA, "PERRO", "CASAS");

        assertNull(partida.pistaHitza());
        assertNull(partida.pistaKoloreak());
    }

    @Test
    void moduKlasikoanPistakEzDiraDerrigorrezkoak() {
        Game partida = partidaSortu(JokoModua.KLASIKOA, "PERRO", "PARTE", "CASAS");

        partida.tryWord("PARTE");
        assertDoesNotThrow(() -> partida.tryWord("CASAS"));
    }

    @Test
    void moduZaileanLetraBerdeaPosizioBereanEgonBeharDa() {
        Game partida = partidaSortu(JokoModua.ZAILA, "PERRO", "PARTE", "CASAS");

        partida.tryWord("PARTE"); // P berdea

        assertThrows(IllegalArgumentException.class, () -> partida.tryWord("CASAS"));
        assertEquals(1, partida.getAttempts().size(), "Saiakera baliogabea ez da zenbatzen");
    }

    @Test
    void moduZaileanLetraHoriaErabiliBeharDa() {
        // PERRO helburua; ROMPE saiakeran R, O, P, E horiak dira.
        Game partida = partidaSortu(JokoModua.ZAILA, "PERRO", "ROMPE", "CASAS", "POTRE");

        partida.tryWord("ROMPE");

        assertThrows(IllegalArgumentException.class, () -> partida.tryWord("CASAS"));
        assertDoesNotThrow(() -> partida.tryWord("POTRE"));
    }

    @Test
    void moduZaileanPistakErabiltzenDituenHitzaOnartzenDa() {
        Game partida = partidaSortu(JokoModua.ZAILA, "PERRO", "PARTE");

        partida.tryWord("PARTE");
        partida.tryWord("PERRO");

        assertTrue(partida.hasWon());
    }

    @Test
    void moduAlderantzizkoanPistaHitzaEtaKoloreakSortzenDira() {
        // Lehen deia: helburua (PERRO). Bigarrena: pista-hitza (PARTE).
        Game partida = partidaSortu(JokoModua.ALDERANTZIZKOA, "PERRO", "PARTE");

        assertEquals("PARTE", partida.pistaHitza());
        assertEquals(
                new WordEvaluator().evaluate("PARTE", "PERRO"),
                partida.pistaKoloreak());
    }

    @Test
    void moduAlderantzizkoanPistaHitzaEtaHelburuaDesberdinakDira() {
        // Ausazko sorgailuak bi aldiz hitz bera ematen du (0, 0, 1): pista
        // helburuaren berdina litzatekeenez, beste hitz bat aukeratu behar da.
        int[] indizeak = {0, 0, 1};
        int[] deia = {0};
        Dictionary hiztegia = new Dictionary(List.of("PERRO", "PARTE"), new Random() {
            @Override
            public int nextInt(int bound) {
                return indizeak[Math.min(deia[0]++, indizeak.length - 1)];
            }
        });
        Game partida = new Game(hiztegia, JokoModua.ALDERANTZIZKOA);

        assertEquals("PARTE", partida.pistaHitza());
    }

    @Test
    void moduAlderantzizkoanHelburuaAsmatzeanIrabaztenDa() {
        Game partida = partidaSortu(JokoModua.ALDERANTZIZKOA, "PERRO", "PARTE");

        partida.tryWord("PERRO");

        assertTrue(partida.hasWon());
        assertEquals("PERRO", partida.getTargetWord());
    }

    @Test
    void partidaBerriakPistaBerriaSortzenDuAlderantzizkoan() {
        Game partida = partidaSortu(JokoModua.ALDERANTZIZKOA, "PERRO", "PARTE", "CASAS");

        partida.startNewGame();

        assertNotNull(partida.pistaHitza());
        assertNotNull(partida.pistaKoloreak());
        assertTrue(partida.getAttempts().isEmpty());
    }
}
