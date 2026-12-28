package eus.ehu.adsi.wordle;

/**
 * Domeinuko Erabiltzailea entitatea (Klase-diagramako <<entity>>).
 */
public class Erabiltzailea {

    private final String erabiltzaileIzena;
    private final String postaElektronikoa;
    private String pasahitza;
    private final boolean administratzaileaDa;
    private boolean aktiboDago;

    public Erabiltzailea(String erabiltzaileIzena, String postaElektronikoa,
                         String pasahitza, boolean administratzaileaDa, boolean aktiboDago) {
        this.erabiltzaileIzena = erabiltzaileIzena;
        this.postaElektronikoa = postaElektronikoa;
        this.pasahitza = pasahitza;
        this.administratzaileaDa = administratzaileaDa;
        this.aktiboDago = aktiboDago;
    }

    public boolean pasahitzaBalioztatu(String pass) {
        return pasahitza != null && pasahitza.equals(pass);
    }

    public String getErabiltzaileIzena() {
        return erabiltzaileIzena;
    }

    public String getPostaElektronikoa() {
        return postaElektronikoa;
    }

    public String getPasahitza() {
        return pasahitza;
    }

    public boolean isAdministratzailea() {
        return administratzaileaDa;
    }

    public boolean isAktibo() {
        return aktiboDago;
    }

    public void setPasahitza(String passBerria) {
        this.pasahitza = passBerria;
    }

    public void setAktibo(boolean egoera) {
        this.aktiboDago = egoera;
    }
}
