package eus.ehu.adsi.wordle;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Erabiltzailearen joko-estatistikak eta boladak kalkulatzen dituen kontrol-klasea (<<control>>).
 */
public class EstatistikaKudeatzailea {

    private final DBKS dbks;

    public EstatistikaKudeatzailea() {
        this(DBKS.getInstance());
    }

    public EstatistikaKudeatzailea(DBKS dbks) {
        this.dbks = dbks;
    }

    /**
     * EK-05: Erabiltzailearen partidak kronologikoki irakurri eta estatistikak kalkulatzen ditu.
     * Itzulera JSON: { "jokatutakoak": int, "irabazitakoak": int, "garaipenEhunekoa": float, "unekoBolada": int, "boladaMaximoa": int }
     */
    public String getErabiltzaileEstatistikak(String izena) {
        int jokatutakoak = 0;
        int irabazitakoak = 0;
        int unekoBolada = 0;
        int boladaMaximoa = 0;

        if (izena != null && !izena.isBlank()) {
            SQLEmaitza emaitza = dbks.execSQL(
                    "SELECT asmatuta_izan_da, data FROM PARTIDA WHERE erabiltzaile_izena = ? ORDER BY data ASC",
                    izena.trim());

            while (emaitza.next()) {
                boolean asmatuta = emaitza.getBoolean("asmatuta_izan_da");
                jokatutakoak++;
                if (asmatuta) {
                    irabazitakoak++;
                    unekoBolada++;
                    boladaMaximoa = Math.max(boladaMaximoa, unekoBolada);
                } else {
                    unekoBolada = 0;
                }
            }
        }

        return kalkulatuEstatistikak(jokatutakoak, irabazitakoak, unekoBolada, boladaMaximoa);
    }

    /**
     * Partida-kopuruetatik garaipenen ehunekoa kalkulatu eta JSON egitura sortzen du.
     */
    public String kalkulatuEstatistikak(int jokatutakoak, int irabazitakoak,
                                        int unekoBolada, int boladaMaximoa) {
        double garaipenEhunekoa = (jokatutakoak > 0)
                ? Math.round(((irabazitakoak * 100.0) / jokatutakoak) * 100.0) / 100.0
                : 0.0;

        Map<String, Object> mapa = new LinkedHashMap<>();
        mapa.put("jokatutakoak", jokatutakoak);
        mapa.put("irabazitakoak", irabazitakoak);
        mapa.put("garaipenEhunekoa", garaipenEhunekoa);
        mapa.put("unekoBolada", unekoBolada);
        mapa.put("boladaMaximoa", boladaMaximoa);
        return JsonLaguntzailea.objektuaSortu(mapa);
    }

    /**
     * Amaitutako Wordle partida PARTIDA taulan gordetzen du estatistikak denbora errealean eguneratzeko.
     */
    public void gordePartida(String izena, boolean asmatuta, int saiakerak, String helburua) {
        if (izena == null || izena.isBlank()) {
            return;
        }
        dbks.execSQL(
                "INSERT INTO PARTIDA (asmatuta_izan_da, erabilitako_saiakera_kopurua, erabiltzaile_izena, modua_izena, helburua_hitza) VALUES (?, ?, ?, ?, ?)",
                asmatuta, saiakerak, izena.trim(), "Klasikoa", helburua == null ? "" : helburua);
    }
}
