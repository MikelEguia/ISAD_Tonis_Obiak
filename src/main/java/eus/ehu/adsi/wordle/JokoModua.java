package eus.ehu.adsi.wordle;

/**
 * 2. funtzionalitatea («Joko moduak»): erabiltzaileak partida hasi aurretik
 * aukeratu ditzakeen joko moduak.
 *
 * Domeinuaren ereduko JokoModua entitateari dagokio (izena, hitzaren_luzera
 * eta gehienezko_saiakera_kopurua_totala).
 */
public enum JokoModua {

    KLASIKOA(
            "Klasikoa",
            "5 letrako hitz bat asmatu behar da 6 saiakeratan. "
                    + "Berdea: letra posizio zuzenean; horia: hitzean dago baina "
                    + "beste posizio batean; grisa: ez dago hitzean.",
            5, 6),

    ZAILA(
            "Zaila",
            "Klasikoa bezala, baina lortutako letra horiak eta berdeak "
                    + "hurrengo saiakeretan erabili behar dira. Berdeak posizio "
                    + "berean egon behar dira.",
            5, 6),

    ALDERANTZIZKOA(
            "Alderantzizkoa",
            "Ausazko hitz bat eta hurrengo hitzaren koloreak ematen dira; "
                    + "kolore horiek sortzen dituen hitza asmatu behar da.",
            5, 6);

    private final String izena;
    private final String deskribapena;
    private final int hitzarenLuzera;
    private final int gehienezkoSaiakerak;

    JokoModua(String izena, String deskribapena, int hitzarenLuzera, int gehienezkoSaiakerak) {
        this.izena = izena;
        this.deskribapena = deskribapena;
        this.hitzarenLuzera = hitzarenLuzera;
        this.gehienezkoSaiakerak = gehienezkoSaiakerak;
    }

    public String izena() {
        return izena;
    }

    public String deskribapena() {
        return deskribapena;
    }

    public int hitzarenLuzera() {
        return hitzarenLuzera;
    }

    public int gehienezkoSaiakerak() {
        return gehienezkoSaiakerak;
    }

    @Override
    public String toString() {
        return izena;
    }
}
