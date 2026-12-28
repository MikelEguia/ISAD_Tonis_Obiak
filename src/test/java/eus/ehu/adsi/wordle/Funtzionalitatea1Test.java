package eus.ehu.adsi.wordle;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class Funtzionalitatea1Test {

    @TempDir
    Path tempDir;

    private Jokoa sortuJokoa() {
        DBKS dbks = DBKS.sortuProbaInstantzia(tempDir.resolve("test_db.json"));
        return new Jokoa(dbks);
    }

    @Test
    void ek01_erregistratuEtaSaioaHasiArrakastatsua() {
        Jokoa jokoa = sortuJokoa();

        String json = jokoa.erregistratu("ane@ehu.eus", "ane", "Pasahitza1");
        Map<String, Object> erantzuna = JsonLaguntzailea.objektuaParseatu(json);

        assertTrue(JsonLaguntzailea.getBoolean(erantzuna, "arrakasta"));
        assertFalse(JsonLaguntzailea.getBoolean(erantzuna, "administratzailea_da"));
        assertNull(JsonLaguntzailea.getString(erantzuna, "errorea"));

        jokoa.hasieratuSaioa("ane", false);
        assertEquals("ane", jokoa.getUnekoErabiltzailea());
        assertFalse(jokoa.isAdministratzaileaDa());
    }

    @Test
    void ek01_erregistratuIzenaBadagoEtaPasahitzEzSegurua() {
        Jokoa jokoa = sortuJokoa();

        Map<String, Object> passOkerra = JsonLaguntzailea.objektuaParseatu(
                jokoa.erregistratu("ane@ehu.eus", "ane", "1234"));
        assertFalse(JsonLaguntzailea.getBoolean(passOkerra, "arrakasta"));
        assertNotNull(JsonLaguntzailea.getString(passOkerra, "errorea"));

        assertTrue(JsonLaguntzailea.getBoolean(
                JsonLaguntzailea.objektuaParseatu(
                        jokoa.erregistratu("ane@ehu.eus", "ane", "Pasahitza1")),
                "arrakasta"));

        Map<String, Object> izenaBadago = JsonLaguntzailea.objektuaParseatu(
                jokoa.erregistratu("beste@ehu.eus", "ane", "Pasahitza1"));
        assertFalse(JsonLaguntzailea.getBoolean(izenaBadago, "arrakasta"));
        assertEquals("Erabiltzaile-izena jada erregistratuta dago",
                JsonLaguntzailea.getString(izenaBadago, "errorea"));
    }

    @Test
    void ek02_identifikatuAdminEtaErabiltzaileaEtaErroreak() {
        Jokoa jokoa = sortuJokoa();

        Map<String, Object> adminOk = JsonLaguntzailea.objektuaParseatu(
                jokoa.identifikatu("admin", "Admin123!"));
        assertTrue(JsonLaguntzailea.getBoolean(adminOk, "arrakasta"));
        assertTrue(JsonLaguntzailea.getBoolean(adminOk, "administratzailea_da"));

        Map<String, Object> ikasleOk = JsonLaguntzailea.objektuaParseatu(
                jokoa.identifikatu("ikasle", "Ikasle123!"));
        assertTrue(JsonLaguntzailea.getBoolean(ikasleOk, "arrakasta"));
        assertFalse(JsonLaguntzailea.getBoolean(ikasleOk, "administratzailea_da"));

        Map<String, Object> kredentzialOkerrak = JsonLaguntzailea.objektuaParseatu(
                jokoa.identifikatu("ikasle", "Txarra123"));
        assertFalse(JsonLaguntzailea.getBoolean(kredentzialOkerrak, "arrakasta"));
        assertEquals("Erabiltzailea edo pasahitza okerrak dira",
                JsonLaguntzailea.getString(kredentzialOkerrak, "errorea"));

        Map<String, Object> ezDaExistitzen = JsonLaguntzailea.objektuaParseatu(
                jokoa.identifikatu("ezezaguna", "Pasahitza1"));
        assertFalse(JsonLaguntzailea.getBoolean(ezDaExistitzen, "arrakasta"));
    }

    @Test
    void ek03_pasahitzaBerreskuratuFluxuOsoaEtaErroreak() {
        Jokoa jokoa = sortuJokoa();

        Map<String, Object> postaEz = JsonLaguntzailea.objektuaParseatu(
                jokoa.eskatuBerreskuratzeKodea("ezdago@ehu.eus"));
        assertFalse(JsonLaguntzailea.getBoolean(postaEz, "bidalita"));

        Map<String, Object> bidalita = JsonLaguntzailea.objektuaParseatu(
                jokoa.eskatuBerreskuratzeKodea("ikasle@ehu.eus"));
        assertTrue(JsonLaguntzailea.getBoolean(bidalita, "bidalita"));

        String kodea = jokoa.getErabiltzaileKudeatzailea().getAzkenKodea("ikasle@ehu.eus");
        assertNotNull(kodea);
        assertEquals(6, kodea.length());

        Map<String, Object> kodeOkerra = JsonLaguntzailea.objektuaParseatu(
                jokoa.berrezarriPasahitza("ikasle@ehu.eus", "000000", "Berria123!"));
        assertFalse(JsonLaguntzailea.getBoolean(kodeOkerra, "arrakasta"));

        Map<String, Object> berrezarria = JsonLaguntzailea.objektuaParseatu(
                jokoa.berrezarriPasahitza("ikasle@ehu.eus", kodea, "Berria123!"));
        assertTrue(JsonLaguntzailea.getBoolean(berrezarria, "arrakasta"));

        assertTrue(JsonLaguntzailea.getBoolean(
                JsonLaguntzailea.objektuaParseatu(jokoa.identifikatu("ikasle", "Berria123!")),
                "arrakasta"));

        // Kodea behin erabili ondoren ezin da berriro erabili
        assertFalse(JsonLaguntzailea.getBoolean(
                JsonLaguntzailea.objektuaParseatu(
                        jokoa.berrezarriPasahitza("ikasle@ehu.eus", kodea, "BesteBat123!")),
                "arrakasta"));
    }

    @Test
    void ek04_aldatuPasahitzaBaldintzekin() {
        Jokoa jokoa = sortuJokoa();

        Map<String, Object> ahula = JsonLaguntzailea.objektuaParseatu(
                jokoa.aldatuPasahitza("ikasle", "ahula"));
        assertFalse(JsonLaguntzailea.getBoolean(ahula, "arrakasta"));

        Map<String, Object> ondo = JsonLaguntzailea.objektuaParseatu(
                jokoa.aldatuPasahitza("ikasle", "PasahitzBerria1"));
        assertTrue(JsonLaguntzailea.getBoolean(ondo, "arrakasta"));

        assertTrue(JsonLaguntzailea.getBoolean(
                JsonLaguntzailea.objektuaParseatu(jokoa.identifikatu("ikasle", "PasahitzBerria1")),
                "arrakasta"));
    }

    @Test
    void ek05_estatistikakZeroEtaBoladenKalkulua() {
        Jokoa jokoa = sortuJokoa();
        jokoa.erregistratu("mikel@ehu.eus", "mikel", "Mikel1234");
        jokoa.hasieratuSaioa("mikel", false);

        Map<String, Object> hasieraStats = JsonLaguntzailea.objektuaParseatu(
                jokoa.getErabiltzaileEstatistikak("mikel"));
        assertEquals(0, JsonLaguntzailea.getInt(hasieraStats, "jokatutakoak"));
        assertEquals(0, JsonLaguntzailea.getInt(hasieraStats, "irabazitakoak"));
        assertEquals(0.0, JsonLaguntzailea.getDouble(hasieraStats, "garaipenEhunekoa"), 0.01);
        assertEquals(0, JsonLaguntzailea.getInt(hasieraStats, "unekoBolada"));
        assertEquals(0, JsonLaguntzailea.getInt(hasieraStats, "boladaMaximoa"));

        // 2 irabazi, 1 galdu, 1 irabazi -> jokatutakoak=4, irabazitakoak=3, %75, uneko=1, max=2
        jokoa.gordePartida(true, 3, "PERRO");
        jokoa.gordePartida(true, 4, "CASAS");
        jokoa.gordePartida(false, 6, "LIBRO");
        jokoa.gordePartida(true, 2, "GATOS");

        Map<String, Object> stats = JsonLaguntzailea.objektuaParseatu(
                jokoa.getErabiltzaileEstatistikak("mikel"));
        assertEquals(4, JsonLaguntzailea.getInt(stats, "jokatutakoak"));
        assertEquals(3, JsonLaguntzailea.getInt(stats, "irabazitakoak"));
        assertEquals(75.0, JsonLaguntzailea.getDouble(stats, "garaipenEhunekoa"), 0.01);
        assertEquals(1, JsonLaguntzailea.getInt(stats, "unekoBolada"));
        assertEquals(2, JsonLaguntzailea.getInt(stats, "boladaMaximoa"));
    }

    @Test
    void ek06_bilatuEtaDesaktibatuErabiltzaileaEtaIraunkortasuna() {
        Path dbFitxategia = tempDir.resolve("iraunkorra.json");
        Jokoa jokoa1 = new Jokoa(DBKS.sortuProbaInstantzia(dbFitxategia));

        Map<String, Object> bilaketa = JsonLaguntzailea.objektuaParseatu(
                jokoa1.bilatuErabiltzaileak("ika"));
        List<Map<String, Object>> zerrenda = JsonLaguntzailea.getObjectList(bilaketa, "erabiltzaileak");
        assertEquals(1, zerrenda.size());
        assertEquals("ikasle", JsonLaguntzailea.getString(zerrenda.get(0), "erabiltzaile_izena"));

        Map<String, Object> adminDesaktibatu = JsonLaguntzailea.objektuaParseatu(
                jokoa1.desaktibatuErabiltzailea("admin"));
        assertFalse(JsonLaguntzailea.getBoolean(adminDesaktibatu, "arrakasta"));

        Map<String, Object> desaktibatua = JsonLaguntzailea.objektuaParseatu(
                jokoa1.desaktibatuErabiltzailea("ikasle"));
        assertTrue(JsonLaguntzailea.getBoolean(desaktibatua, "arrakasta"));

        // Beste DBKS instantzia batek fitxategitik egoera berdina kargatu behar du
        Jokoa jokoa2 = new Jokoa(DBKS.sortuProbaInstantzia(dbFitxategia));
        Map<String, Object> saioaUkatuta = JsonLaguntzailea.objektuaParseatu(
                jokoa2.identifikatu("ikasle", "Ikasle123!"));
        assertFalse(JsonLaguntzailea.getBoolean(saioaUkatuta, "arrakasta"));
        assertEquals("Zure kontua desaktibatuta dago",
                JsonLaguntzailea.getString(saioaUkatuta, "errorea"));
    }

    @Test
    void erabiltzaileaEntitateaMetodoak() {
        Erabiltzailea e = new Erabiltzailea("jon", "jon@ehu.eus", "Jon12345", false, true);
        assertEquals("jon", e.getErabiltzaileIzena());
        assertEquals("jon@ehu.eus", e.getPostaElektronikoa());
        assertEquals("Jon12345", e.getPasahitza());
        assertFalse(e.isAdministratzailea());
        assertTrue(e.isAktibo());
        assertTrue(e.pasahitzaBalioztatu("Jon12345"));
        assertFalse(e.pasahitzaBalioztatu("Okerra"));

        e.setPasahitza("Berria123");
        e.setAktibo(false);
        assertTrue(e.pasahitzaBalioztatu("Berria123"));
        assertFalse(e.isAktibo());
    }

    @Test
    void dbksLiteralExecSqlEtaSqlemaitza() {
        DBKS dbks = DBKS.sortuProbaInstantzia(tempDir.resolve("literal_db.json"));

        dbks.execSQL("INSERT INTO ERABILTZAILEA (erabiltzaile_izena, posta_elektronikoa, pasahitza, administratzailea_da, aktibo_dago) VALUES ('proba', 'proba@ehu.eus', 'Proba1234', 0, 1)");
        SQLEmaitza res = dbks.execSQL("SELECT pasahitza, aktibo_dago, administratzailea_da FROM ERABILTZAILEA WHERE erabiltzaile_izena = 'proba'");
        assertTrue(res.next());
        assertEquals("Proba1234", res.getString("pasahitza"));
        assertTrue(res.getBoolean("aktibo_dago"));
        assertFalse(res.getBoolean("administratzailea_da"));

        dbks.execSQL("UPDATE ERABILTZAILEA SET aktibo_dago = 0 WHERE erabiltzaile_izena = 'proba'");
        SQLEmaitza res2 = dbks.execSQL("SELECT aktibo_dago FROM ERABILTZAILEA WHERE erabiltzaile_izena = 'proba'");
        assertTrue(res2.next());
        assertFalse(res2.getBoolean("aktibo_dago"));
    }

    @Test
    void interfazeakEtaNabigazioaSortuEtaEguneratu() throws Exception {
        Jokoa jokoa = sortuJokoa();
        Dictionary hiztegia = new Dictionary();

        javax.swing.SwingUtilities.invokeAndWait(() -> {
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
