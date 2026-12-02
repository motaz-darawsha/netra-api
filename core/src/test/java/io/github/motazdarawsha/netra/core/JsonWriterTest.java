package io.github.motazdarawsha.netra.core;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import org.junit.jupiter.api.Test;

class JsonWriterTest {
    @Test void escapesControlAndQuoteCharacters() {
        assertEquals("{\"x\":\"a\\\"\\n\\\\b\"}", JsonWriter.encode(Map.of("x", "a\"\n\\b")));
    }
    @Test void rejectsUnknownObjectTypesAndNonFiniteNumbers() {
        assertThrows(IllegalArgumentException.class, () -> JsonWriter.encode(new Object()));
        assertThrows(IllegalArgumentException.class, () -> JsonWriter.encode(Double.NaN));
    }
}
