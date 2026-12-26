package net.enjun.ewer.lib.asciitable;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Mutable ASCII table. Add and remove columns and rows, then print.
 * <p>
 * Row addition is forgiving: a short row is padded with empty cells, and a
 * long row auto-extends the table with unnamed columns. Column headers are
 * also keys for {@link #addRow(Map)} and {@link #setCell(int, String, Object)}.
 *
 * @author Key Bridge
 * @since v2.0.0 created 2026-12-25
 */
public class Table {

  private static final int UNLIMITED_WIDTH = Integer.MAX_VALUE;

  private String lineSeparator = System.lineSeparator();
  private Character[] border = TablePrinter.BASIC_ASCII;
  private Styler styler;
  private Integer maxWidth;
  private Integer fixedWidth;
  private boolean ambiguousWide;

  private final List<Column> columns = new ArrayList<>();
  // raw values so a later column format() still applies
  private final List<List<Object>> rows = new ArrayList<>();

  private Table() {
  }

  /** Create an empty table. */
  public static Table create() {
    return new Table();
  }

  /** Set the line separator. Default is {@link System#lineSeparator()}. */
  public Table lineSeparator(String lineSeparator) {
    this.lineSeparator = Objects.requireNonNull(lineSeparator, "line separator cannot be null");
    return this;
  }

  /** Set the border style. Default is {@link TablePrinter#BASIC_ASCII}. */
  public Table border(Character[] border) {
    this.border = Objects.requireNonNull(border, "border cannot be null");
    return this;
  }

  /** Set an optional ANSI styler applied after justification. */
  public Table styler(Styler styler) {
    this.styler = styler;
    return this;
  }

  /**
   * Ceiling for the printed table width, including borders.
   * Columns that may truncate shrink first; {@link Column#noTruncate()} columns keep content width.
   */
  public Table maxWidth(int maxWidth) {
    this.maxWidth = maxWidth;
    return this;
  }

  /**
   * Exact printed table width, including borders.
   * Narrow tables grow columns that are still under {@link Column#getMaxWidth()};
   * wide tables shrink them. A column already at max width stays there.
   * If every column is at max, the printed table may be narrower than {@code fixedWidth}.
   */
  public Table fixedWidth(int fixedWidth) {
    this.fixedWidth = fixedWidth;
    return this;
  }

  /**
   * Count East Asian Ambiguous characters as two columns.
   * Default is one column, matching Western terminals and house icon columns.
   */
  public Table ambiguousWide(boolean ambiguousWide) {
    this.ambiguousWide = ambiguousWide;
    return this;
  }

  /**
   * Add a named column. The name is the header and the map key for row values.
   *
   * @param name column header and key, may be {@code null} for an unnamed column
   * @return the live column so alignment and width can be set
   */
  public Column addColumn(String name) {
    Column column = newTableColumn(name);
    columns.add(column);
    for (List<Object> row : rows) {
      row.add(null);
    }
    return column;
  }

  /**
   * Add a prepared column. Existing rows gain an empty cell.
   *
   * @param column column definition
   * @return the same column instance
   */
  public Column addColumn(Column column) {
    columns.add(Objects.requireNonNull(column, "column cannot be null"));
    for (List<Object> row : rows) {
      row.add(null);
    }
    return column;
  }

  /** Add an unnamed column. */
  public Column addColumn() {
    return addColumn((String) null);
  }

  /**
   * Remove a column by index. Out-of-range indexes are ignored.
   *
   * @param index zero-based column index
   * @return this table
   */
  public Table removeColumn(int index) {
    if (index < 0 || index >= columns.size()) {
      return this;
    }
    columns.remove(index);
    for (List<Object> row : rows) {
      if (index < row.size()) {
        row.remove(index);
      }
    }
    return this;
  }

  /**
   * Remove the first column whose header equals {@code name}.
   *
   * @param name column header / key
   * @return this table
   */
  public Table removeColumn(String name) {
    int index = indexOf(name);
    if (index >= 0) {
      removeColumn(index);
    }
    return this;
  }

  /**
   * Append a row from positional values.
   * Extra values add unnamed columns. Missing values become empty cells.
   *
   * @param values cell values, {@code null} entries become empty
   * @return this table
   */
  public Table addRow(Object... values) {
    if (values == null) {
      values = new Object[0];
    }
    ensureColumnCount(values.length);
    List<Object> row = emptyRow();
    for (int i = 0; i < values.length; i++) {
      row.set(i, values[i]);
    }
    rows.add(row);
    return this;
  }

  /**
   * Append a row from a collection of positional values.
   *
   * @param values cell values in column order
   * @return this table
   */
  public Table addRow(Collection<?> values) {
    if (values == null) {
      return addRow(new Object[0]);
    }
    return addRow(values.toArray());
  }

  /**
   * Append a row keyed by column name.
   * Unknown keys add columns. Missing keys become empty cells.
   *
   * @param values map of column name to cell value
   * @return this table
   */
  public Table addRow(Map<String, ?> values) {
    if (values != null) {
      for (String key : values.keySet()) {
        if (indexOf(key) < 0) {
          addColumn(key);
        }
      }
    }
    List<Object> row = emptyRow();
    if (values != null) {
      for (int i = 0; i < columns.size(); i++) {
        String header = columns.get(i).getHeader();
        if (header != null && values.containsKey(header)) {
          row.set(i, values.get(header));
        }
      }
    }
    rows.add(row);
    return this;
  }

  /**
   * Replace one cell. Extra row or column indexes extend the table.
   *
   * @param row   zero-based row index
   * @param col   zero-based column index
   * @param value cell value
   * @return this table
   */
  public Table setCell(int row, int col, Object value) {
    if (row < 0 || col < 0) {
      return this;
    }
    ensureColumnCount(col + 1);
    while (rows.size() <= row) {
      rows.add(emptyRow());
    }
    rows.get(row).set(col, value);
    return this;
  }

  /**
   * Replace one cell by column name. Unknown names add a column.
   *
   * @param row        zero-based row index
   * @param columnName column header / key
   * @param value      cell value
   * @return this table
   */
  public Table setCell(int row, String columnName, Object value) {
    int col = indexOf(columnName);
    if (col < 0) {
      addColumn(columnName);
      col = columns.size() - 1;
    }
    return setCell(row, col, value);
  }

  /**
   * Remove a row by index. Out-of-range indexes are ignored.
   *
   * @param index zero-based row index
   * @return this table
   */
  public Table removeRow(int index) {
    if (index >= 0 && index < rows.size()) {
      rows.remove(index);
    }
    return this;
  }

  /** @return number of columns, including unnamed auto-extended columns */
  public int getColumnCount() {
    return columns.size();
  }

  /** @return number of data rows */
  public int getRowCount() {
    return rows.size();
  }

  /**
   * Column at {@code index}, or {@code null} if out of range.
   *
   * @param index zero-based column index
   * @return the live column
   */
  public Column getColumn(int index) {
    if (index < 0 || index >= columns.size()) {
      return null;
    }
    return columns.get(index);
  }

  /**
   * First column whose header equals {@code name}.
   *
   * @param name column header / key
   * @return the live column, or {@code null}
   */
  public Column getColumn(String name) {
    int index = indexOf(name);
    return index < 0 ? null : columns.get(index);
  }

  /**
   * Cell text at {@code row}, {@code col}, or empty if out of range.
   */
  public String getCell(int row, int col) {
    if (row < 0 || row >= rows.size() || col < 0 || col >= columns.size()) {
      return "";
    }
    List<Object> current = rows.get(row);
    Object value = col < current.size() ? current.get(col) : null;
    return columns.get(col).formatValue(value);
  }

  /** Render the table as a string. */
  public String asString() {
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    writeTo(baos);
    return baos.toString();
  }

  /**
   * Write the table to {@code os}. The caller closes the stream.
   *
   * @param os destination
   */
  public void writeTo(OutputStream os) {
    if (columns.isEmpty()) {
      return;
    }
    Column[] rawColumns = columns.toArray(new Column[0]);
    Object[][] data = new Object[rows.size()][];
    for (int i = 0; i < rows.size(); i++) {
      List<Object> row = rows.get(i);
      String[] cells = new String[columns.size()];
      for (int col = 0; col < columns.size(); col++) {
        Object value = col < row.size() ? row.get(col) : null;
        cells[col] = columns.get(col).formatValue(value);
      }
      data[i] = cells;
    }
    try {
      OutputStreamWriter osw = new OutputStreamWriter(os);
      TablePrinter.writeTable(osw, lineSeparator, border, rawColumns, data, styler, maxWidth, fixedWidth, ambiguousWide);
      osw.flush();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  @Override
  public String toString() {
    return asString();
  }

  private Column newTableColumn(String name) {
    // Table columns size to content until a table or column width is set.
    return new Column()
            .header(name)
            .maxWidth(UNLIMITED_WIDTH, OverflowBehaviour.ELLIPSIS_RIGHT);
  }

  private void ensureColumnCount(int count) {
    while (columns.size() < count) {
      addColumn();
    }
  }

  private List<Object> emptyRow() {
    List<Object> row = new ArrayList<>(columns.size());
    for (int i = 0; i < columns.size(); i++) {
      row.add(null);
    }
    return row;
  }

  private int indexOf(String name) {
    if (name == null) {
      return -1;
    }
    for (int i = 0; i < columns.size(); i++) {
      if (name.equals(columns.get(i).getHeader())) {
        return i;
      }
    }
    return -1;
  }

  //<editor-fold defaultstate="collapsed" desc="Accessors">
  public String getLineSeparator() {
    return lineSeparator;
  }

  public void setLineSeparator(String lineSeparator) {
    this.lineSeparator = lineSeparator;
  }

  public Character[] getBorder() {
    return border;
  }

  public void setBorder(Character[] border) {
    this.border = border;
  }

  public Styler getStyler() {
    return styler;
  }

  public void setStyler(Styler styler) {
    this.styler = styler;
  }

  public Integer getMaxWidth() {
    return maxWidth;
  }

  public void setMaxWidth(Integer maxWidth) {
    this.maxWidth = maxWidth;
  }

  public Integer getFixedWidth() {
    return fixedWidth;
  }

  public void setFixedWidth(Integer fixedWidth) {
    this.fixedWidth = fixedWidth;
  }

  public boolean isAmbiguousWide() {
    return ambiguousWide;
  }

  public void setAmbiguousWide(boolean ambiguousWide) {
    this.ambiguousWide = ambiguousWide;
  }
  //</editor-fold>
}
