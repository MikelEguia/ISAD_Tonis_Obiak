package eus.ehu.adsi.wordle;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SQLEmaitza {

    private final List<Map<String, String>> errenkadak;
    private int unekoa = -1;

    public SQLEmaitza() {
        this.errenkadak = new ArrayList<>();
    }

    public SQLEmaitza(List<Map<String, String>> errenkadak) {
        this.errenkadak = errenkadak;
    }

    public boolean next() {
        unekoa++;
        return unekoa < errenkadak.size();
    }

    public String getString(String zutabea) {
        return errenkadak.get(unekoa).get(zutabea);
    }

    public int getInt(String zutabea) {
        return Integer.parseInt(getString(zutabea));
    }

    public boolean getBoolean(String zutabea) {
        String balioa = getString(zutabea);
        return "1".equals(balioa) || "true".equalsIgnoreCase(balioa);
    }

    public float getFloat(String zutabea) {
        return Float.parseFloat(getString(zutabea));
    }
}
