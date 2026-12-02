package io.github.motazdarawsha.netra.core;

import java.util.Map;

/** Small JSON encoder for API-owned maps/lists/scalars; rejects unsupported values. */
public final class JsonWriter {
    private JsonWriter() { }
    public static String encode(Object value) {
        StringBuilder out = new StringBuilder(256);
        append(out, value);
        return out.toString();
    }
    private static void append(StringBuilder out, Object value) {
        if (value == null) { out.append("null"); return; }
        if (value instanceof String s) { quote(out, s); return; }
        if (value instanceof Number n) {
            if ((n instanceof Double d && !Double.isFinite(d)) || (n instanceof Float f && !Float.isFinite(f))) throw new IllegalArgumentException("non-finite number");
            out.append(n); return;
        }
        if (value instanceof Boolean b) { out.append(b); return; }
        if (value instanceof Map<?, ?> map) {
            out.append('{'); boolean first = true;
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (!(entry.getKey() instanceof String key)) throw new IllegalArgumentException("JSON object key is not a string");
                if (!first) out.append(','); first = false; quote(out, key); out.append(':'); append(out, entry.getValue());
            }
            out.append('}'); return;
        }
        if (value instanceof Iterable<?> iterable) {
            out.append('['); boolean first = true;
            for (Object item : iterable) { if (!first) out.append(','); first = false; append(out, item); }
            out.append(']'); return;
        }
        throw new IllegalArgumentException("unsupported JSON value type");
    }
    private static void quote(StringBuilder out, String text) {
        out.append('"');
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            switch (c) {
                case '"' -> out.append("\\\""); case '\\' -> out.append("\\\\");
                case '\b' -> out.append("\\b"); case '\f' -> out.append("\\f");
                case '\n' -> out.append("\\n"); case '\r' -> out.append("\\r"); case '\t' -> out.append("\\t");
                default -> { if (c < 0x20) out.append(String.format("\\u%04x", (int)c)); else out.append(c); }
            }
        }
        out.append('"');
    }
}
