package eus.ehu.adsi.wordle;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Datu-Base Kudeaketa Sistema (<<entity>> - Singleton).
 * Eskema erlazionaleko ERABILTZAILEA eta PARTIDA taulak kudeatzen ditu
 * eta JSON fitxategi batean iraunkortasuna bermatzen du, kanpoko zerbitzari beharrik gabe.
 */
public class DBKS {

    private static final Path LEHENETSITAKO_FITXATEGIA = Path.of("wordle_datubasea.json");
    private static final DateTimeFormatter DATA_FORMATUA = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    private static DBKS instantzia;

    private final Path fitxategia;
    private final List<Map<String, Object>> erabiltzaileak = new ArrayList<>();
    private final List<Map<String, Object>> partidak = new ArrayList<>();
    private int hurrengoPartidaKodea = 1;

    private DBKS(Path fitxategia, boolean datuHasieraketa) {
        this.fitxategia = fitxategia;
        kargatuEdoHasieratu(datuHasieraketa);
    }

    public static synchronized DBKS getInstance() {
        if (instantzia == null) {
            instantzia = new DBKS(LEHENETSITAKO_FITXATEGIA, true);
        }
        return instantzia;
    }

    /** Proba automatikoetarako instantzia isolatua sortzen du. */
    public static DBKS sortuProbaInstantzia(Path fitxategia) {
        return new DBKS(fitxategia, true);
    }

    public synchronized SQLEmaitza execSQL(String agindua) {
        return execSQL(agindua, new Object[0]);
    }

    public synchronized SQLEmaitza execSQL(String agindua, Object... parametroak) {
        if (agindua == null || agindua.isBlank()) {
            throw new IllegalArgumentException("SQL agindua ezin da hutsa izan");
        }
        String garbia = agindua.trim().replaceAll("\\s+", " ");
        String maiuskulaz = garbia.toUpperCase(Locale.ROOT);

        if (maiuskulaz.startsWith("SELECT ") && maiuskulaz.contains(" FROM ERABILTZAILEA")) {
            return exekutatuSelectErabiltzailea(garbia, parametroak);
        }
        if (maiuskulaz.startsWith("INSERT INTO ERABILTZAILEA")) {
            exekutatuInsertErabiltzailea(garbia, parametroak);
            gordeFitxategian();
            return new SQLEmaitza();
        }
        if (maiuskulaz.startsWith("UPDATE ERABILTZAILEA")) {
            exekutatuUpdateErabiltzailea(garbia, parametroak);
            gordeFitxategian();
            return new SQLEmaitza();
        }
        if (maiuskulaz.startsWith("SELECT ") && maiuskulaz.contains(" FROM PARTIDA")) {
            return exekutatuSelectPartida(garbia, parametroak);
        }
        if (maiuskulaz.startsWith("INSERT INTO PARTIDA")) {
            exekutatuInsertPartida(garbia, parametroak);
            gordeFitxategian();
            return new SQLEmaitza();
        }

        throw new IllegalArgumentException("Onartzen ez den SQL agindua: " + agindua);
    }

    private SQLEmaitza exekutatuSelectErabiltzailea(String sql, Object... params) {
        String upper = sql.toUpperCase(Locale.ROOT);
        List<Map<String, Object>> emaitzak = new ArrayList<>();

        if (upper.contains("WHERE ERABILTZAILE_IZENA =")) {
            String izena = ateraParametroaEdoBalioa(sql, "erabiltzaile_izena\\s*=\\s*([^\\s]+)", params, 0);
            for (Map<String, Object> row : erabiltzaileak) {
                if (izena.equals(row.get("erabiltzaile_izena"))) {
                    emaitzak.add(new LinkedHashMap<>(row));
                }
            }
        } else if (upper.contains("WHERE POSTA_ELEKTRONIKOA =")) {
            String posta = ateraParametroaEdoBalioa(sql, "posta_elektronikoa\\s*=\\s*([^\\s]+)", params, 0);
            for (Map<String, Object> row : erabiltzaileak) {
                if (posta.equalsIgnoreCase(String.valueOf(row.get("posta_elektronikoa")))) {
                    emaitzak.add(new LinkedHashMap<>(row));
                }
            }
        } else if (upper.contains("WHERE ERABILTZAILE_IZENA LIKE")) {
            String iragazkia = ateraParametroaEdoBalioa(sql, "erabiltzaile_izena\\s+LIKE\\s+(.+)$", params, 0);
            String garbituta = iragazkia.replace("%", "").toLowerCase(Locale.ROOT);
            for (Map<String, Object> row : erabiltzaileak) {
                String izena = String.valueOf(row.get("erabiltzaile_izena")).toLowerCase(Locale.ROOT);
                if (garbituta.isEmpty() || izena.contains(garbituta)) {
                    emaitzak.add(new LinkedHashMap<>(row));
                }
            }
        } else {
            for (Map<String, Object> row : erabiltzaileak) {
                emaitzak.add(new LinkedHashMap<>(row));
            }
        }

        return new SQLEmaitza(emaitzak);
    }

    private void exekutatuInsertErabiltzailea(String sql, Object... params) {
        String izena;
        String posta;
        String pass;
        boolean admin;
        boolean aktibo;

        if (params != null && params.length >= 3) {
            izena = String.valueOf(params[0]);
            posta = String.valueOf(params[1]);
            pass = String.valueOf(params[2]);
            admin = params.length >= 4 && toBoolean(params[3]);
            aktibo = params.length < 5 || toBoolean(params[4]);
        } else {
            List<String> balioak = ateraValuesZerrenda(sql);
            izena = kenduKomatxoak(balioak.get(0));
            posta = kenduKomatxoak(balioak.get(1));
            pass = kenduKomatxoak(balioak.get(2));
            admin = balioak.size() >= 4 && toBoolean(kenduKomatxoak(balioak.get(3)));
            aktibo = balioak.size() < 5 || toBoolean(kenduKomatxoak(balioak.get(4)));
        }

        Map<String, Object> row = new LinkedHashMap<>();
        row.put("erabiltzaile_izena", izena);
        row.put("posta_elektronikoa", posta);
        row.put("pasahitza", pass);
        row.put("administratzailea_da", admin);
        row.put("aktibo_dago", aktibo);
        erabiltzaileak.add(row);
    }

    private void exekutatuUpdateErabiltzailea(String sql, Object... params) {
        String upper = sql.toUpperCase(Locale.ROOT);
        if (upper.contains("SET PASAHITZA =") && upper.contains("WHERE POSTA_ELEKTRONIKOA =")) {
            String passBerria = ateraParametroaEdoBalioa(sql, "pasahitza\\s*=\\s*([^\\s]+)", params, 0);
            String posta = ateraParametroaEdoBalioa(sql, "posta_elektronikoa\\s*=\\s*([^\\s]+)", params, 1);
            for (Map<String, Object> row : erabiltzaileak) {
                if (posta.equalsIgnoreCase(String.valueOf(row.get("posta_elektronikoa")))) {
                    row.put("pasahitza", passBerria);
                }
            }
        } else if (upper.contains("SET PASAHITZA =") && upper.contains("WHERE ERABILTZAILE_IZENA =")) {
            String passBerria = ateraParametroaEdoBalioa(sql, "pasahitza\\s*=\\s*([^\\s]+)", params, 0);
            String izena = ateraParametroaEdoBalioa(sql, "erabiltzaile_izena\\s*=\\s*([^\\s]+)", params, 1);
            for (Map<String, Object> row : erabiltzaileak) {
                if (izena.equals(row.get("erabiltzaile_izena"))) {
                    row.put("pasahitza", passBerria);
                }
            }
        } else if (upper.contains("SET AKTIBO_DAGO =") && upper.contains("WHERE ERABILTZAILE_IZENA =")) {
            String aktiboVal;
            String izena;
            if (params != null && params.length >= 2) {
                aktiboVal = String.valueOf(params[0]);
                izena = String.valueOf(params[1]);
            } else if (params != null && params.length == 1) {
                aktiboVal = ateraRegex(sql, "aktibo_dago\\s*=\\s*([^\\s]+)");
                izena = String.valueOf(params[0]);
            } else {
                aktiboVal = ateraRegex(sql, "aktibo_dago\\s*=\\s*([^\\s]+)");
                izena = kenduKomatxoak(ateraRegex(sql, "erabiltzaile_izena\\s*=\\s*([^\\s]+)"));
            }
            boolean aktibo = toBoolean(kenduKomatxoak(aktiboVal));
            for (Map<String, Object> row : erabiltzaileak) {
                if (izena.equals(row.get("erabiltzaile_izena"))) {
                    row.put("aktibo_dago", aktibo);
                }
            }
        }
    }

    private SQLEmaitza exekutatuSelectPartida(String sql, Object... params) {
        String izena = ateraParametroaEdoBalioa(sql, "erabiltzaile_izena\\s*=\\s*([^\\s]+)", params, 0);
        List<Map<String, Object>> emaitzak = new ArrayList<>();
        for (Map<String, Object> row : partidak) {
            if (izena.equals(row.get("erabiltzaile_izena"))) {
                emaitzak.add(new LinkedHashMap<>(row));
            }
        }
        emaitzak.sort(Comparator.comparing(r -> String.valueOf(r.get("data"))));
        return new SQLEmaitza(emaitzak);
    }

    private void exekutatuInsertPartida(String sql, Object... params) {
        boolean asmatuta;
        int saiakerak;
        String izena;
        String modua;
        String helburua;
        String dataStr;

        if (params != null && params.length >= 5) {
            asmatuta = toBoolean(params[0]);
            saiakerak = ((Number) params[1]).intValue();
            izena = String.valueOf(params[2]);
            modua = String.valueOf(params[3]);
            helburua = String.valueOf(params[4]);
            dataStr = params.length >= 6 && params[5] != null
                    ? String.valueOf(params[5])
                    : LocalDateTime.now().format(DATA_FORMATUA);
        } else {
            List<String> balioak = ateraValuesZerrenda(sql);
            asmatuta = toBoolean(kenduKomatxoak(balioak.get(0)));
            saiakerak = Integer.parseInt(kenduKomatxoak(balioak.get(1)));
            izena = kenduKomatxoak(balioak.get(2));
            modua = balioak.size() >= 4 ? kenduKomatxoak(balioak.get(3)) : "Klasikoa";
            helburua = balioak.size() >= 5 ? kenduKomatxoak(balioak.get(4)) : "";
            dataStr = balioak.size() >= 6
                    ? kenduKomatxoak(balioak.get(5))
                    : LocalDateTime.now().format(DATA_FORMATUA);
        }

        Map<String, Object> row = new LinkedHashMap<>();
        row.put("partidaKodea", hurrengoPartidaKodea++);
        row.put("data", dataStr);
        row.put("asmatuta_izan_da", asmatuta);
        row.put("erabilitako_saiakera_kopurua", saiakerak);
        row.put("erabiltzaile_izena", izena);
        row.put("modua_izena", modua);
        row.put("helburua_hitza", helburua);
        partidak.add(row);
    }

    private void kargatuEdoHasieratu(boolean datuHasieraketa) {
        if (fitxategia != null && Files.exists(fitxategia)) {
            try {
                String edukia = Files.readString(fitxategia, StandardCharsets.UTF_8);
                if (!edukia.isBlank()) {
                    Map<String, Object> root = JsonLaguntzailea.objektuaParseatu(edukia);
                    erabiltzaileak.addAll(JsonLaguntzailea.getObjectList(root, "erabiltzaileak"));
                    partidak.addAll(JsonLaguntzailea.getObjectList(root, "partidak"));
                    int maxKodea = 0;
                    for (Map<String, Object> p : partidak) {
                        Object k = p.get("partidaKodea");
                        if (k instanceof Number n) {
                            maxKodea = Math.max(maxKodea, n.intValue());
                        }
                    }
                    hurrengoPartidaKodea = maxKodea + 1;
                    return;
                }
            } catch (IOException | RuntimeException e) {
                erabiltzaileak.clear();
                partidak.clear();
            }
        }

        if (datuHasieraketa) {
            hasierakoDatuakSortu();
            gordeFitxategian();
        }
    }

    private void hasierakoDatuakSortu() {
        Map<String, Object> admin = new LinkedHashMap<>();
        admin.put("erabiltzaile_izena", "admin");
        admin.put("posta_elektronikoa", "admin@wordle.eus");
        admin.put("pasahitza", "Admin123!");
        admin.put("administratzailea_da", true);
        admin.put("aktibo_dago", true);
        erabiltzaileak.add(admin);

        Map<String, Object> ikasle = new LinkedHashMap<>();
        ikasle.put("erabiltzaile_izena", "ikasle");
        ikasle.put("posta_elektronikoa", "ikasle@ehu.eus");
        ikasle.put("pasahitza", "Ikasle123!");
        ikasle.put("administratzailea_da", false);
        ikasle.put("aktibo_dago", true);
        erabiltzaileak.add(ikasle);
    }

    private void gordeFitxategian() {
        if (fitxategia == null) {
            return;
        }
        try {
            if (fitxategia.getParent() != null) {
                Files.createDirectories(fitxategia.getParent());
            }
            Map<String, Object> root = new LinkedHashMap<>();
            root.put("erabiltzaileak", erabiltzaileak);
            root.put("partidak", partidak);
            Files.writeString(fitxategia, JsonLaguntzailea.objektuaSortu(root), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Errorea datu-basea gordetzean: " + e.getMessage());
        }
    }

    private static String ateraParametroaEdoBalioa(String sql, String regex, Object[] params, int paramIndex) {
        if (params != null && params.length > paramIndex) {
            return params[paramIndex] == null ? "" : String.valueOf(params[paramIndex]);
        }
        return kenduKomatxoak(ateraRegex(sql, regex));
    }

    private static String ateraRegex(String sql, String regex) {
        Matcher m = Pattern.compile(regex, Pattern.CASE_INSENSITIVE).matcher(sql);
        if (m.find()) {
            return m.group(1).trim();
        }
        throw new IllegalArgumentException("Ezin izan da SQL balioa atera: " + sql);
    }

    private static List<String> ateraValuesZerrenda(String sql) {
        Matcher m = Pattern.compile("VALUES\\s*\\((.+)\\)", Pattern.CASE_INSENSITIVE).matcher(sql);
        if (!m.find()) {
            throw new IllegalArgumentException("VALUES falta da: " + sql);
        }
        String barrua = m.group(1);
        List<String> zatiak = new ArrayList<>();
        StringBuilder unekoa = new StringBuilder();
        boolean komatxoetan = false;
        for (int i = 0; i < barrua.length(); i++) {
            char c = barrua.charAt(i);
            if (c == '\'') {
                komatxoetan = !komatxoetan;
                unekoa.append(c);
            } else if (c == ',' && !komatxoetan) {
                zatiak.add(unekoa.toString().trim());
                unekoa.setLength(0);
            } else {
                unekoa.append(c);
            }
        }
        zatiak.add(unekoa.toString().trim());
        return zatiak;
    }

    private static String kenduKomatxoak(String s) {
        String trimmed = s.trim();
        if (trimmed.length() >= 2 && trimmed.startsWith("'") && trimmed.endsWith("'")) {
            return trimmed.substring(1, trimmed.length() - 1);
        }
        return trimmed;
    }

    private static boolean toBoolean(Object balioa) {
        if (balioa instanceof Boolean b) {
            return b;
        }
        if (balioa instanceof Number n) {
            return n.intValue() != 0;
        }
        String s = String.valueOf(balioa).trim();
        return "1".equals(s) || "true".equalsIgnoreCase(s);
    }
}
