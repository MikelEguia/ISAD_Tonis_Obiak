package eus.ehu.adsi.wordle;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// JSON testuak modu errazean sortzeko eta irakurtzeko laguntzailea
public class JsonLaguntzailea {

    public static String testua(String balioa) {
        if (balioa == null) {
            return "null";
        }
        String garbia = balioa.replace("\\", "\\\\").replace("\"", "\\\"");
        return "\"" + garbia + "\"";
    }

    public static String balioaLortu(String json, String gakoa) {
        if (json == null || gakoa == null) {
            return null;
        }
        String bilatu = "\"" + gakoa + "\":";
        int hasiera = json.indexOf(bilatu);
        if (hasiera == -1) {
            return null;
        }
        int pos = hasiera + bilatu.length();
        while (pos < json.length() && Character.isWhitespace(json.charAt(pos))) {
            pos++;
        }
        if (pos >= json.length()) {
            return null;
        }
        if (json.charAt(pos) == '"') {
            pos++;
            StringBuilder sb = new StringBuilder();
            while (pos < json.length()) {
                char c = json.charAt(pos++);
                if (c == '\\' && pos < json.length()) {
                    sb.append(json.charAt(pos++));
                } else if (c == '"') {
                    return sb.toString();
                } else {
                    sb.append(c);
                }
            }
            return sb.toString();
        }
        int amaiera = pos;
        while (amaiera < json.length()
                && json.charAt(amaiera) != ','
                && json.charAt(amaiera) != '}'
                && json.charAt(amaiera) != ']') {
            amaiera++;
        }
        String balioa = json.substring(pos, amaiera).trim();
        return "null".equals(balioa) ? null : balioa;
    }

    public static boolean booleanLortu(String json, String gakoa) {
        return "true".equalsIgnoreCase(balioaLortu(json, gakoa));
    }

    public static int intLortu(String json, String gakoa) {
        String balioa = balioaLortu(json, gakoa);
        return balioa == null ? 0 : Integer.parseInt(balioa);
    }

    public static double doubleLortu(String json, String gakoa) {
        String balioa = balioaLortu(json, gakoa);
        return balioa == null ? 0.0 : Double.parseDouble(balioa);
    }

    public static List<Map<String, String>> erabiltzaileZerrendaLortu(String json) {
        List<Map<String, String>> zerrenda = new ArrayList<>();
        if (json == null) {
            return zerrenda;
        }
        int hasiera = json.indexOf('[');
        int amaiera = json.lastIndexOf(']');
        if (hasiera == -1 || amaiera <= hasiera) {
            return zerrenda;
        }
        String barrua = json.substring(hasiera + 1, amaiera).trim();
        if (barrua.isEmpty()) {
            return zerrenda;
        }

        int pos = 0;
        while (pos < barrua.length()) {
            int objHasiera = barrua.indexOf('{', pos);
            int objAmaiera = barrua.indexOf('}', objHasiera);
            if (objHasiera == -1 || objAmaiera == -1) {
                break;
            }
            String obj = barrua.substring(objHasiera, objAmaiera + 1);
            Map<String, String> erab = new HashMap<>();
            erab.put("erabiltzaile_izena", balioaLortu(obj, "erabiltzaile_izena"));
            erab.put("posta_elektronikoa", balioaLortu(obj, "posta_elektronikoa"));
            erab.put("aktibo_dago", balioaLortu(obj, "aktibo_dago"));
            erab.put("administratzailea_da", balioaLortu(obj, "administratzailea_da"));
            zerrenda.add(erab);
            pos = objAmaiera + 1;
        }
        return zerrenda;
    }
}
