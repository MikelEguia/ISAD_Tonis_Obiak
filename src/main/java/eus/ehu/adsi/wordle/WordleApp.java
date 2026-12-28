package eus.ehu.adsi.wordle;

import javax.swing.SwingUtilities;

public class WordleApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Dictionary dictionary = new Dictionary();
            Jokoa jokoa = new Jokoa();

            EI_Hasiera eiHasiera = new EI_Hasiera();
            EI_Identifikatu eiIdentifikatu = new EI_Identifikatu(jokoa, eiHasiera);
            EI_Erregistratu eiErregistratu = new EI_Erregistratu(jokoa, eiHasiera);
            EI_PasahitzaBerreskuratu eiBerreskuratu =
                    new EI_PasahitzaBerreskuratu(jokoa, eiHasiera, eiIdentifikatu);

            EI_MenuNagusia eiMenuNagusia = new EI_MenuNagusia(jokoa, dictionary);
            EI_Profila eiProfila = new EI_Profila(jokoa);
            EI_PasahitzaAldatu eiPasahitzaAldatu = new EI_PasahitzaAldatu(jokoa);
            EI_ErabiltzaileenKudeaketa eiKudeaketa = new EI_ErabiltzaileenKudeaketa(jokoa);

            eiHasiera.setNabigazioa(eiIdentifikatu, eiErregistratu, eiBerreskuratu);
            eiMenuNagusia.setNabigazioa(eiProfila, eiKudeaketa);
            eiProfila.setEiPasahitzaAldatu(eiPasahitzaAldatu);

            jokoa.setEiHasiera(eiHasiera);
            jokoa.setEiMenuNagusia(eiMenuNagusia);
            jokoa.setEiProfila(eiProfila);

            eiHasiera.erakutsiHasieraPantaila();
        });
    }
}
