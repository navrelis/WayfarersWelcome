package navrelis.wayfarerswelcome.early;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class MiniJsonTest {
    @Test
    void readsTheValues() {
        Object v = MiniJson.parse(" {\"a\": true, \"b\": [1, -2.5e1, null], \"c\": {\"d\": \"x\\\"\\u00e9\\n\"}, \"e\": false} ");
        assertEquals(Map.of("a", true, "b", Arrays.asList(1.0, -25.0, null), "c", Map.of("d", "x\"\u00e9\n"), "e", false), v);
        assertEquals(List.of(), MiniJson.parse("[]"));
        assertEquals(Map.of(), MiniJson.parse("{ }"));
    }

    @Test
    void lenientLikeTheModsGson() {
        String text = "// welcome.json\n{ /* switch */ 'early_window': false, // off\n \"t\": 'it\\'s \"x\"', \"l\": [1, 2,], }\n";
        assertEquals(Map.of("early_window", false, "t", "it's \"x\"", "l", List.of(1.0, 2.0)), MiniJson.parse(text));
        assertEquals(List.of(), MiniJson.parse("[ /* none */ ] // end"));
    }

    @Test
    void rejectsBrokenInput() {
        for (String bad : List.of("", "{", "{\"a\" 1}", "{,}", "[,]", "/* open", "[1 2]", "tru", "\"open", "{} x", "-", "{a: 1}", "\"\\q\"")) {
            assertThrows(IllegalArgumentException.class, () -> MiniJson.parse(bad), bad);
        }
    }
}
