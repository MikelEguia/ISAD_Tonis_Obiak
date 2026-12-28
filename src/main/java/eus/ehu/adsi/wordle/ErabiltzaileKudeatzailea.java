package eus.ehu.adsi.wordle;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;
import java.util.regex.Pattern;

/**
 * Erabiltzaileen erregistroa, identifikazioa, pasahitzaren kudeaketa eta
 * administratzailearen desaktibazioa kudeatzen dituen kontrol-klasea (<<control>>).
 */
public class ErabiltzaileKudeatzailea {

    private static final Pattern POSTA_EREDUA =
            Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final SecureRandom AUSAZKOA = new SecureRandom();
    private static final int KODEAREN_IRAUPENA_MINUTUTAN = 15;

    private final DBKS dbks;
    private final Map<String, BerreskuratzeKodea> berreskuratzeKodeak = new ConcurrentHashMap<>();
    private BiConsumer<String, String> emailIgorleaEntzulea;

    public ErabiltzaileKudeatzailea() {
        this(DBKS.getInstance());
    }

    public ErabiltzaileKudeatzailea(DBKS dbks) {
        this.dbks = dbks;
    }

    public void setEmailIgorleaEntzulea(BiConsumer<String, String> entzulea) {
        this.emailIgorleaEntzulea = entzulea;
    }

    /**
     * EK-01: Erabiltzaile berria erregistratzen du.
     * Itzulera JSON: { "arrakasta": boolean, "administratzailea_da": boolean, "errorea": string | null }
     */
    public String erregistratu(String posta, String izena, String pass) {
        String postaGarbia = posta == null ? "" : posta.trim();
        String izenGarbia = izena == null ? "" : izena.trim();
        String passBalioa = pass == null ? "" : pass;

        if (izenGarbia.isEmpty() || postaGarbia.isEmpty() || passBalioa.isEmpty()) {
            return sortuAuthJson(false, false, "Eremu guztiak bete behar dira");
        }

        if (!POSTA_EREDUA.matcher(postaGarbia).matches()) {
            return sortuAuthJson(false, false, "Posta elektronikoaren formatua ez da zuzena");
        }

        if (!balioztatuPasahitza(passBalioa)) {
            return sortuAuthJson(false, false,
                    "Pasahitzak ez ditu segurtasun-baldintzak betetzen");
        }

        SQLEmaitza emaitzaIzena = dbks.execSQL(
                "SELECT erabiltzaile_izena FROM ERABILTZAILEA WHERE erabiltzaile_izena = ?",
                izenGarbia);
        if (emaitzaIzena.next()) {
            return sortuAuthJson(false, false, "Erabiltzaile-izena jada erregistratuta dago");
        }

        SQLEmaitza emaitzaPosta = dbks.execSQL(
                "SELECT erabiltzaile_izena FROM ERABILTZAILEA WHERE posta_elektronikoa = ?",
                postaGarbia);
        if (emaitzaPosta.next()) {
            return sortuAuthJson(false, false, "Posta elektroniko hori jada erregistratuta dago");
        }

        dbks.execSQL(
                "INSERT INTO ERABILTZAILEA (erabiltzaile_izena, posta_elektronikoa, pasahitza, administratzailea_da, aktibo_dago) VALUES (?, ?, ?, 0, 1)",
                izenGarbia, postaGarbia, passBalioa, false, true);

        return sortuAuthJson(true, false, null);
    }

    /**
     * Pasahitzaren segurtasun-baldintzak egiaztatzen ditu:
     * gutxienez 8 karaktere, letra larri bat, letra xehe bat eta zenbaki bat.
     */
    public boolean balioztatuPasahitza(String pass) {
        if (pass == null || pass.length() < 8) {
            return false;
        }
        boolean larria = false;
        boolean xehea = false;
        boolean zenbakia = false;
        for (int i = 0; i < pass.length(); i++) {
            char c = pass.charAt(i);
            if (Character.isUpperCase(c)) {
                larria = true;
            } else if (Character.isLowerCase(c)) {
                xehea = true;
            } else if (Character.isDigit(c)) {
                zenbakia = true;
            }
        }
        return larria && xehea && zenbakia;
    }

    /**
     * EK-02: Erabiltzailea autentifikatzen du.
     * Itzulera JSON: { "arrakasta": boolean, "administratzailea_da": boolean, "errorea": string | null }
     */
    public String identifikatu(String izena, String pass) {
        String izenGarbia = izena == null ? "" : izena.trim();
        String passBalioa = pass == null ? "" : pass;

        if (izenGarbia.isEmpty() || passBalioa.isEmpty()) {
            return sortuAuthJson(false, false, "Erabiltzailea eta pasahitza sartu behar dira");
        }

        SQLEmaitza emaitza = dbks.execSQL(
                "SELECT pasahitza, aktibo_dago, administratzailea_da FROM ERABILTZAILEA WHERE erabiltzaile_izena = ?",
                izenGarbia);

        if (!emaitza.next()) {
            return sortuAuthJson(false, false, "Erabiltzailea edo pasahitza okerrak dira");
        }

        String dbPass = emaitza.getString("pasahitza");
        if (!passBalioa.equals(dbPass)) {
            return sortuAuthJson(false, false, "Erabiltzailea edo pasahitza okerrak dira");
        }

        boolean aktibo = emaitza.getBoolean("aktibo_dago");
        if (!aktibo) {
            return sortuAuthJson(false, false, "Zure kontua desaktibatuta dago");
        }

        boolean adminDa = emaitza.getBoolean("administratzailea_da");
        return sortuAuthJson(true, adminDa, null);
    }

    /**
     * EK-03 (1. fasea): Berreskuratze-kodea eskatzen eta bidaltzen du.
     * Itzulera JSON: { "bidalita": boolean, "errorea": string | null }
     */
    public String eskatuBerreskuratzeKodea(String posta) {
        String postaGarbia = posta == null ? "" : posta.trim();
        if (postaGarbia.isEmpty()) {
            return sortuBidalitaJson(false, "Posta elektronikoa sartu behar duzu");
        }

        SQLEmaitza emaitza = dbks.execSQL(
                "SELECT erabiltzaile_izena FROM ERABILTZAILEA WHERE posta_elektronikoa = ?",
                postaGarbia);

        if (!emaitza.next()) {
            return sortuBidalitaJson(false,
                    "Ez da datu horrekin bat datorren konturik aurkitu");
        }

        String kodea = String.format("%06d", AUSAZKOA.nextInt(1_000_000));
        berreskuratzeKodeak.put(postaGarbia.toLowerCase(Locale.ROOT),
                new BerreskuratzeKodea(kodea, LocalDateTime.now().plusMinutes(KODEAREN_IRAUPENA_MINUTUTAN)));

        boolean bidalita = bidaliEmailKodea(postaGarbia, kodea);
        if (!bidalita) {
            return sortuBidalitaJson(false, "Ezin izan da berreskuratze-kodea bidali");
        }
        return sortuBidalitaJson(true, null);
    }

    /**
     * Berreskuratze-kodearen bidalketa simulatzen du mahaigaineko aplikazioan.
     */
    public boolean bidaliEmailKodea(String posta, String kodea) {
        if (posta == null || posta.isBlank() || kodea == null || kodea.isBlank()) {
            return false;
        }
        if (emailIgorleaEntzulea != null) {
            emailIgorleaEntzulea.accept(posta, kodea);
        }
        return true;
    }

    public boolean egiaztatuKodea(String posta, String kodea) {
        if (posta == null || kodea == null) {
            return false;
        }
        BerreskuratzeKodea gordea = berreskuratzeKodeak.get(posta.trim().toLowerCase(Locale.ROOT));
        if (gordea == null || gordea.erabilia) {
            return false;
        }
        if (LocalDateTime.now().isAfter(gordea.iraungitzeData)) {
            return false;
        }
        return gordea.kodea.equals(kodea.trim());
    }

    /** Azken bidalitako kodea itzultzen du (interfazean edo probetan erabiltzeko). */
    public String getAzkenKodea(String posta) {
        if (posta == null) {
            return null;
        }
        BerreskuratzeKodea gordea = berreskuratzeKodeak.get(posta.trim().toLowerCase(Locale.ROOT));
        return gordea == null ? null : gordea.kodea;
    }

    /**
     * EK-03 (2. fasea): Berreskuratze-kodea egiaztatu eta pasahitza berrezartzen du.
     * Itzulera JSON: { "arrakasta": boolean, "errorea": string | null }
     */
    public String berrezarriPasahitza(String posta, String kodea, String passBerria) {
        String postaGarbia = posta == null ? "" : posta.trim();
        if (!egiaztatuKodea(postaGarbia, kodea)) {
            return sortuEragiketaJson(false, "Berreskuratze-kodea okerra edo iraungita dago");
        }
        if (!balioztatuPasahitza(passBerria)) {
            return sortuEragiketaJson(false,
                    "Pasahitzak ez ditu segurtasun-baldintzak betetzen");
        }

        dbks.execSQL(
                "UPDATE ERABILTZAILEA SET pasahitza = ? WHERE posta_elektronikoa = ?",
                passBerria, postaGarbia);

        BerreskuratzeKodea gordea = berreskuratzeKodeak.get(postaGarbia.toLowerCase(Locale.ROOT));
        if (gordea != null) {
            gordea.erabilia = true;
        }
        return sortuEragiketaJson(true, null);
    }

    /**
     * EK-04: Erabiltzaile autentifikatuaren pasahitza aldatzen du.
     * Itzulera JSON: { "arrakasta": boolean, "errorea": string | null }
     */
    public String aldatuPasahitza(String izena, String passBerria) {
        String izenGarbia = izena == null ? "" : izena.trim();
        if (izenGarbia.isEmpty()) {
            return sortuEragiketaJson(false, "Ez dago saiorik hasita");
        }
        if (!balioztatuPasahitza(passBerria)) {
            return sortuEragiketaJson(false,
                    "Pasahitzak ez ditu segurtasun-baldintzak betetzen");
        }

        SQLEmaitza emaitza = dbks.execSQL(
                "SELECT erabiltzaile_izena FROM ERABILTZAILEA WHERE erabiltzaile_izena = ?",
                izenGarbia);
        if (!emaitza.next()) {
            return sortuEragiketaJson(false, "Erabiltzailea ez da existitzen");
        }

        dbks.execSQL(
                "UPDATE ERABILTZAILEA SET pasahitza = ? WHERE erabiltzaile_izena = ?",
                passBerria, izenGarbia);

        return sortuEragiketaJson(true, null);
    }

    /**
     * EK-06: Erabiltzaileak izenaren arabera bilatzen ditu.
     * Itzulera JSON: { "erabiltzaileak": [ { "erabiltzaile_izena", "posta_elektronikoa", "aktibo_dago", "administratzailea_da" } ] }
     */
    public String bilatuErabiltzaileak(String iragazkia) {
        String garbia = iragazkia == null ? "" : iragazkia.trim();
        SQLEmaitza emaitza = dbks.execSQL(
                "SELECT erabiltzaile_izena, posta_elektronikoa, aktibo_dago, administratzailea_da FROM ERABILTZAILEA WHERE erabiltzaile_izena LIKE ?",
                "%" + garbia + "%");

        List<Map<String, Object>> zerrenda = new ArrayList<>();
        while (emaitza.next()) {
            Map<String, Object> erabiltzailea = new LinkedHashMap<>();
            erabiltzailea.put("erabiltzaile_izena", emaitza.getString("erabiltzaile_izena"));
            erabiltzailea.put("posta_elektronikoa", emaitza.getString("posta_elektronikoa"));
            erabiltzailea.put("aktibo_dago", emaitza.getBoolean("aktibo_dago"));
            erabiltzailea.put("administratzailea_da", emaitza.getBoolean("administratzailea_da"));
            zerrenda.add(erabiltzailea);
        }

        Map<String, Object> erantzuna = new LinkedHashMap<>();
        erantzuna.put("erabiltzaileak", zerrenda);
        return JsonLaguntzailea.objektuaSortu(erantzuna);
    }

    /**
     * EK-06: Erabiltzaile baten kontua desaktibatzen du.
     * Itzulera JSON: { "arrakasta": boolean, "errorea": string | null }
     */
    public String desaktibatuErabiltzailea(String izena) {
        String izenGarbia = izena == null ? "" : izena.trim();
        if (izenGarbia.isEmpty()) {
            return sortuEragiketaJson(false, "Erabiltzaile bat hautatu behar da");
        }

        SQLEmaitza emaitza = dbks.execSQL(
                "SELECT aktibo_dago, administratzailea_da FROM ERABILTZAILEA WHERE erabiltzaile_izena = ?",
                izenGarbia);
        if (!emaitza.next()) {
            return sortuEragiketaJson(false, "Erabiltzailea ez da existitzen");
        }
        if (emaitza.getBoolean("administratzailea_da")) {
            return sortuEragiketaJson(false, "Administratzaile kontua ezin da desaktibatu");
        }
        if (!emaitza.getBoolean("aktibo_dago")) {
            return sortuEragiketaJson(false, "Erabiltzaile hori dagoeneko desaktibatuta dago");
        }

        dbks.execSQL(
                "UPDATE ERABILTZAILEA SET aktibo_dago = 0 WHERE erabiltzaile_izena = ?",
                0, izenGarbia);

        return sortuEragiketaJson(true, null);
    }

    public String getPostaElektronikoa(String izena) {
        if (izena == null || izena.isBlank()) {
            return "";
        }
        SQLEmaitza emaitza = dbks.execSQL(
                "SELECT posta_elektronikoa FROM ERABILTZAILEA WHERE erabiltzaile_izena = ?",
                izena.trim());
        return emaitza.next() ? emaitza.getString("posta_elektronikoa") : "";
    }

    private static String sortuAuthJson(boolean arrakasta, boolean adminDa, String errorea) {
        Map<String, Object> mapa = new LinkedHashMap<>();
        mapa.put("arrakasta", arrakasta);
        mapa.put("administratzailea_da", adminDa);
        mapa.put("errorea", errorea);
        return JsonLaguntzailea.objektuaSortu(mapa);
    }

    private static String sortuBidalitaJson(boolean bidalita, String errorea) {
        Map<String, Object> mapa = new LinkedHashMap<>();
        mapa.put("bidalita", bidalita);
        mapa.put("errorea", errorea);
        return JsonLaguntzailea.objektuaSortu(mapa);
    }

    private static String sortuEragiketaJson(boolean arrakasta, String errorea) {
        Map<String, Object> mapa = new LinkedHashMap<>();
        mapa.put("arrakasta", arrakasta);
        mapa.put("errorea", errorea);
        return JsonLaguntzailea.objektuaSortu(mapa);
    }

    private static final class BerreskuratzeKodea {
        final String kodea;
        final LocalDateTime iraungitzeData;
        boolean erabilia;

        BerreskuratzeKodea(String kodea, LocalDateTime iraungitzeData) {
            this.kodea = kodea;
            this.iraungitzeData = iraungitzeData;
        }
    }
}
