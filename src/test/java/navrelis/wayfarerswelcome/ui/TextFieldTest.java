package navrelis.wayfarerswelcome.ui;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TextFieldTest {
    private static final int BACKSPACE = 259, DELETE = 261, HOME = 268, END = 269, LEFT = 263, RIGHT = 262, ESCAPE = 256, CTRL = 2;

    private TextField field;
    private final List<String> changes = new ArrayList<>();

    @BeforeEach
    void setUp() {
        field = new TextField(10, "Search");
        field.setChangeListener(changes::add);
        field.setFocused(true);
    }

    private void type(String s) {
        s.codePoints().forEach(field::charTyped);
    }

    @Test
    void typesAtTheCaret() {
        type("helo");
        field.keyPressed(LEFT, 0);
        type("l");
        assertEquals("hello", field.text());
        assertEquals(4, field.caret());
        assertEquals(List.of("h", "he", "hel", "helo", "hello"), changes);
    }

    @Test
    void ignoresInputWithoutFocus() {
        field.setFocused(false);
        assertFalse(field.charTyped('a'));
        assertFalse(field.keyPressed(BACKSPACE, 0));
        assertFalse(field.paste("abc"));
        assertEquals("", field.text());
    }

    @Test
    void ignoresControlAndSupplementaryCodePoints() {
        assertTrue(field.charTyped('\n'));
        assertTrue(field.charTyped(0x7F));
        assertTrue(field.charTyped(0x1F600));
        assertEquals("", field.text());
        assertTrue(field.charTyped(0xE9)); // e acute
        assertEquals("é", field.text());
    }

    @Test
    void stopsAtTheMaximumLength() {
        type("0123456789abc");
        assertEquals("0123456789", field.text());
        field.paste("zzz");
        assertEquals("0123456789", field.text());
        field.setText("x".repeat(30));
        assertEquals(10, field.text().length());
    }

    @Test
    void backspaceAndDelete() {
        type("abc");
        field.keyPressed(BACKSPACE, 0);
        assertEquals("ab", field.text());
        field.keyPressed(HOME, 0);
        field.keyPressed(BACKSPACE, 0);
        assertEquals("ab", field.text());
        field.keyPressed(DELETE, 0);
        assertEquals("b", field.text());
        field.keyPressed(END, 0);
        assertTrue(field.keyPressed(DELETE, 0)); // consumed, nothing to delete
        assertEquals("b", field.text());
    }

    @Test
    void caretMoves() {
        type("abc");
        field.keyPressed(LEFT, 0);
        field.keyPressed(LEFT, 0);
        assertEquals(1, field.caret());
        field.keyPressed(RIGHT, 0);
        assertEquals(2, field.caret());
        field.keyPressed(HOME, 0);
        assertEquals(0, field.caret());
        field.keyPressed(LEFT, 0);
        assertEquals(0, field.caret());
        field.keyPressed(END, 0);
        field.keyPressed(RIGHT, 0);
        assertEquals(3, field.caret());
    }

    @Test
    void ctrlBackspaceDeletesAWord() {
        type("one two  ");
        field.keyPressed(BACKSPACE, CTRL);
        assertEquals("one ", field.text());
        field.keyPressed(BACKSPACE, CTRL);
        assertEquals("", field.text());
        type("a.b");
        field.keyPressed(BACKSPACE, CTRL);
        assertEquals("a.", field.text());
        field.keyPressed(BACKSPACE, CTRL);
        assertEquals("a", field.text());
    }

    @Test
    void ctrlArrowsAndDeleteMoveByWord() {
        type("one two");
        field.keyPressed(LEFT, CTRL);
        assertEquals(4, field.caret());
        field.keyPressed(LEFT, CTRL);
        assertEquals(0, field.caret());
        field.keyPressed(RIGHT, CTRL);
        assertEquals(3, field.caret());
        field.keyPressed(DELETE, CTRL);
        assertEquals("one", field.text());
    }

    @Test
    void escapeClearsThenUnfocuses() {
        type("abc");
        assertTrue(field.keyPressed(ESCAPE, 0));
        assertEquals("", field.text());
        assertTrue(field.focused());
        assertEquals("", changes.get(changes.size() - 1));
        assertTrue(field.keyPressed(ESCAPE, 0));
        assertFalse(field.focused());
    }

    @Test
    void otherKeysAreNotConsumed() {
        assertFalse(field.keyPressed(265, 0)); // up scrolls the page
        assertFalse(field.keyPressed(257, 0));
    }

    @Test
    void pasteDropsLineBreaksAndControls() {
        type("ab");
        field.keyPressed(LEFT, 0);
        assertTrue(field.paste("x\r\ny\tz"));
        assertEquals("axyzb", field.text());
        assertEquals(4, field.caret());
    }

    @Test
    void listenerFiresOnlyOnTextChanges() {
        type("ab");
        changes.clear();
        field.keyPressed(LEFT, 0);
        field.keyPressed(HOME, 0);
        field.keyPressed(BACKSPACE, 0); // at the start: nothing
        field.setText("ab"); // same text
        assertEquals(List.of(), changes);
        field.setText("xyz");
        assertEquals(List.of("xyz"), changes);
        assertEquals(3, field.caret());
    }

    @Test
    void clickFocusesAndPlacesTheCaret() {
        field.setFocused(false);
        field.setText("abcd");
        field.layout(10, 20, 100, 16, s -> s.length() * 6.0); // 6 px letters
        assertFalse(field.mouseClicked(500, 500, 0));
        assertFalse(field.focused());
        assertFalse(field.mouseClicked(15, 25, 1)); // right button
        assertTrue(field.mouseClicked(10 + TextField.PAD + 13, 25, 0)); // nearest gap to 13 px is after two letters
        assertTrue(field.focused());
        assertEquals(2, field.caret());
        assertTrue(field.mouseClicked(10 + TextField.PAD + 90, 25, 0));
        assertEquals(4, field.caret());
        assertTrue(field.mouseClicked(10, 25, 0));
        assertEquals(0, field.caret());
        assertFalse(field.mouseClicked(0, 0, 0)); // outside: focus gone, click not consumed
        assertFalse(field.focused());
    }

    @Test
    void scrollKeepsTheCaretVisible() {
        assertEquals(0, TextField.scrollFor(30, 30, 50, 0));
        assertEquals(31, TextField.scrollFor(80, 80, 50, 0)); // caret at the end of text wider than the box
        assertEquals(10, TextField.scrollFor(10, 80, 50, 31)); // caret moved back to the left
        assertEquals(0, TextField.scrollFor(0, 20, 50, 40)); // shorter text: no scroll
    }

    @Test
    void drawsAndBlinksWithoutProblems() {
        ImageBackend b = new ImageBackend(854, 480, 0);
        Font font = Assets.get().body(b.scale);
        field.setText("search me");
        field.renderText(b, font, 20, 20, 120, 16, 0f, 0xFFFFFFFF, 0xFF888888);
        field.renderText(b, font, 20, 20, 120, 16, 0.6f, 0xFFFFFFFF, 0xFF888888); // caret off
        field.setFocused(false);
        field.setText("");
        field.renderText(b, font, 20, 20, 120, 16, 0.1f, 0xFFFFFFFF, 0xFF888888); // placeholder
        assertEquals(List.of(), b.problems);
    }
}
