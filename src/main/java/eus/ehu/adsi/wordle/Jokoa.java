package eus.ehu.adsi.wordle;

/**
 * Sistemako fatxada nagusia (<<control - Facade>>).
 * Ikuspegien (:EI_*) eskaerak zentralizatzen ditu eta dagokion kudeatzaileari eskuordetzen dizkio.
 */
public class Jokoa {

    private final ErabiltzaileKudeatzailea erabiltzaileKudeatzailea;
    private final EstatistikaKudeatzailea estatistikaKudeatzailea;

    private String unekoErabiltzailea;
    private boolean administratzaileaDa;

    private EI_Hasiera eiHasiera;
    private EI_MenuNagusia eiMenuNagusia;
    private EI_Profila eiProfila;

    public Jokoa() {
        this(DBKS.getInstance());
    }

    public Jokoa(DBKS dbks) {
        this(new ErabiltzaileKudeatzailea(dbks), new EstatistikaKudeatzailea(dbks));
    }

    public Jokoa(ErabiltzaileKudeatzailea erabiltzaileKudeatzailea,
                 EstatistikaKudeatzailea estatistikaKudeatzailea) {
        this.erabiltzaileKudeatzailea = erabiltzaileKudeatzailea;
        this.estatistikaKudeatzailea = estatistikaKudeatzailea;
    }

    public void setEiHasiera(EI_Hasiera eiHasiera) {
        this.eiHasiera = eiHasiera;
    }

    public void setEiMenuNagusia(EI_MenuNagusia eiMenuNagusia) {
        this.eiMenuNagusia = eiMenuNagusia;
    }

    public void setEiProfila(EI_Profila eiProfila) {
        this.eiProfila = eiProfila;
    }

    public ErabiltzaileKudeatzailea getErabiltzaileKudeatzailea() {
        return erabiltzaileKudeatzailea;
    }

    public String erregistratu(String posta, String izena, String pass) {
        return erabiltzaileKudeatzailea.erregistratu(posta, izena, pass);
    }

    public String identifikatu(String izena, String pass) {
        return erabiltzaileKudeatzailea.identifikatu(izena, pass);
    }

    public void hasieratuSaioa(String izena, boolean administratzaileaDa) {
        this.unekoErabiltzailea = izena == null ? null : izena.trim();
        this.administratzaileaDa = administratzaileaDa;
        if (eiMenuNagusia != null) {
            eiMenuNagusia.erakutsiMenuNagusia(administratzaileaDa);
        }
    }

    public String eskatuBerreskuratzeKodea(String posta) {
        return erabiltzaileKudeatzailea.eskatuBerreskuratzeKodea(posta);
    }

    public String berrezarriPasahitza(String posta, String kodea, String passBerria) {
        return erabiltzaileKudeatzailea.berrezarriPasahitza(posta, kodea, passBerria);
    }

    public String aldatuPasahitza(String izena, String passBerria) {
        return erabiltzaileKudeatzailea.aldatuPasahitza(izena, passBerria);
    }

    public String getErabiltzaileEstatistikak(String izena) {
        return estatistikaKudeatzailea.getErabiltzaileEstatistikak(izena);
    }

    public void itzuliMenuNagusira(boolean administratzaileaDa) {
        if (eiMenuNagusia != null) {
            eiMenuNagusia.erakutsiMenuNagusia(administratzaileaDa);
        }
    }

    public void itzuliProfilera() {
        if (eiProfila != null) {
            eiProfila.erakutsiProfilaPantaila();
        }
    }

    public String bilatuErabiltzaileak(String iragazkia) {
        return erabiltzaileKudeatzailea.bilatuErabiltzaileak(iragazkia);
    }

    public String desaktibatuErabiltzailea(String izena) {
        return erabiltzaileKudeatzailea.desaktibatuErabiltzailea(izena);
    }

    public void gordePartida(boolean asmatuta, int saiakerak, String helburua) {
        if (unekoErabiltzailea != null) {
            estatistikaKudeatzailea.gordePartida(unekoErabiltzailea, asmatuta, saiakerak, helburua);
        }
    }

    public void amaituSaioa() {
        this.unekoErabiltzailea = null;
        this.administratzaileaDa = false;
        if (eiHasiera != null) {
            eiHasiera.erakutsiHasieraPantaila();
        }
    }

    public String getUnekoErabiltzailea() {
        return unekoErabiltzailea;
    }

    public boolean isAdministratzaileaDa() {
        return administratzaileaDa;
    }

    public String getUnekoErabiltzailearenPosta() {
        return erabiltzaileKudeatzailea.getPostaElektronikoa(unekoErabiltzailea);
    }
}
