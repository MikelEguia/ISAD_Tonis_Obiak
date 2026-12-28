package eus.ehu.adsi.wordle;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class ErabiltzaileKudeatzailea {

    private final DBKS dbks;
    private final Map<String, String> berreskuratzeKodeak = new HashMap<>();
    private final Random ausazkoa = new Random();

    public ErabiltzaileKudeatzailea() {
        this(DBKS.getInstance());
    }

    public ErabiltzaileKudeatzailea(DBKS dbks) {
        this.dbks = dbks;
    }

    public String erregistratu(String posta, String izena, String pass) {
        String postaGarbia = posta == null ? "" : posta.trim();
        String izenGarbia = izena == null ? "" : izena.trim();
        String passBalioa = pass == null ? "" : pass;

        if (izenGarbia.isEmpty() || postaGarbia.isEmpty() || passBalioa.isEmpty()) {
            return authJson(false, false, "Eremu guztiak bete behar dira");
        }
        if (izenGarbia.contains("|") || postaGarbia.contains("|") || passBalioa.contains("|")) {
            return authJson(false, false, "Ezin da '|' karakterea erabili");
        }
        if (!postaGarbia.contains("@") || !postaGarbia.contains(".")) {
            return authJson(false, false, "Posta elektronikoaren formatua ez da zuzena");
        }
        if (!balioztatuPasahitza(passBalioa)) {
            return authJson(false, false, "Pasahitzak ez ditu segurtasun-baldintzak betetzen");
        }

        SQLEmaitza emaitzaIzena = dbks.execSQL(
                "SELECT erabiltzaile_izena FROM ERABILTZAILEA WHERE erabiltzaile_izena = ?",
                izenGarbia);
        if (emaitzaIzena.next()) {
            return authJson(false, false, "Erabiltzaile-izena jada erregistratuta dago");
        }

        SQLEmaitza emaitzaPosta = dbks.execSQL(
                "SELECT erabiltzaile_izena FROM ERABILTZAILEA WHERE posta_elektronikoa = ?",
                postaGarbia);
        if (emaitzaPosta.next()) {
            return authJson(false, false, "Posta elektroniko hori jada erregistratuta dago");
        }

        dbks.execSQL(
                "INSERT INTO ERABILTZAILEA (erabiltzaile_izena, posta_elektronikoa, pasahitza, administratzailea_da, aktibo_dago) VALUES (?, ?, ?, 0, 1)",
                izenGarbia, postaGarbia, passBalioa, 0, 1);

        return authJson(true, false, null);
    }

    // Gutxienez 8 karaktere, letra larri 1, letra xehe 1 eta zenbaki 1
    public boolean balioztatuPasahitza(String pass) {
        if (pass == null || pass.length() < 8 || pass.contains("|")) {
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

    public String identifikatu(String izena, String pass) {
        String izenGarbia = izena == null ? "" : izena.trim();
        String passBalioa = pass == null ? "" : pass;

        if (izenGarbia.isEmpty() || passBalioa.isEmpty()) {
            return authJson(false, false, "Erabiltzailea eta pasahitza sartu behar dira");
        }

        SQLEmaitza emaitza = dbks.execSQL(
                "SELECT pasahitza, aktibo_dago, administratzailea_da FROM ERABILTZAILEA WHERE erabiltzaile_izena = ?",
                izenGarbia);

        if (!emaitza.next()) {
            return authJson(false, false, "Erabiltzailea edo pasahitza okerrak dira");
        }

        String dbPass = emaitza.getString("pasahitza");
        if (!passBalioa.equals(dbPass)) {
            return authJson(false, false, "Erabiltzailea edo pasahitza okerrak dira");
        }

        boolean aktibo = emaitza.getBoolean("aktibo_dago");
        if (!aktibo) {
            return authJson(false, false, "Zure kontua desaktibatuta dago");
        }

        boolean adminDa = emaitza.getBoolean("administratzailea_da");
        return authJson(true, adminDa, null);
    }

    public String eskatuBerreskuratzeKodea(String posta) {
        String postaGarbia = posta == null ? "" : posta.trim();
        if (postaGarbia.isEmpty()) {
            return "{\"bidalita\":false,\"errorea\":\"Posta elektronikoa sartu behar duzu\"}";
        }

        SQLEmaitza emaitza = dbks.execSQL(
                "SELECT erabiltzaile_izena FROM ERABILTZAILEA WHERE posta_elektronikoa = ?",
                postaGarbia);

        if (!emaitza.next()) {
            return "{\"bidalita\":false,\"errorea\":\"Ez da datu horrekin bat datorren konturik aurkitu\"}";
        }

        String kodea = String.format("%06d", ausazkoa.nextInt(1000000));
        berreskuratzeKodeak.put(postaGarbia.toLowerCase(Locale.ROOT), kodea);
        bidaliEmailKodea(postaGarbia, kodea);

        return "{\"bidalita\":true,\"errorea\":null}";
    }

    public boolean bidaliEmailKodea(String posta, String kodea) {
        return posta != null && !posta.isBlank() && kodea != null && !kodea.isBlank();
    }

    public boolean egiaztatuKodea(String posta, String kodea) {
        if (posta == null || kodea == null) {
            return false;
        }
        String gordea = berreskuratzeKodeak.get(posta.trim().toLowerCase(Locale.ROOT));
        return gordea != null && gordea.equals(kodea.trim());
    }

    public String getAzkenKodea(String posta) {
        if (posta == null) {
            return null;
        }
        return berreskuratzeKodeak.get(posta.trim().toLowerCase(Locale.ROOT));
    }

    public String berrezarriPasahitza(String posta, String kodea, String passBerria) {
        String postaGarbia = posta == null ? "" : posta.trim();
        if (!egiaztatuKodea(postaGarbia, kodea)) {
            return eragiketaJson(false, "Berreskuratze-kodea okerra da");
        }
        if (!balioztatuPasahitza(passBerria)) {
            return eragiketaJson(false, "Pasahitzak ez ditu segurtasun-baldintzak betetzen");
        }

        dbks.execSQL(
                "UPDATE ERABILTZAILEA SET pasahitza = ? WHERE posta_elektronikoa = ?",
                passBerria, postaGarbia);

        berreskuratzeKodeak.remove(postaGarbia.toLowerCase(Locale.ROOT));
        return eragiketaJson(true, null);
    }

    public String aldatuPasahitza(String izena, String passBerria) {
        String izenGarbia = izena == null ? "" : izena.trim();
        if (izenGarbia.isEmpty()) {
            return eragiketaJson(false, "Ez dago saiorik hasita");
        }
        if (!balioztatuPasahitza(passBerria)) {
            return eragiketaJson(false, "Pasahitzak ez ditu segurtasun-baldintzak betetzen");
        }

        SQLEmaitza emaitza = dbks.execSQL(
                "SELECT erabiltzaile_izena FROM ERABILTZAILEA WHERE erabiltzaile_izena = ?",
                izenGarbia);
        if (!emaitza.next()) {
            return eragiketaJson(false, "Erabiltzailea ez da existitzen");
        }

        dbks.execSQL(
                "UPDATE ERABILTZAILEA SET pasahitza = ? WHERE erabiltzaile_izena = ?",
                passBerria, izenGarbia);

        return eragiketaJson(true, null);
    }

    public String bilatuErabiltzaileak(String iragazkia) {
        String garbia = iragazkia == null ? "" : iragazkia.trim();
        SQLEmaitza emaitza = dbks.execSQL(
                "SELECT erabiltzaile_izena, posta_elektronikoa, aktibo_dago, administratzailea_da FROM ERABILTZAILEA WHERE erabiltzaile_izena LIKE ?",
                "%" + garbia + "%");

        StringBuilder sb = new StringBuilder("{\"erabiltzaileak\":[");
        boolean lehena = true;
        while (emaitza.next()) {
            if (!lehena) {
                sb.append(',');
            }
            lehena = false;
            sb.append('{')
                    .append("\"erabiltzaile_izena\":").append(JsonLaguntzailea.testua(emaitza.getString("erabiltzaile_izena"))).append(',')
                    .append("\"posta_elektronikoa\":").append(JsonLaguntzailea.testua(emaitza.getString("posta_elektronikoa"))).append(',')
                    .append("\"aktibo_dago\":").append(emaitza.getBoolean("aktibo_dago")).append(',')
                    .append("\"administratzailea_da\":").append(emaitza.getBoolean("administratzailea_da"))
                    .append('}');
        }
        sb.append("]}");
        return sb.toString();
    }

    public String desaktibatuErabiltzailea(String izena) {
        String izenGarbia = izena == null ? "" : izena.trim();
        if (izenGarbia.isEmpty()) {
            return eragiketaJson(false, "Erabiltzaile bat hautatu behar da");
        }

        SQLEmaitza emaitza = dbks.execSQL(
                "SELECT aktibo_dago, administratzailea_da FROM ERABILTZAILEA WHERE erabiltzaile_izena = ?",
                izenGarbia);
        if (!emaitza.next()) {
            return eragiketaJson(false, "Erabiltzailea ez da existitzen");
        }
        if (emaitza.getBoolean("administratzailea_da")) {
            return eragiketaJson(false, "Administratzaile kontua ezin da desaktibatu");
        }
        if (!emaitza.getBoolean("aktibo_dago")) {
            return eragiketaJson(false, "Erabiltzaile hori dagoeneko desaktibatuta dago");
        }

        dbks.execSQL(
                "UPDATE ERABILTZAILEA SET aktibo_dago = 0 WHERE erabiltzaile_izena = ?",
                0, izenGarbia);

        return eragiketaJson(true, null);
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

    private String authJson(boolean arrakasta, boolean adminDa, String errorea) {
        return "{\"arrakasta\":" + arrakasta
                + ",\"administratzailea_da\":" + adminDa
                + ",\"errorea\":" + JsonLaguntzailea.testua(errorea) + "}";
    }

    private String eragiketaJson(boolean arrakasta, String errorea) {
        return "{\"arrakasta\":" + arrakasta
                + ",\"errorea\":" + JsonLaguntzailea.testua(errorea) + "}";
    }
}
