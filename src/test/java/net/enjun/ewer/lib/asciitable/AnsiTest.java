package net.enjun.ewer.lib.asciitable;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class AnsiTest {

    private static final String ESC = "\u001B";

    @Test
    public void getCodeWrapsPrintableAttributes() {
        assertEquals("", Ansi.NONE.getCode());
        assertEquals(ESC + "[0m", Ansi.CLEAR.getCode());
        assertEquals(ESC + "[31m", Ansi.RED.getCode());
        assertEquals(ESC + "[0m", Ansi.RESET);
        assertEquals(Ansi.CLEAR.getCode(), Ansi.RESET);
    }

    @Test
    public void faintAndNormalUseDistinctSgrCodes() {
        assertEquals(ESC + "[2m", Ansi.FAINT.getCode());
        assertEquals(ESC + "[22m", Ansi.NORMAL.getCode());
    }

    @Test
    public void formatAppliesCombinedCodesAndResets() {
        assertEquals(ESC + "[1;31mHello" + Ansi.RESET,
                Ansi.format("Hello", Ansi.BOLD, Ansi.RED));
        assertEquals(2, DisplayWidth.width(Ansi.format("OK", Ansi.GREEN)));
        assertEquals("OK", DisplayWidth.stripAnsi(Ansi.format("OK", Ansi.GREEN)));
    }

    @Test
    public void formatLeavesTextUnchangedWhenNoEffectiveCodes() {
        assertEquals("plain", Ansi.format("plain"));
        assertEquals("plain", Ansi.format("plain", Ansi.NONE));
        assertEquals("plain", Ansi.format("plain", (Ansi[]) null));
        assertEquals("plain", Ansi.format("plain", Ansi.NONE, null));
        assertEquals("", Ansi.format(null));
    }

    @Test
    public void formatTreatsNullTextAsEmptyAndStillWrapsCodes() {
        assertEquals(ESC + "[32m" + Ansi.RESET, Ansi.format(null, Ansi.GREEN));
    }

    @Test
    public void formatResetsOnLfCrAndCrlf() {
        String green = Ansi.GREEN.getCode();
        assertEquals(green + "A" + Ansi.RESET + "\n" + green + "B" + Ansi.RESET,
                Ansi.format("A\nB", Ansi.GREEN));
        assertEquals(green + "A" + Ansi.RESET + "\r" + green + "B" + Ansi.RESET,
                Ansi.format("A\rB", Ansi.GREEN));
        assertEquals(green + "A" + Ansi.RESET + "\r\n" + green + "B" + Ansi.RESET,
                Ansi.format("A\r\nB", Ansi.GREEN));
    }

    @Test
    public void formatPreservesTrailingBreakAndSkipsNoneInCombinedCodes() {
        String red = Ansi.RED.getCode();
        assertEquals(red + "A" + Ansi.RESET + "\n" + red + Ansi.RESET,
                Ansi.format("A\n", Ansi.NONE, Ansi.RED, null));
        assertFalse(Ansi.format("A\nB", Ansi.RED).contains(ESC + "[;"));
        assertTrue(Ansi.format("A\nB", Ansi.RED).contains(Ansi.RESET + "\n"));
    }
}
