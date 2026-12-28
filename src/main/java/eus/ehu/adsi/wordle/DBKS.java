package eus.ehu.adsi.wordle;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Datu-basea fitxategi sinple batean gordetzen duen klasea (Singleton)
public class DBKS {

    private static DBKS instantzia;

    private final Path fitxategia;
    private final List<Erabiltzailea> erabiltzaileak = new ArrayList<>();
    private final List<Map<String, String>> partidak = new ArrayList<>();
    private int hurrengoPartidaKodea = 1;

    private DBKS(Path fitxategia) {
        this.fitxategia = fitxategia;
        kargatu();
    }

    public static synchronized DBKS getInstance() {
        if (instantzia == null) {
            instantzia = new DBKS(Path.of("wordle_datubasea.txt"));
        }
        return instantzia;
    }

    public static DBKS sortuProbaInstantzia(Path fitxategia) {
        return new DBKS(fitxategia);
    }

    public synchronized SQLEmaitza execSQL(String agindua) {
        return execSQL(agindua, new Object[0]);
    }

    public synchronized SQLEmaitza execSQL(String agindua, Object... params) {
        String sql = agindua.trim();
        String upper = sql.toUpperCase(Locale.ROOT);

        if (upper.startsWith("SELECT") && upper.contains("FROM ERABILTZAILEA")) {
            return selectErabiltzailea(sql, params);
        }
        if (upper.startsWith("INSERT INTO ERABILTZAILEA")) {
            insertErabiltzailea(sql, params);
            gorde();
            return new SQLEmaitza();
        }
        if (upper.startsWith("UPDATE ERABILTZAILEA")) {
            updateErabiltzailea(sql, params);
            gorde();
            return new SQLEmaitza();
        }
        if (upper.startsWith("SELECT") && upper.contains("FROM PARTIDA")) {
            return selectPartida(sql, params);
        }
        if (upper.startsWith("INSERT INTO PARTIDA")) {
            insertPartida(params);
            gorde();
            return new SQLEmaitza();
        }

        throw new IllegalArgumentException("SQL agindu ezezaguna: " + agindua);
    }

    private SQLEmaitza selectErabiltzailea(String sql, Object... params) {
        String upper = sql.toUpperCase(Locale.ROOT);
        List<Map<String, String>> emaitzak = new ArrayList<>();

        if (upper.contains("WHERE ERABILTZAILE_IZENA =")) {
            String izena = lortuBalioa(sql, "erabiltzaile_izena =", params, 0);
            for (Erabiltzailea e : erabiltzaileak) {
                if (e.getErabiltzaileIzena().equals(izena)) {
                    emaitzak.add(erabiltzaileaMapara(e));
                }
            }
        } else if (upper.contains("WHERE POSTA_ELEKTRONIKOA =")) {
            String posta = lortuBalioa(sql, "posta_elektronikoa =", params, 0);
            for (Erabiltzailea e : erabiltzaileak) {
                if (e.getPostaElektronikoa().equalsIgnoreCase(posta)) {
                    emaitzak.add(erabiltzaileaMapara(e));
                }
            }
        } else if (upper.contains("WHERE ERABILTZAILE_IZENA LIKE")) {
            String iragazkia = lortuBalioa(sql, "erabiltzaile_izena LIKE", params, 0)
                    .replace("%", "").toLowerCase(Locale.ROOT);
            for (Erabiltzailea e : erabiltzaileak) {
                if (iragazkia.isEmpty()
                        || e.getErabiltzaileIzena().toLowerCase(Locale.ROOT).contains(iragazkia)) {
                    emaitzak.add(erabiltzaileaMapara(e));
                }
            }
        } else {
            for (Erabiltzailea e : erabiltzaileak) {
                emaitzak.add(erabiltzaileaMapara(e));
            }
        }

        return new SQLEmaitza(emaitzak);
    }

    private void insertErabiltzailea(String sql, Object... params) {
        String izena;
        String posta;
        String pass;
        boolean admin = false;
        boolean aktibo = true;

        if (params != null && params.length >= 3) {
            izena = String.valueOf(params[0]);
            posta = String.valueOf(params[1]);
            pass = String.valueOf(params[2]);
            if (params.length >= 4) {
                admin = Boolean.parseBoolean(String.valueOf(params[3])) || "1".equals(String.valueOf(params[3]));
            }
            if (params.length >= 5) {
                aktibo = Boolean.parseBoolean(String.valueOf(params[4])) || "1".equals(String.valueOf(params[4]));
            }
        } else {
            int hasiera = sql.toUpperCase(Locale.ROOT).indexOf("VALUES");
            String balioakStr = sql.substring(sql.indexOf('(', hasiera) + 1, sql.lastIndexOf(')'));
            String[] zatiak = balioakStr.split(",");
            izena = garbituKomatxoak(zatiak[0]);
            posta = garbituKomatxoak(zatiak[1]);
            pass = garbituKomatxoak(zatiak[2]);
            if (zatiak.length >= 4) {
                admin = "1".equals(garbituKomatxoak(zatiak[3]));
            }
            if (zatiak.length >= 5) {
                aktibo = "1".equals(garbituKomatxoak(zatiak[4]));
            }
        }

        erabiltzaileak.add(new Erabiltzailea(izena, posta, pass, admin, aktibo));
    }

    private void updateErabiltzailea(String sql, Object... params) {
        String upper = sql.toUpperCase(Locale.ROOT);
        if (upper.contains("SET PASAHITZA =") && upper.contains("WHERE POSTA_ELEKTRONIKOA =")) {
            String passBerria = lortuBalioa(sql, "pasahitza =", params, 0);
            String posta = lortuBalioa(sql, "posta_elektronikoa =", params, 1);
            for (Erabiltzailea e : erabiltzaileak) {
                if (e.getPostaElektronikoa().equalsIgnoreCase(posta)) {
                    e.setPasahitza(passBerria);
                }
            }
        } else if (upper.contains("SET PASAHITZA =") && upper.contains("WHERE ERABILTZAILE_IZENA =")) {
            String passBerria = lortuBalioa(sql, "pasahitza =", params, 0);
            String izena = lortuBalioa(sql, "erabiltzaile_izena =", params, 1);
            for (Erabiltzailea e : erabiltzaileak) {
                if (e.getErabiltzaileIzena().equals(izena)) {
                    e.setPasahitza(passBerria);
                }
            }
        } else if (upper.contains("SET AKTIBO_DAGO =") && upper.contains("WHERE ERABILTZAILE_IZENA =")) {
            String aktiboStr;
            String izena;
            if (params != null && params.length >= 2) {
                aktiboStr = String.valueOf(params[0]);
                izena = String.valueOf(params[1]);
            } else if (params != null && params.length == 1) {
                aktiboStr = lortuLiteraletik(sql, "aktibo_dago =");
                izena = String.valueOf(params[0]);
            } else {
                aktiboStr = lortuLiteraletik(sql, "aktibo_dago =");
                izena = lortuLiteraletik(sql, "erabiltzaile_izena =");
            }
            boolean aktibo = "1".equals(aktiboStr) || "true".equalsIgnoreCase(aktiboStr);
            for (Erabiltzailea e : erabiltzaileak) {
                if (e.getErabiltzaileIzena().equals(izena)) {
                    e.setAktibo(aktibo);
                }
            }
        }
    }

    private SQLEmaitza selectPartida(String sql, Object... params) {
        String izena = lortuBalioa(sql, "erabiltzaile_izena =", params, 0);
        List<Map<String, String>> emaitzak = new ArrayList<>();
        for (Map<String, String> p : partidak) {
            if (izena.equals(p.get("erabiltzaile_izena"))) {
                emaitzak.add(new HashMap<>(p));
            }
        }
        emaitzak.sort(Comparator.comparing(p -> p.get("data")));
        return new SQLEmaitza(emaitzak);
    }

    private void insertPartida(Object... params) {
        Map<String, String> p = new HashMap<>();
        p.put("partidaKodea", String.valueOf(hurrengoPartidaKodea++));
        p.put("data", LocalDateTime.now().toString());
        p.put("asmatuta_izan_da", String.valueOf(params[0]));
        p.put("erabilitako_saiakera_kopurua", String.valueOf(params[1]));
        p.put("erabiltzaile_izena", String.valueOf(params[2]));
        p.put("modua_izena", String.valueOf(params[3]));
        p.put("helburua_hitza", String.valueOf(params[4]));
        partidak.add(p);
    }

    private Map<String, String> erabiltzaileaMapara(Erabiltzailea e) {
        Map<String, String> mapa = new HashMap<>();
        mapa.put("erabiltzaile_izena", e.getErabiltzaileIzena());
        mapa.put("posta_elektronikoa", e.getPostaElektronikoa());
        mapa.put("pasahitza", e.getPasahitza());
        mapa.put("administratzailea_da", String.valueOf(e.isAdministratzailea()));
        mapa.put("aktibo_dago", String.valueOf(e.isAktibo()));
        return mapa;
    }

    private void kargatu() {
        if (fitxategia != null && Files.exists(fitxategia)) {
            try (BufferedReader reader = Files.newBufferedReader(fitxategia, StandardCharsets.UTF_8)) {
                String lerroa;
                while ((lerroa = reader.readLine()) != null) {
                    if (lerroa.isBlank()) {
                        continue;
                    }
                    String[] zatiak = lerroa.split("\\|", -1);
                    if ("E".equals(zatiak[0]) && zatiak.length >= 6) {
                        erabiltzaileak.add(new Erabiltzailea(
                                zatiak[1], zatiak[2], zatiak[3],
                                Boolean.parseBoolean(zatiak[4]),
                                Boolean.parseBoolean(zatiak[5])));
                    } else if ("P".equals(zatiak[0]) && zatiak.length >= 8) {
                        Map<String, String> p = new HashMap<>();
                        int kodea = Integer.parseInt(zatiak[1]);
                        p.put("partidaKodea", zatiak[1]);
                        p.put("data", zatiak[2]);
                        p.put("asmatuta_izan_da", zatiak[3]);
                        p.put("erabilitako_saiakera_kopurua", zatiak[4]);
                        p.put("erabiltzaile_izena", zatiak[5]);
                        p.put("modua_izena", zatiak[6]);
                        p.put("helburua_hitza", zatiak[7]);
                        partidak.add(p);
                        if (kodea >= hurrengoPartidaKodea) {
                            hurrengoPartidaKodea = kodea + 1;
                        }
                    }
                }
                return;
            } catch (IOException e) {
                erabiltzaileak.clear();
                partidak.clear();
            }
        }

        // Lehenengo exekuzioan bi erabiltzaile sortzen dira probak egiteko
        erabiltzaileak.add(new Erabiltzailea("admin", "admin@wordle.eus", "Admin123!", true, true));
        erabiltzaileak.add(new Erabiltzailea("ikasle", "ikasle@ehu.eus", "Ikasle123!", false, true));
        gorde();
    }

    private void gorde() {
        if (fitxategia == null) {
            return;
        }
        try {
            if (fitxategia.getParent() != null) {
                Files.createDirectories(fitxategia.getParent());
            }
            try (BufferedWriter writer = Files.newBufferedWriter(fitxategia, StandardCharsets.UTF_8)) {
                for (Erabiltzailea e : erabiltzaileak) {
                    writer.write("E|" + e.getErabiltzaileIzena() + "|" + e.getPostaElektronikoa()
                            + "|" + e.getPasahitza() + "|" + e.isAdministratzailea() + "|" + e.isAktibo());
                    writer.newLine();
                }
                for (Map<String, String> p : partidak) {
                    writer.write("P|" + p.get("partidaKodea") + "|" + p.get("data")
                            + "|" + p.get("asmatuta_izan_da") + "|" + p.get("erabilitako_saiakera_kopurua")
                            + "|" + p.get("erabiltzaile_izena") + "|" + p.get("modua_izena")
                            + "|" + p.get("helburua_hitza"));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            System.err.println("Errorea datuak gordetzean: " + e.getMessage());
        }
    }

    private String lortuBalioa(String sql, String gakoa, Object[] params, int index) {
        if (params != null && params.length > index) {
            return params[index] == null ? "" : String.valueOf(params[index]);
        }
        return lortuLiteraletik(sql, gakoa);
    }

    private String lortuLiteraletik(String sql, String gakoa) {
        String lowerSql = sql.toLowerCase(Locale.ROOT);
        int pos = lowerSql.indexOf(gakoa.toLowerCase(Locale.ROOT));
        if (pos == -1) {
            return "";
        }
        String zatia = sql.substring(pos + gakoa.length()).trim();
        int espazioa = zatia.indexOf(' ');
        if (espazioa != -1) {
            zatia = zatia.substring(0, espazioa);
        }
        return garbituKomatxoak(zatia);
    }

    private String garbituKomatxoak(String s) {
        String garbia = s.trim();
        if (garbia.startsWith("'") && garbia.endsWith("'") && garbia.length() >= 2) {
            return garbia.substring(1, garbia.length() - 1);
        }
        return garbia;
    }
}
