package net.enjun.ewer.lib.asciitable;

import net.enjun.ewer.lib.asciitable.Column;
import net.enjun.ewer.lib.asciitable.AsciiTable;
import org.junit.Test;

import static org.junit.Assert.assertThrows;

public class AsciiTableBuilderTest {

    @Test
    public void doesNotAllowHeaderWithColumns() {
        assertThrows(IllegalArgumentException.class,
                () -> AsciiTable.builder().header("header").data(new Column[0], new Object[0][0]).asString());
    }
    @Test
    public void doesNotAllowFooterWithColumns() {
        assertThrows(IllegalArgumentException.class,
                () -> AsciiTable.builder().footer("footer").data(new Column[0], new Object[0][0]).asString());
    }
}
