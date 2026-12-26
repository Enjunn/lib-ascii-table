package net.enjun.ewer.lib.asciitable;

import net.enjun.ewer.lib.asciitable.Ansi;
import net.enjun.ewer.lib.asciitable.OverflowBehaviour;
import net.enjun.ewer.lib.asciitable.DisplayWidth;
import net.enjun.ewer.lib.asciitable.Unicode;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class DisplayWidthTest {

    @Test
    public void asciiWidthMatchesLength() {
        assertEquals(5, DisplayWidth.width("Earth"));
    }

    @Test
    public void ansiSequencesHaveZeroWidth() {
        String colored = Ansi.format("OK", Ansi.GREEN);
        assertEquals(2, DisplayWidth.width(colored));
        assertEquals("OK", DisplayWidth.stripAnsi(colored));
        assertTrue(colored.length() > 2);
    }

    @Test
    public void houseIconsAreOneColumnByDefault() {
        assertEquals(1, DisplayWidth.width(String.valueOf(Unicode.CHECK)));
        assertEquals(1, DisplayWidth.width(String.valueOf(Unicode.WARNING)));
        assertEquals(1, DisplayWidth.width(String.valueOf(Unicode.DIAMOND_BLACK)));
    }

    @Test
    public void wideCjkCompatibilityIsTwoColumns() {
        assertEquals(2, DisplayWidth.width(String.valueOf(Unicode.MHZ)));
    }

    @Test
    public void combiningMarkAndVariationSelectorHaveZeroWidth() {
        assertEquals(1, DisplayWidth.width("e\u0301"));
        assertEquals(1, DisplayWidth.width("\u26A0\uFE0F"));
    }

    @Test
    public void clipDoesNotSplitAnsiSequence() {
        String colored = Ansi.format("Mercury", Ansi.RED);
        String fitted = DisplayWidth.fit(colored, 3, OverflowBehaviour.CLIP_RIGHT, false).get(0);
        assertEquals(3, DisplayWidth.width(fitted));
        assertEquals("Mer", DisplayWidth.stripAnsi(fitted));
    }

    @Test
    public void ellipsisFitsLimitAndClosesAnsi() {
        String colored = Ansi.format("Mercury", Ansi.RED);
        String fitted = DisplayWidth.fit(colored, 4, OverflowBehaviour.ELLIPSIS_RIGHT, false).get(0);
        assertEquals(4, DisplayWidth.width(fitted));
        assertTrue(fitted.endsWith(Ansi.RESET) || DisplayWidth.stripAnsi(fitted).endsWith("…"));
        assertFalse(DisplayWidth.stripAnsi(fitted).contains("Mercury"));
    }
}
