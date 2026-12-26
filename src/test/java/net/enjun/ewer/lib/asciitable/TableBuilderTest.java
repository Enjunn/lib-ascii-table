package net.enjun.ewer.lib.asciitable;

import net.enjun.ewer.lib.asciitable.Column;
import net.enjun.ewer.lib.asciitable.TablePrinter;
import org.junit.Test;

import static org.junit.Assert.assertThrows;

public class TableBuilderTest {

    @Test
    public void doesNotAllowHeaderWithColumns() {
        assertThrows(IllegalArgumentException.class,
                () -> TablePrinter.builder().header("header").data(new Column[0], new Object[0][0]).asString());
    }
    @Test
    public void doesNotAllowFooterWithColumns() {
        assertThrows(IllegalArgumentException.class,
                () -> TablePrinter.builder().footer("footer").data(new Column[0], new Object[0][0]).asString());
    }
}
