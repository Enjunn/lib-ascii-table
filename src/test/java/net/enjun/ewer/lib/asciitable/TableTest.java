package net.enjun.ewer.lib.asciitable;

import net.enjun.ewer.lib.asciitable.Ansi;
import net.enjun.ewer.lib.asciitable.Table;
import net.enjun.ewer.lib.asciitable.DisplayWidth;
import net.enjun.ewer.lib.asciitable.Unicode;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class TableTest {

    @Test
    public void printsNamedColumnsAndRows() {
        Table table = Table.create();
        table.addColumn("Name");
        table.addColumn("Mass");
        table.addRow("Earth", "1.00");
        table.addRow("Mars", "0.11");

        String expected = String.join(System.lineSeparator(),
                "+-------+------+",
                "| Name  | Mass |",
                "+-------+------+",
                "| Earth | 1.00 |",
                "+-------+------+",
                "|  Mars | 0.11 |",
                "+-------+------+");
        assertEquals(expected, table.asString());
    }

    @Test
    public void shortRowPadsMissingCells() {
        Table table = Table.create();
        table.addColumn("A");
        table.addColumn("B");
        table.addColumn("C");
        table.addRow("x", "y");

        assertEquals(3, table.getColumnCount());
        assertEquals("x", table.getCell(0, 0));
        assertEquals("y", table.getCell(0, 1));
        assertEquals("", table.getCell(0, 2));
        assertTrue(table.asString().contains("| x"));
    }

    @Test
    public void longRowAutoExtendsUnnamedColumn() {
        Table table = Table.create();
        table.addColumn("A");
        table.addColumn("B");
        table.addColumn("C");
        table.addRow("w", "x", "y", "z");

        assertEquals(4, table.getColumnCount());
        assertEquals("z", table.getCell(0, 3));
        assertEquals(null, table.getColumn(3).getHeader());
        String printed = table.asString();
        assertTrue(printed.contains("z"));
    }

    @Test
    public void mapRowUsesColumnNamesAsKeys() {
        Table table = Table.create();
        table.addColumn("Foo");
        table.addColumn("Bar");
        Map<String, String> values = new HashMap<>();
        values.put("Foo", "bar");
        table.addRow(values);

        assertEquals("bar", table.getCell(0, 0));
        assertEquals("", table.getCell(0, 1));
        assertTrue(table.asString().contains("bar"));
    }

    @Test
    public void unknownMapKeyAddsColumn() {
        Table table = Table.create();
        table.addColumn("Foo");
        Map<String, String> values = new HashMap<>();
        values.put("Foo", "bar");
        values.put("Baz", "qux");
        table.addRow(values);

        assertEquals(2, table.getColumnCount());
        assertEquals("qux", table.getCell(0, 1));
    }

    @Test
    public void removeColumnAndRowAndUpdateCell() {
        Table table = Table.create();
        table.addColumn("Id");
        table.addColumn("Name");
        table.addRow("1", "Mercury");
        table.addRow("2", "Venus");
        table.setCell(0, "Name", "Earth");
        table.removeRow(1);
        table.removeColumn("Id");

        assertEquals(1, table.getColumnCount());
        assertEquals(1, table.getRowCount());
        assertEquals("Earth", table.getCell(0, 0));
    }

    @Test
    public void maxWidthTruncatesFlexibleColumnsAndKeepsKey() {
        Table table = Table.create().maxWidth(18);
        table.addColumn("Id").noTruncate();
        table.addColumn("Name");
        table.addRow("PK-100", "Mercury");

        String printed = table.asString();
        assertTrue(printed.contains("PK-100"));
        assertTrue(printed.contains("…"));
        for (String line : printed.split("\\R")) {
            assertTrue(DisplayWidth.width(line) <= 18);
        }
    }

    @Test
    public void ansiAndUnicodeDoNotBreakColumnAlignment() {
        Table table = Table.create();
        table.addColumn("Flag");
        table.addColumn("Status");
        table.addRow(String.valueOf(Unicode.CHECK), Ansi.format("OK", Ansi.GREEN));
        table.addRow(String.valueOf(Unicode.WARNING), "HOLD");

        String printed = table.asString();
        String[] lines = printed.split("\\R");
        int width = DisplayWidth.width(lines[0]);
        for (String line : lines) {
            assertEquals(width, DisplayWidth.width(line));
        }
        assertTrue(printed.contains(String.valueOf(Unicode.CHECK)));
        assertTrue(printed.contains("OK"));
    }

    @Test
    public void columnFormatPrintsNumericPattern() {
        Table table = Table.create();
        table.addColumn("Name");
        table.addColumn("Mass").format("%.2f");
        table.addRow("Earth", 1.0);
        table.addRow("Mars", 0.107);

        assertEquals("1.00", table.getCell(0, 1));
        assertEquals("0.11", table.getCell(1, 1));
        assertTrue(table.asString().contains("1.00"));
        assertTrue(table.asString().contains("0.11"));
    }

    @Test
    public void columnFormatFallsBackToRawValueOnError() {
        Table table = Table.create();
        table.addColumn("Mass").format("%.2f");
        table.addRow("n/a");
        table.addRow(1.5);

        assertEquals("n/a", table.getCell(0, 0));
        assertEquals("1.50", table.getCell(1, 0));
        assertTrue(table.asString().contains("n/a"));
    }

    @Test
    public void columnFormatAppliesToRowsAddedEarlier() {
        Table table = Table.create();
        table.addColumn("Mass");
        table.addRow(1.0);
        table.getColumn("Mass").format("%.2f");

        assertEquals("1.00", table.getCell(0, 0));
    }

    @Test
    public void invalidJavaZeroPadPatternFallsBackToRawValue() {
        // Java String.format requires a width with the 0 flag: "%0.2f" throws.
        Table table = Table.create();
        table.addColumn("Mass").format("%0.2f");
        table.addRow(1.0);

        assertEquals("1.0", table.getCell(0, 0));
    }

    @Test
    public void invalidFormatPatternFallsBackToRawValue() {
        Table table = Table.create();
        table.addColumn("Mass").format("%q");
        table.addRow(1.5);

        assertEquals("1.5", table.getCell(0, 0));
        assertTrue(table.asString().contains("1.5"));
    }

    @Test
    public void nullCellStaysEmptyWhenFormatIsSet() {
        Table table = Table.create();
        table.addColumn("Mass").format("%.2f");
        table.addRow((Object) null);

        assertEquals("", table.getCell(0, 0));
    }

    @Test
    public void mapRowAppliesColumnFormat() {
        Table table = Table.create();
        table.addColumn("Mass").format("%.2f");
        Map<String, Object> values = new HashMap<>();
        values.put("Mass", 0.5);
        table.addRow(values);

        assertEquals("0.50", table.getCell(0, 0));
    }

    @Test
    public void wideUnicodeKeepsPrintedLinesAligned() {
        Table table = Table.create();
        table.addColumn("Unit");
        table.addColumn("Name");
        table.addRow(String.valueOf(Unicode.MHZ), "Earth");
        table.addRow("MHz", "Mars");

        String printed = table.asString();
        String[] lines = printed.split("\\R");
        int width = DisplayWidth.width(lines[0]);
        for (String line : lines) {
            assertEquals(width, DisplayWidth.width(line));
        }
    }

    @Test
    public void fixedWidthPadsToExactSize() {
        Table table = Table.create().fixedWidth(24);
        table.addColumn("Name");
        table.addRow("Io");

        String printed = table.asString();
        for (String line : printed.split("\\R")) {
            assertEquals(24, DisplayWidth.width(line));
        }
    }

    @Test
    public void columnFixedWidthStaysPutWhenTableStretches() {
        Table table = Table.create().fixedWidth(24);
        table.addColumn("Id").fixedWidth(5);
        table.addColumn("Name");
        table.addRow("1", "Io");

        String[] lines = table.asString().split("\\R");
        assertEquals("+-----+----------------+", lines[0]);
        for (String line : lines) {
            assertEquals(24, DisplayWidth.width(line));
        }
    }

    @Test
    public void noTruncateColumnMayGrowWhenTableStretches() {
        Table table = Table.create().fixedWidth(24);
        table.addColumn("Id").noTruncate();
        table.addColumn("Name");
        table.addRow("1", "Io");

        String[] lines = table.asString().split("\\R");
        assertTrue(lines[0].startsWith("+----"));
        for (String line : lines) {
            assertEquals(24, DisplayWidth.width(line));
        }
    }
}
