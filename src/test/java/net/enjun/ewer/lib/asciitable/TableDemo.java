package net.enjun.ewer.lib.asciitable;

import net.enjun.ewer.lib.asciitable.TablePrinter;
import net.enjun.ewer.lib.asciitable.Ansi;
import net.enjun.ewer.lib.asciitable.Table;
import net.enjun.ewer.lib.asciitable.Unicode;
import java.util.HashMap;
import java.util.Map;

/**
 * Console gallery of table output. Run this class to inspect the printed results.
 *
 * @author Key Bridge
 * @since v2.0.0 created 2026-12-26
 */
public class TableDemo {

  public static void main(String[] args) {
    printClassicArrayTable();
    printMutableTable();
    printForgivingRows();
    printMapRows();
    printColumnFormat();
    printUnicodeAndAnsi();
    printMaxWidthAndNoTruncate();
    printFixedWidth();
    printEdits();
    printFancyBorder();
  }

  private static void printClassicArrayTable() {
    heading("Classic array table");
    String[] headers = {"", "Name", "Diameter", "Mass", "Atmosphere"};
    String[][] data = {
            {"1", "Mercury", "0.382", "0.06", "minimal"},
            {"2", "Venus", "0.949", "0.82", "Carbon dioxide, Nitrogen"},
            {"3", "Earth", "1.000", "1.00", "Nitrogen, Oxygen, Argon"},
            {"4", "Mars", "0.532", "0.11", "Carbon dioxide, Nitrogen, Argon"}};
    System.out.println(TablePrinter.getTable(headers, data));
  }

  private static void printMutableTable() {
    heading("Mutable table");
    Table table = Table.create();
    table.addColumn("Name");
    table.addColumn("Mass").format("%.2f");
    table.addRow("Earth", 1.0);
    table.addRow("Mars", 0.107);
    System.out.println(table);
  }

  private static void printForgivingRows() {
    heading("Forgiving rows: short row, then a long row");
    Table table = Table.create();
    table.addColumn("A");
    table.addColumn("B");
    table.addColumn("C");
    table.addRow("x", "y");
    table.addRow("w", "x", "y", "extra");
    System.out.println(table);
  }

  private static void printMapRows() {
    heading("Map rows keyed by column name");
    Table table = Table.create();
    table.addColumn("Id").noTruncate();
    table.addColumn("Name");
    Map<String, Object> row = new HashMap<>();
    row.put("Id", "PK-1");
    row.put("Name", "Venus");
    table.addRow(row);
    System.out.println(table);
  }

  private static void printColumnFormat() {
    heading("Column format, with fallback on a bad value");
    Table table = Table.create();
    table.addColumn("Name");
    table.addColumn("Mass").format("%.2f");
    table.addRow("Earth", 1.0);
    table.addRow("Mars", "n/a");
    System.out.println(table);
  }

  private static void printUnicodeAndAnsi() {
    heading("Unicode icons and ANSI color");
    Table table = Table.create();
    table.addColumn("Flag");
    table.addColumn("Name");
    table.addColumn("Status");
    table.addRow(String.valueOf(Unicode.CHECK), "Earth", Ansi.format("OK", Ansi.GREEN));
    table.addRow(String.valueOf(Unicode.WARNING), "Mars", Ansi.format("HOLD", Ansi.YELLOW));
    table.addRow(String.valueOf(Unicode.STOP), "Venus", Ansi.format("DOWN", Ansi.RED));
    System.out.println(table);
  }

  private static void printMaxWidthAndNoTruncate() {
    heading("maxWidth 28, Id column noTruncate");
    Table table = Table.create().maxWidth(28);
    table.addColumn("Id").noTruncate();
    table.addColumn("Detail");
    table.addRow("PK-100", "Carbon dioxide, Nitrogen, Argon");
    table.addRow("PK-200", "Nitrogen, Oxygen, Argon");
    System.out.println(table);
  }

  private static void printFixedWidth() {
    heading("fixedWidth 32");
    Table table = Table.create().fixedWidth(32);
    table.addColumn("Name");
    table.addColumn("Mass").format("%.2f");
    table.addRow("Io", 0.015);
    table.addRow("Europa", 0.008);
    System.out.println(table);
  }

  private static void printEdits() {
    heading("Edits: update a cell, drop a column, drop a row");
    Table table = Table.create();
    table.addColumn("Id");
    table.addColumn("Name");
    table.addColumn("Status");
    table.addRow("1", "Mercury", "OK");
    table.addRow("2", "Venus", "HOLD");
    table.setCell(0, "Name", "Earth");
    table.removeColumn("Status");
    table.removeRow(1);
    System.out.println(table);
  }

  private static void printFancyBorder() {
    heading("Fancy border");
    Table table = Table.create().border(TablePrinter.FANCY_ASCII);
    table.addColumn("Name");
    table.addColumn("Mass").format("%.2f");
    table.addRow("Earth", 1.0);
    table.addRow("Mars", 0.11);
    System.out.println(table);
  }

  private static void heading(String title) {
    System.out.println();
    System.out.println("=== " + title + " ===");
  }
}
