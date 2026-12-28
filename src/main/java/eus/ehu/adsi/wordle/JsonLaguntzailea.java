package eus.ehu.adsi.wordle;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JSON kateak sortzeko eta analizatzeko laguntzaile arina, kanpoko liburutegirik gabe.
 */
public final class JsonLaguntzailea {

    private JsonLaguntzailea() {
    }

    public static String objektuaSortu(Map<String, ?> eremuak) {
        StringBuilder sb = new StringBuilder("{");
        boolean lehena = true;
        for (Map.Entry<String, ?> entry : eremuak.entrySet()) {
            if (!lehena) {
                sb.append(',');
            }
            lehena = false;
            sb.append('"').append(eskapatu(entry.getKey())).append("\":");
            balioaIdatzi(sb, entry.getValue());
        }
        sb.append('}');
        return sb.toString();
    }

    @SuppressWarnings("unchecked")
    private static void balioaIdatzi(StringBuilder sb, Object balioa) {
        if (balioa == null) {
            sb.append("null");
        } else if (balioa instanceof Boolean || balioa instanceof Number) {
            sb.append(balioa);
        } else if (balioa instanceof Map<?, ?> mapa) {
            sb.append(objektuaSortu((Map<String, ?>) mapa));
        } else if (balioa instanceof List<?> zerrenda) {
            sb.append('[');
            for (int i = 0; i < zerrenda.size(); i++) {
                if (i > 0) {
                    sb.append(',');
                }
                balioaIdatzi(sb, zerrenda.get(i));
            }
            sb.append(']');
        } else {
            sb.append('"').append(eskapatu(String.valueOf(balioa))).append('"');
        }
    }

    public static Map<String, Object> objektuaParseatu(String json) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("JSON hutsa da");
        }
        Parser parser = new Parser(json);
        Object emaitza = parser.parseValue();
        if (!(emaitza instanceof Map<?, ?>)) {
            throw new IllegalArgumentException("JSON objektua espero zen");
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> mapa = (Map<String, Object>) emaitza;
        return mapa;
    }

    public static boolean getBoolean(Map<String, Object> mapa, String gakoa) {
        Object v = mapa.get(gakoa);
        return v instanceof Boolean b && b;
    }

    public static int getInt(Map<String, Object> mapa, String gakoa) {
        Object v = mapa.get(gakoa);
        return v instanceof Number n ? n.intValue() : 0;
    }

    public static double getDouble(Map<String, Object> mapa, String gakoa) {
        Object v = mapa.get(gakoa);
        return v instanceof Number n ? n.doubleValue() : 0.0;
    }

    public static String getString(Map<String, Object> mapa, String gakoa) {
        Object v = mapa.get(gakoa);
        return v == null ? null : String.valueOf(v);
    }

    @SuppressWarnings("unchecked")
    public static List<Map<String, Object>> getObjectList(Map<String, Object> mapa, String gakoa) {
        Object v = mapa.get(gakoa);
        if (!(v instanceof List<?> list)) {
            return List.of();
        }
        List<Map<String, Object>> out = new ArrayList<>();
        for (Object item : list) {
            if (item instanceof Map<?, ?> m) {
                out.add((Map<String, Object>) m);
            }
        }
        return out;
    }

    private static String eskapatu(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\b' -> sb.append("\\b");
                case '\f' -> sb.append("\\f");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.toString();
    }

    private static final class Parser {
        private final String s;
        private int pos;

        Parser(String s) {
            this.s = s;
        }

        Object parseValue() {
            skipWhitespace();
            if (pos >= s.length()) {
                throw new IllegalArgumentException("Ustekabeko JSON amaiera");
            }
            char c = s.charAt(pos);
            return switch (c) {
                case '{' -> parseObject();
                case '[' -> parseArray();
                case '"' -> parseString();
                case 't', 'f' -> parseBoolean();
                case 'n' -> parseNull();
                default -> parseNumber();
            };
        }

        private Map<String, Object> parseObject() {
            expect('{');
            Map<String, Object> map = new LinkedHashMap<>();
            skipWhitespace();
            if (peek('}')) {
                pos++;
                return map;
            }
            while (true) {
                skipWhitespace();
                String key = parseString();
                skipWhitespace();
                expect(':');
                Object val = parseValue();
                map.put(key, val);
                skipWhitespace();
                if (peek('}')) {
                    pos++;
                    return map;
                }
                expect(',');
            }
        }

        private List<Object> parseArray() {
            expect('[');
            List<Object> list = new ArrayList<>();
            skipWhitespace();
            if (peek(']')) {
                pos++;
                return list;
            }
            while (true) {
                list.add(parseValue());
                skipWhitespace();
                if (peek(']')) {
                    pos++;
                    return list;
                }
                expect(',');
            }
        }

        private String parseString() {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (pos < s.length()) {
                char c = s.charAt(pos++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c == '\\') {
                    if (pos >= s.length()) {
                        throw new IllegalArgumentException("Ihes-sekuentzia osatugabea");
                    }
                    char esc = s.charAt(pos++);
                    switch (esc) {
                        case '"', '\\', '/' -> sb.append(esc);
                        case 'b' -> sb.append('\b');
                        case 'f' -> sb.append('\f');
                        case 'n' -> sb.append('\n');
                        case 'r' -> sb.append('\r');
                        case 't' -> sb.append('\t');
                        case 'u' -> {
                            String hex = s.substring(pos, pos + 4);
                            pos += 4;
                            sb.append((char) Integer.parseInt(hex, 16));
                        }
                        default -> throw new IllegalArgumentException("Ihes-sekuentzia baliogabea: \\" + esc);
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new IllegalArgumentException("Amaitu gabeko JSON katea");
        }

        private Boolean parseBoolean() {
            if (s.startsWith("true", pos)) {
                pos += 4;
                return Boolean.TRUE;
            }
            if (s.startsWith("false", pos)) {
                pos += 5;
                return Boolean.FALSE;
            }
            throw new IllegalArgumentException("Boolear baliogabea posizioan: " + pos);
        }

        private Object parseNull() {
            if (s.startsWith("null", pos)) {
                pos += 4;
                return null;
            }
            throw new IllegalArgumentException("null baliogabea posizioan: " + pos);
        }

        private Number parseNumber() {
            int start = pos;
            if (s.charAt(pos) == '-') {
                pos++;
            }
            while (pos < s.length() && Character.isDigit(s.charAt(pos))) {
                pos++;
            }
            boolean isFloat = false;
            if (pos < s.length() && s.charAt(pos) == '.') {
                isFloat = true;
                pos++;
                while (pos < s.length() && Character.isDigit(s.charAt(pos))) {
                    pos++;
                }
            }
            if (pos < s.length() && (s.charAt(pos) == 'e' || s.charAt(pos) == 'E')) {
                isFloat = true;
                pos++;
                if (pos < s.length() && (s.charAt(pos) == '+' || s.charAt(pos) == '-')) {
                    pos++;
                }
                while (pos < s.length() && Character.isDigit(s.charAt(pos))) {
                    pos++;
                }
            }
            String numStr = s.substring(start, pos);
            if (isFloat) {
                return Double.parseDouble(numStr);
            }
            long val = Long.parseLong(numStr);
            if (val >= Integer.MIN_VALUE && val <= Integer.MAX_VALUE) {
                return (int) val;
            }
            return val;
        }

        private void skipWhitespace() {
            while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) {
                pos++;
            }
        }

        private boolean peek(char c) {
            return pos < s.length() && s.charAt(pos) == c;
        }

        private void expect(char c) {
            if (pos >= s.length() || s.charAt(pos) != c) {
                throw new IllegalArgumentException("Espero zen '" + c + "' posizioan " + pos);
            }
            pos++;
        }
    }
}
