package eus.ehu.adsi.wordle;

public class EstatistikaKudeatzailea {

    private final DBKS dbks;

    public EstatistikaKudeatzailea() {
        this(DBKS.getInstance());
    }

    public EstatistikaKudeatzailea(DBKS dbks) {
        this.dbks = dbks;
    }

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
                    if (unekoBolada > boladaMaximoa) {
                        boladaMaximoa = unekoBolada;
                    }
                } else {
                    unekoBolada = 0;
                }
            }
        }

        return kalkulatuEstatistikak(jokatutakoak, irabazitakoak, unekoBolada, boladaMaximoa);
    }

    public String kalkulatuEstatistikak(int jokatutakoak, int irabazitakoak,
                                        int unekoBolada, int boladaMaximoa) {
        double ehunekoa = 0.0;
        if (jokatutakoak > 0) {
            ehunekoa = Math.round(((irabazitakoak * 100.0) / jokatutakoak) * 100.0) / 100.0;
        }

        return "{\"jokatutakoak\":" + jokatutakoak
                + ",\"irabazitakoak\":" + irabazitakoak
                + ",\"garaipenEhunekoa\":" + ehunekoa
                + ",\"unekoBolada\":" + unekoBolada
                + ",\"boladaMaximoa\":" + boladaMaximoa + "}";
    }

    public void gordePartida(String izena, boolean asmatuta, int saiakerak, String helburua) {
        if (izena == null || izena.isBlank()) {
            return;
        }
        dbks.execSQL(
                "INSERT INTO PARTIDA (asmatuta_izan_da, erabilitako_saiakera_kopurua, erabiltzaile_izena, modua_izena, helburua_hitza) VALUES (?, ?, ?, ?, ?)",
                asmatuta, saiakerak, izena.trim(), "Klasikoa", helburua == null ? "" : helburua);
    }
}
