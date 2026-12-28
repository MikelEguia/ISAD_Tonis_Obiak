package eus.ehu.adsi.wordle;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * Datu-baseko kontsulta baten errenkadak zeharkatzeko eta irakurtzeko klasea (<<entity>>).
 */
public class SQLEmaitza {

    private final List<Map<String, Object>> errenkadak;
    private int indizea = -1;

    public SQLEmaitza() {
        this(Collections.emptyList());
    }

    public SQLEmaitza(List<Map<String, Object>> errenkadak) {
        this.errenkadak = errenkadak == null ? Collections.emptyList() : List.copyOf(errenkadak);
    }

    public boolean next() {
        indizea++;
        return indizea < errenkadak.size();
    }

    public String getString(String zutabea) {
        Object balioa = zutabearenBalioa(zutabea);
        return balioa == null ? null : String.valueOf(balioa);
    }

    public int getInt(String zutabea) {
        Object balioa = zutabearenBalioa(zutabea);
        if (balioa instanceof Number n) {
            return n.intValue();
        }
        if (balioa instanceof Boolean b) {
            return b ? 1 : 0;
        }
        return Integer.parseInt(String.valueOf(balioa));
    }

    public boolean getBoolean(String zutabea) {
        Object balioa = zutabearenBalioa(zutabea);
        if (balioa instanceof Boolean b) {
            return b;
        }
        if (balioa instanceof Number n) {
            return n.intValue() != 0;
        }
        String s = String.valueOf(balioa);
        return "1".equals(s) || "true".equalsIgnoreCase(s);
    }

    public float getFloat(String zutabea) {
        Object balioa = zutabearenBalioa(zutabea);
        if (balioa instanceof Number n) {
            return n.floatValue();
        }
        return Float.parseFloat(String.valueOf(balioa));
    }

    private Object zutabearenBalioa(String zutabea) {
        if (indizea < 0 || indizea >= errenkadak.size()) {
            throw new IllegalStateException("Ez dago uneko errenkadarik SQLEmaitza-n");
        }
        return errenkadak.get(indizea).get(zutabea);
    }
}
