package eus.ehu.adsi.wordle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.swing.SwingUtilities;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class Funtzionalitatea1Test {

    @TempDir
    Path tempDir;

    private Jokoa sortuJokoa() {
        DBKS dbks = DBKS.sortuProbaInstantzia(tempDir.resolve("proba_db.txt"));
        return new Jokoa(dbks);
    }

    @Test
    void ek01_erregistratuEtaErroreak() {
        Jokoa jokoa = sortuJokoa();

        String pasahitzTxarra = jokoa.erregistratu("ane@ehu.eus", "ane", "1234");
        assertFalse(JsonLaguntzailea.booleanLortu(pasahitzTxarra, "arrakasta"));

        String ondo = jokoa.erregistratu("ane@ehu.eus", "ane", "Pasahitza1");
        assertTrue(JsonLaguntzailea.booleanLortu(ondo, "arrakasta"));
        assertFalse(JsonLaguntzailea.booleanLortu(ondo, "administratzailea_da"));

        String errepikatua = jokoa.erregistratu("beste@ehu.eus", "ane", "Pasahitza1");
        assertFalse(JsonLaguntzailea.booleanLortu(errepikatua, "arrakasta"));
        assertEquals("Erabiltzaile-izena jada erregistratuta dago",
                JsonLaguntzailea.balioaLortu(errepikatua, "errorea"));
    }

    @Test
    void ek02_identifikatuAdminEtaErabiltzailea() {
        Jokoa jokoa = sortuJokoa();

        String admin = jokoa.identifikatu("admin", "Admin123!");
        assertTrue(JsonLaguntzailea.booleanLortu(admin, "arrakasta"));
        assertTrue(JsonLaguntzailea.booleanLortu(admin, "administratzailea_da"));

        String ikasle = jokoa.identifikatu("ikasle", "Ikasle123!");
        assertTrue(JsonLaguntzailea.booleanLortu(ikasle, "arrakasta"));
        assertFalse(JsonLaguntzailea.booleanLortu(ikasle, "administratzailea_da"));

        String okerra = jokoa.identifikatu("ikasle", "Txarra123");
        assertFalse(JsonLaguntzailea.booleanLortu(okerra, "arrakasta"));
    }

    @Test
    void ek03_pasahitzaBerreskuratu() {
        Jokoa jokoa = sortuJokoa();

        String ezDago = jokoa.eskatuBerreskuratzeKodea("ezdago@ehu.eus");
        assertFalse(JsonLaguntzailea.booleanLortu(ezDago, "bidalita"));

        String bidalita = jokoa.eskatuBerreskuratzeKodea("ikasle@ehu.eus");
        assertTrue(JsonLaguntzailea.booleanLortu(bidalita, "bidalita"));

        String kodea = jokoa.getErabiltzaileKudeatzailea().getAzkenKodea("ikasle@ehu.eus");
        assertNotNull(kodea);

        String kodeOkerra = jokoa.berrezarriPasahitza("ikasle@ehu.eus", "000000", "Berria123!");
        assertFalse(JsonLaguntzailea.booleanLortu(kodeOkerra, "arrakasta"));

        String ondo = jokoa.berrezarriPasahitza("ikasle@ehu.eus", kodea, "Berria123!");
        assertTrue(JsonLaguntzailea.booleanLortu(ondo, "arrakasta"));

        assertTrue(JsonLaguntzailea.booleanLortu(
                jokoa.identifikatu("ikasle", "Berria123!"), "arrakasta"));
    }

    @Test
    void ek04_aldatuPasahitza() {
        Jokoa jokoa = sortuJokoa();

        assertFalse(JsonLaguntzailea.booleanLortu(
                jokoa.aldatuPasahitza("ikasle", "ahula"), "arrakasta"));

        assertTrue(JsonLaguntzailea.booleanLortu(
                jokoa.aldatuPasahitza("ikasle", "PasahitzBerria1"), "arrakasta"));

        assertTrue(JsonLaguntzailea.booleanLortu(
                jokoa.identifikatu("ikasle", "PasahitzBerria1"), "arrakasta"));
    }

    @Test
    void ek05_estatistikakEtaBoladak() {
        Jokoa jokoa = sortuJokoa();
        jokoa.erregistratu("mikel@ehu.eus", "mikel", "Mikel1234");
        jokoa.hasieratuSaioa("mikel", false);

        String hasiera = jokoa.getErabiltzaileEstatistikak("mikel");
        assertEquals(0, JsonLaguntzailea.intLortu(hasiera, "jokatutakoak"));
        assertEquals(0.0, JsonLaguntzailea.doubleLortu(hasiera, "garaipenEhunekoa"), 0.01);

        jokoa.gordePartida(true, 3, "PERRO");
        jokoa.gordePartida(true, 4, "CASAS");
        jokoa.gordePartida(false, 6, "LIBRO");
        jokoa.gordePartida(true, 2, "GATOS");

        String stats = jokoa.getErabiltzaileEstatistikak("mikel");
        assertEquals(4, JsonLaguntzailea.intLortu(stats, "jokatutakoak"));
        assertEquals(3, JsonLaguntzailea.intLortu(stats, "irabazitakoak"));
        assertEquals(75.0, JsonLaguntzailea.doubleLortu(stats, "garaipenEhunekoa"), 0.01);
        assertEquals(1, JsonLaguntzailea.intLortu(stats, "unekoBolada"));
        assertEquals(2, JsonLaguntzailea.intLortu(stats, "boladaMaximoa"));
    }

    @Test
    void ek06_bilatuEtaDesaktibatuErabiltzailea() {
        Path fitxategia = tempDir.resolve("iraunkorra.txt");
        Jokoa jokoa1 = new Jokoa(DBKS.sortuProbaInstantzia(fitxategia));

        String bilaketa = jokoa1.bilatuErabiltzaileak("ika");
        List<Map<String, String>> zerrenda = JsonLaguntzailea.erabiltzaileZerrendaLortu(bilaketa);
        assertEquals(1, zerrenda.size());
        assertEquals("ikasle", zerrenda.get(0).get("erabiltzaile_izena"));

        assertFalse(JsonLaguntzailea.booleanLortu(
                jokoa1.desaktibatuErabiltzailea("admin"), "arrakasta"));
        assertTrue(JsonLaguntzailea.booleanLortu(
                jokoa1.desaktibatuErabiltzailea("ikasle"), "arrakasta"));

        Jokoa jokoa2 = new Jokoa(DBKS.sortuProbaInstantzia(fitxategia));
        String saioa = jokoa2.identifikatu("ikasle", "Ikasle123!");
        assertFalse(JsonLaguntzailea.booleanLortu(saioa, "arrakasta"));
        assertEquals("Zure kontua desaktibatuta dago",
                JsonLaguntzailea.balioaLortu(saioa, "errorea"));
    }

    @Test
    void erabiltzaileaEtaDbksLiteralExecSql() {
        Erabiltzailea e = new Erabiltzailea("jon", "jon@ehu.eus", "Jon12345", false, true);
        assertTrue(e.pasahitzaBalioztatu("Jon12345"));
        e.setPasahitza("Berria123");
        e.setAktibo(false);
        assertTrue(e.pasahitzaBalioztatu("Berria123"));
        assertFalse(e.isAktibo());

        DBKS dbks = DBKS.sortuProbaInstantzia(tempDir.resolve("sql_proba.txt"));
        dbks.execSQL("INSERT INTO ERABILTZAILEA (erabiltzaile_izena, posta_elektronikoa, pasahitza, administratzailea_da, aktibo_dago) VALUES ('proba', 'proba@ehu.eus', 'Proba1234', 0, 1)");
        SQLEmaitza res = dbks.execSQL("SELECT pasahitza, aktibo_dago FROM ERABILTZAILEA WHERE erabiltzaile_izena = 'proba'");
        assertTrue(res.next());
        assertEquals("Proba1234", res.getString("pasahitza"));
        assertTrue(res.getBoolean("aktibo_dago"));

        dbks.execSQL("UPDATE ERABILTZAILEA SET aktibo_dago = 0 WHERE erabiltzaile_izena = 'proba'");
        SQLEmaitza res2 = dbks.execSQL("SELECT aktibo_dago FROM ERABILTZAILEA WHERE erabiltzaile_izena = 'proba'");
        assertTrue(res2.next());
        assertFalse(res2.getBoolean("aktibo_dago"));
    }

    @Test
    void interfazeakSortuEtaEguneratu() throws Exception {
        Jokoa jokoa = sortuJokoa();
        Dictionary hiztegia = new Dictionary();

        SwingUtilities.invokeAndWait(() -> {
            EI_Hasiera eiHasiera = new EI_Hasiera();
            EI_Identifikatu eiIdentifikatu = new EI_Identifikatu(jokoa, eiHasiera);
            EI_Erregistratu eiErregistratu = new EI_Erregistratu(jokoa, eiHasiera);
            EI_PasahitzaBerreskuratu eiBerreskuratu =
                    new EI_PasahitzaBerreskuratu(jokoa, eiHasiera, eiIdentifikatu);
            EI_MenuNagusia eiMenuNagusia = new EI_MenuNagusia(jokoa, hiztegia);
            EI_Profila eiProfila = new EI_Profila(jokoa);
            EI_PasahitzaAldatu eiPasahitzaAldatu = new EI_PasahitzaAldatu(jokoa);
            EI_ErabiltzaileenKudeaketa eiKudeaketa = new EI_ErabiltzaileenKudeaketa(jokoa);

            eiHasiera.setNabigazioa(eiIdentifikatu, eiErregistratu, eiBerreskuratu);
            eiMenuNagusia.setNabigazioa(eiProfila, eiKudeaketa);
            eiProfila.setEiPasahitzaAldatu(eiPasahitzaAldatu);
            jokoa.setEiHasiera(eiHasiera);
            jokoa.setEiMenuNagusia(eiMenuNagusia);
            jokoa.setEiProfila(eiProfila);

            jokoa.hasieratuSaioa("admin", true);
            eiProfila.bistaratuEstatistikak(jokoa.getErabiltzaileEstatistikak("admin"));
            eiKudeaketa.eguneratuErabiltzaileZerrenda(jokoa.bilatuErabiltzaileak(""));

            eiHasiera.dispose();
            eiIdentifikatu.dispose();
            eiErregistratu.dispose();
            eiBerreskuratu.dispose();
            eiMenuNagusia.dispose();
            eiProfila.dispose();
            eiPasahitzaAldatu.dispose();
            eiKudeaketa.dispose();
        });
    }
}
