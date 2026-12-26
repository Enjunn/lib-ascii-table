package net.enjun.ewer.lib.asciitable;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class TablePrinter {

  private static final int PADDING = 1;

  /**
   * Example:
   * <pre>
   *     Name    Diameter  Mass  Atmosphere
   *  1  Mercury   0.382    0.06              minimal
   *  2    Venus   0.949    0.82     Carbon dioxide, Nitrogen
   *  3    Earth   1.000    1.00      Nitrogen, Oxygen, Argon
   *  4     Mars   0.532    0.11  Carbon dioxide, Nitrogen, Argon
   *     Average   0.716    0.50
   * </pre>
   */
  public static final Character[] NO_BORDERS = new Character[29];

  /**
   * Example:
   * <pre>
   * +---+---------+----------+------+---------------------------------+
   * |   |  Name   | Diameter | Mass | Atmosphere                      |
   * +---+---------+----------+------+---------------------------------+
   * | 1 | Mercury |  0.382   | 0.06 |             minimal             |
   * +---+---------+----------+------+---------------------------------+
   * | 2 |   Venus |  0.949   | 0.82 |    Carbon dioxide, Nitrogen     |
   * +---+---------+----------+------+---------------------------------+
   * | 3 |   Earth |  1.000   | 1.00 |     Nitrogen, Oxygen, Argon     |
   * +---+---------+----------+------+---------------------------------+
   * | 4 |    Mars |  0.532   | 0.11 | Carbon dioxide, Nitrogen, Argon |
   * +---+---------+----------+------+---------------------------------+
   * |   | Average |  0.716   | 0.50 |                                 |
   * +---+---------+----------+------+---------------------------------+
   * </pre>
   */
  public static final Character[] BASIC_ASCII = {'+', '-', '+', '+', '|', '|', '|', '+', '-',
                                                 '+', '+', '|', '|', '|', '+', '-', '+', '+', '+', '-', '+', '+', '|', '|', '|', '+', '-', '+', '+'};

  /**
   * Example:
   * <pre>
   * +---+---------+----------+------+---------------------------------+
   * |   |  Name   | Diameter | Mass | Atmosphere                      |
   * +---+---------+----------+------+---------------------------------+
   * | 1 | Mercury |  0.382   | 0.06 |             minimal             |
   * | 2 |   Venus |  0.949   | 0.82 |    Carbon dioxide, Nitrogen     |
   * | 3 |   Earth |  1.000   | 1.00 |     Nitrogen, Oxygen, Argon     |
   * | 4 |    Mars |  0.532   | 0.11 | Carbon dioxide, Nitrogen, Argon |
   * +---+---------+----------+------+---------------------------------+
   * |   | Average |  0.716   | 0.50 |                                 |
   * +---+---------+----------+------+---------------------------------+
   * </pre>
   */
  public static final Character[] BASIC_ASCII_NO_DATA_SEPARATORS = {'+', '-', '+', '+', '|', '|', '|', '+', '-',
                                                                    '+', '+', '|', '|', '|', null, null, null, null, '+', '-', '+', '+', '|', '|', '|', '+', '-', '+', '+'};

  /**
   * Example:
   * <pre>
   *    |  Name   | Diameter | Mass | Atmosphere
   * ---+---------+----------+------+---------------------------------
   *  1 | Mercury |  0.382   | 0.06 |             minimal
   *  2 |   Venus |  0.949   | 0.82 |    Carbon dioxide, Nitrogen
   *  3 |   Earth |  1.000   | 1.00 |     Nitrogen, Oxygen, Argon
   *  4 |    Mars |  0.532   | 0.11 | Carbon dioxide, Nitrogen, Argon
   * ---+---------+----------+------+---------------------------------
   *    | Average |  0.716   | 0.50 |
   * </pre>
   */
  public static final Character[] BASIC_ASCII_NO_DATA_SEPARATORS_NO_OUTSIDE_BORDER = {null, null, null, null, null,
                                                                                      '|', null, null, '-', '+', null, null, '|', null, null, null, null, null, null, '-', '+', null, null, '|', null, null, null, null, null};

  /**
   * Example:
   * <pre>
   *    |  Name   | Diameter | Mass | Atmosphere
   * ---+---------+----------+------+---------------------------------
   *  1 | Mercury |  0.382   | 0.06 |             minimal
   * ---+---------+----------+------+---------------------------------
   *  2 |   Venus |  0.949   | 0.82 |    Carbon dioxide, Nitrogen
   * ---+---------+----------+------+---------------------------------
   *  3 |   Earth |  1.000   | 1.00 |     Nitrogen, Oxygen, Argon
   * ---+---------+----------+------+---------------------------------
   *  4 |    Mars |  0.532   | 0.11 | Carbon dioxide, Nitrogen, Argon
   * ---+---------+----------+------+---------------------------------
   *    | Average |  0.716   | 0.50 |
   * </pre>
   */
  public static final Character[] BASIC_ASCII_NO_OUTSIDE_BORDER = {null, null, null, null, null, '|', null,
                                                                   null, '-', '+', null, null, '|', null, null, '-', '+', null, null, '-', '+', null, null, '|', null, null, null, null, null};

  /**
   * Example:
   * <pre>
   * ╔═══╤═════════╤══════════╤══════╤═════════════════════════════════╗
   * ║   │  Name   │ Diameter │ Mass │ Atmosphere                      ║
   * ╠═══╪═════════╪══════════╪══════╪═════════════════════════════════╣
   * ║ 1 │ Mercury │  0.382   │ 0.06 │             minimal             ║
   * ╟───┼─────────┼──────────┼──────┼─────────────────────────────────╢
   * ║ 2 │   Venus │  0.949   │ 0.82 │    Carbon dioxide, Nitrogen     ║
   * ╟───┼─────────┼──────────┼──────┼─────────────────────────────────╢
   * ║ 3 │   Earth │  1.000   │ 1.00 │     Nitrogen, Oxygen, Argon     ║
   * ╟───┼─────────┼──────────┼──────┼─────────────────────────────────╢
   * ║ 4 │    Mars │  0.532   │ 0.11 │ Carbon dioxide, Nitrogen, Argon ║
   * ╠═══╪═════════╪══════════╪══════╪═════════════════════════════════╣
   * ║   │ Average │  0.716   │ 0.50 │                                 ║
   * ╚═══╧═════════╧══════════╧══════╧═════════════════════════════════╝
   * </pre>
   */
  public static final Character[] FANCY_ASCII = {'╔', '═', '╤', '╗', '║', '│', '║', '╠', '═',
                                                 '╪', '╣', '║', '│', '║', '╟', '─', '┼', '╢', '╠', '═', '╪', '╣', '║', '│', '║', '╚', '═', '╧', '╝'};

  /**
   * Example:
   * <pre>
   * +---+---------+----------+------+---------------------------------+
   * |   | Name    | Diameter | Mass | Atmosphere                      |
   * +===+=========+==========+======+=================================+
   * | 1 | Mercury |    0.382 | 0.06 |                         minimal |
   * +---+---------+----------+------+---------------------------------+
   * | 2 |   Venus |    0.949 | 0.82 |        Carbon dioxide, Nitrogen |
   * +---+---------+----------+------+---------------------------------+
   * | 3 |   Earth |    1.000 | 1.00 |         Nitrogen, Oxygen, Argon |
   * +---+---------+----------+------+---------------------------------+
   * | 4 |    Mars |    0.532 | 0.11 | Carbon dioxide, Nitrogen, Argon |
   * +---+---------+----------+------+---------------------------------+
   * |   | Average | 0.716    | 0.50 |                                 |
   * +---+---------+----------+------+---------------------------------+
   * </pre>
   *
   * @see
   * <a href="https://docutils.sourceforge.io/docs/ref/rst/restructuredtext.html#tables">reStructuredText
   * Markup Specification</a>
   */
  public static final Character[] RE_STRUCTURED_TEXT = {'+', '-', '+', '+', '|', '|', '|', '+', '=',
                                                        '+', '+', '|', '|', '|', '+', '-', '+', '+', '+', '-', '+', '+', '|', '|', '|', '+', '-', '+', '+'};

  static void writeTable(OutputStreamWriter osw, String lineSeparator, Character[] border, Column[] rawColumns, Object[][] data, Styler styler, Integer maxTableWidth) throws IOException {
    writeTable(osw, lineSeparator, border, rawColumns, data, styler, maxTableWidth, null, false);
  }

  static void writeTable(OutputStreamWriter osw, String lineSeparator, Character[] border, Column[] rawColumns, Object[][] data, Styler styler, Integer maxTableWidth, Integer fixedTableWidth, boolean ambiguousWide) throws IOException {
    if (border.length != NO_BORDERS.length) {
      throw new IllegalArgumentException("Border characters array must be exactly " + NO_BORDERS.length + " elements long");
    }

    String[][] stringData = objectArrayToString(rawColumns, data);
    int numColumns = getNumColumns(rawColumns, data);
    Column[] columns = IntStream.range(0, numColumns)
            .mapToObj(index -> index < rawColumns.length ? rawColumns[index] : new Column())
            .filter(Column::isVisible)
            .toArray(Column[]::new);

    writeTable(osw, lineSeparator, border, columns, stringData, styler, maxTableWidth, fixedTableWidth, ambiguousWide);
  }

  private static void writeTable(OutputStreamWriter osw, String lineSeparator, Character[] border, Column[] columns, String[][] data, Styler styler, Integer maxTableWidth) throws IOException {
    writeTable(osw, lineSeparator, border, columns, data, styler, maxTableWidth, null, false);
  }

  private static void writeTable(OutputStreamWriter osw, String lineSeparator, Character[] border, Column[] columns, String[][] data, Styler styler, Integer maxTableWidth, Integer fixedTableWidth, boolean ambiguousWide) throws IOException {
    int[] colWidths = getColWidths(columns, data, border, maxTableWidth, fixedTableWidth, ambiguousWide);
    OverflowBehaviour[] overflows = Arrays.stream(columns).map(Column::getOverflowBehaviour).toArray(OverflowBehaviour[]::new);
    boolean insertNewline = writeLine(osw, colWidths, border[0], border[1], border[2], border[3]);

    if (Arrays.stream(columns).map(Column::getHeader).anyMatch(Objects::nonNull)) {
      HorizontalAlign[] aligns = Arrays.stream(columns).map(Column::getHeaderAlign).toArray(HorizontalAlign[]::new);
      String[] header = Arrays.stream(columns).map(Column::getHeader).toArray(String[]::new);
      if (insertNewline) {
        osw.write(lineSeparator);
      }
      writeData(osw, colWidths, overflows, aligns, header, border[4], border[5], border[6], lineSeparator,
                styler == null ? null : (col, rows) -> styler.styleHeader(columns[col], col, rows), ambiguousWide);
      osw.write(lineSeparator);
      insertNewline = writeLine(osw, colWidths, border[7], border[8], border[9], border[10]);
    }

    HorizontalAlign[] dataAligns = Arrays.stream(columns).map(Column::getDataAlign).toArray(HorizontalAlign[]::new);
    for (int i = 0; i < data.length; i++) {
      if (insertNewline) {
        osw.write(lineSeparator);
      }
      int row = i;
      writeData(osw, colWidths, overflows, dataAligns, data[i], border[11], border[12], border[13], lineSeparator,
                styler == null ? null : (col, rows) -> styler.styleCell(columns[col], row, col, rows), ambiguousWide);
      if (i < data.length - 1) {
        osw.write(lineSeparator);
        insertNewline = writeLine(osw, colWidths, border[14], border[15], border[16], border[17]);
      }
    }

    if (Arrays.stream(columns).map(Column::getFooter).anyMatch(Objects::nonNull)) {
      osw.write(lineSeparator);
      HorizontalAlign[] aligns = Arrays.stream(columns).map(Column::getFooterAlign).toArray(HorizontalAlign[]::new);
      String[] footer = Arrays.stream(columns).map(Column::getFooter).toArray(String[]::new);
      insertNewline = writeLine(osw, colWidths, border[18], border[19], border[20], border[21]);
      if (insertNewline) {
        osw.write(lineSeparator);
      }
      writeData(osw, colWidths, overflows, aligns, footer, border[22], border[23], border[24], lineSeparator,
                styler == null ? null : (col, rows) -> styler.styleFooter(columns[col], col, rows), ambiguousWide);
    }

    if (border[26] != null) {
      osw.write(lineSeparator);
    }
    writeLine(osw, colWidths, border[25], border[26], border[27], border[28]);
  }

  /**
   * Returns a line/border row in the resulting table
   */
  private static boolean writeLine(OutputStreamWriter osw, int[] colWidths, Character left, Character middle, Character columnSeparator, Character right) throws IOException {
    if (middle == null) {
      return false;
    }
    if (left != null) {
      osw.append(left);
    }
    for (int col = 0; col < colWidths.length; col++) {
      writeRepeated(osw, middle, colWidths[col]);
      if (columnSeparator != null && col != colWidths.length - 1) {
        osw.write(columnSeparator);
      }
    }
    if (right != null) {
      osw.append(right);
    }
    return true;
  }

  /**
   * Returns list of rows in resulting table for a given header/data row. A
   * single header/data row may produce multiple rows in the resulting table if:
   * - Contents of a row exceed maxCharInLine for that row - Contents of a row
   * we're already multiline
   */
  @SuppressWarnings("deprecated")
  private static void writeData(OutputStreamWriter osw, int[] colWidths, OverflowBehaviour[] overflows, HorizontalAlign[] horizontalAligns,
                                String[] contents, Character left, Character columnSeparator, Character right, String lineSeparator,
                                BiFunction<Integer, List<String>, List<String>> styler, boolean ambiguousWide) throws IOException {
    List<List<String>> linesContents = IntStream.range(0, colWidths.length)
            .mapToObj(i -> {
              String text = i < contents.length ? contents[i] : "";
              text = text != null ? text : "";
              return LineUtils.lines(text)
                      .flatMap(paragraph -> {
                        int limit = colWidths[i] - 2 * PADDING;
                        if (DisplayWidth.width(paragraph, ambiguousWide) <= limit) {
                          return Stream.of(paragraph);
                        }
                        return DisplayWidth.fit(paragraph, limit, overflows[i], ambiguousWide).stream();
                      })
                      .collect(Collectors.toList());
            })
            .collect(Collectors.toList());
    int numLines = linesContents.stream()
            .mapToInt(List::size)
            .max().orElse(0);

    List<List<String>> justifiedLinesContents = styler == null ? null : IntStream.range(0, colWidths.length)
            .mapToObj(col -> styler.apply(col, IntStream.range(0, numLines)
                                          .mapToObj(i -> justify(i < linesContents.get(col).size() ? linesContents.get(col).get(i) : "", horizontalAligns[col], colWidths[col], PADDING, ambiguousWide))
                                          .collect(Collectors.toList())))
            .collect(Collectors.toList());

    for (int line = 0; line < numLines; line++) {
      if (left != null) {
        osw.append(left);
      }
      for (int col = 0; col < colWidths.length; col++) {
        if (justifiedLinesContents == null) {
          String item = linesContents.get(col).size() <= line ? "" : linesContents.get(col).get(line);
          writeJustified(osw, item, horizontalAligns[col], colWidths[col], PADDING, ambiguousWide);
        } else {
          osw.write(justifiedLinesContents.get(col).get(line));
        }
        if (columnSeparator != null && col != colWidths.length - 1) {
          osw.write(columnSeparator);
        }
      }
      if (right != null) {
        osw.append(right);
      }
      if (line < numLines - 1) {
        osw.write(lineSeparator);
      }
    }
  }

  /**
   * Returns the width of each column in the resulting table
   */
  static int[] getColWidths(Column[] columns, String[][] data, Character[] border, Integer maxTableWidth) {
    return getColWidths(columns, data, border, maxTableWidth, null, false);
  }

  static int[] getColWidths(Column[] columns, String[][] data, Character[] border, Integer maxTableWidth, Integer fixedTableWidth, boolean ambiguousWide) {
    int[] result = new int[columns.length];
    String current;

    for (String[] dataRow : data) {
      for (int col = 0; col < dataRow.length && col < result.length; col++) {
        current = dataRow[col];
        if (current == null) {
          continue;
        }
        result[col] = Math.max(result[col], DisplayWidth.maxLineWidth(current, ambiguousWide));
      }
    }

    for (int col = 0; col < columns.length; col++) {
      int length = result[col];
      current = columns[col].getHeader();
      if (current != null) {
        length = Math.max(length, DisplayWidth.maxLineWidth(current, ambiguousWide));
      }

      current = columns[col].getFooter();
      if (current != null) {
        length = Math.max(length, DisplayWidth.maxLineWidth(current, ambiguousWide));
      }
      result[col] = Math.max(Math.min(columns[col].getMaxWidth(), length + 2 * PADDING), columns[col].getMinWidth());
    }

    int borderWidth = borderWidth(border, columns.length);
    Integer ceiling = fixedTableWidth != null ? fixedTableWidth : maxTableWidth;
    if (ceiling != null) {
      shrinkToWidth(columns, result, borderWidth, ceiling);
    }
    if (fixedTableWidth != null) {
      padToWidth(columns, result, borderWidth, fixedTableWidth);
    }
    return result;
  }

  private static int borderWidth(Character[] border, int columnCount) {
    return (border[4] != null ? 1 : 0) + (border[6] != null ? 1 : 0) + (border[5] != null ? Math.max(columnCount - 1, 0) : 0);
  }

  private static void shrinkToWidth(Column[] columns, int[] result, int borderWidth, int maxTableWidth) {
    int[] minWidths = new int[columns.length];
    int totalMinWidth = 0;
    int totalCurrentWidth = 0;
    for (int i = 0; i < result.length; i++) {
      if (columns[i].isNoTruncate()) {
        // key columns keep content width; flexible columns absorb the squeeze
        minWidths[i] = result[i];
      } else {
        minWidths[i] = Math.max(columns[i].getMinWidth(), 2 * PADDING + Math.min(result[i], 1));
      }
      totalMinWidth += minWidths[i];
      totalCurrentWidth += result[i];
    }

    if (totalCurrentWidth + borderWidth <= maxTableWidth) {
      return;
    }

    int totalSlack = totalCurrentWidth - totalMinWidth;
    if (totalSlack < totalCurrentWidth + borderWidth - maxTableWidth) {
      throw new IllegalArgumentException("Max table width " + maxTableWidth
              + " is too small to fit the minimum column widths totaling " + (totalMinWidth + borderWidth) + ".");
    }

    int slackDeficit = maxTableWidth - borderWidth - totalMinWidth;
    double ratio = totalSlack == 0 ? 0 : slackDeficit / (double) totalSlack;
    double[] remainders = new double[result.length];
    for (int i = 0; i < result.length; i++) {
      double exactShare = (result[i] - minWidths[i]) * ratio;
      int flooredShare = (int) exactShare;
      remainders[i] = exactShare - flooredShare;
      result[i] = minWidths[i] + flooredShare;
      slackDeficit -= flooredShare;
    }

    for (int i = 0; i < slackDeficit; i++) {
      int maxAt = 0;
      for (int j = 1; j < remainders.length; j++) {
        maxAt = remainders[j] > remainders[maxAt] ? j : maxAt;
      }
      remainders[maxAt] = -1;
      result[maxAt]++;
    }
  }

  private static void padToWidth(Column[] columns, int[] result, int borderWidth, int fixedTableWidth) {
    int total = borderWidth;
    for (int width : result) {
      total += width;
    }
    int extra = fixedTableWidth - total;
    if (extra <= 0 || result.length == 0) {
      return;
    }
    // noTruncate only blocks shrink; growth stops at each column's maxWidth
    int cursor = 0;
    int stalled = 0;
    while (extra > 0 && stalled < result.length) {
      int i = cursor % result.length;
      cursor++;
      if (result[i] < columns[i].getMaxWidth()) {
        result[i]++;
        extra--;
        stalled = 0;
      } else {
        stalled++;
      }
    }
  }

  /**
   * Returns maximum number of columns between the header or any of the data
   * rows
   */
  private static int getNumColumns(Column[] columns, Object[][] data) {
    return Arrays.stream(data)
            .mapToInt(cols -> cols.length)
            .reduce(columns.length, Math::max);
  }

  static String justify(String str, HorizontalAlign align, int length, int minPadding) {
    return justify(str, align, length, minPadding, false);
  }

  static String justify(String str, HorizontalAlign align, int length, int minPadding, boolean ambiguousWide) {
    ByteArrayOutputStream baos = new ByteArrayOutputStream(length);
    try (OutputStreamWriter osw = new OutputStreamWriter(baos)) {
      writeJustified(osw, str, align, length, minPadding, ambiguousWide);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    return baos.toString();
  }

  /**
   * Justify the string to a given horizontal alignment by padding it with
   * spaces. Before justifying the string, a minimum padding is applied to both
   * sides. The new length is the total length, including the min padding. If
   * passed string is already of length or longer, the string is returned
   * unaltered.
   *
   * @param str        String to justify
   * @param align      Horizontal alignment
   * @param length     Total new length
   * @param minPadding Length of padding to apply from both left and right
   *                   before justifying
   */
  static void writeJustified(OutputStreamWriter osw, String str, HorizontalAlign align, int length, int minPadding) throws IOException {
    writeJustified(osw, str, align, length, minPadding, false);
  }

  static void writeJustified(OutputStreamWriter osw, String str, HorizontalAlign align, int length, int minPadding, boolean ambiguousWide) throws IOException {
    int visible = DisplayWidth.width(str, ambiguousWide);
    if (visible < length) {
      int leftPadding = align == HorizontalAlign.LEFT ? minPadding
                        : align == HorizontalAlign.CENTER ? (length - visible) / 2
                          : length - visible - minPadding;

      writeRepeated(osw, ' ', leftPadding);
      osw.write(str);
      writeRepeated(osw, ' ', length - visible - leftPadding);
    } else {
      osw.write(str);
    }
  }

  private static void writeRepeated(OutputStreamWriter osw, char c, int num) throws IOException {
    char[] array = new char[num];
    Arrays.fill(array, c);
    osw.write(array);
  }

  private static String[][] objectArrayToString(Column[] columns, Object[][] array) {
    int[] numInvisible = new int[Math.max(1, columns.length)];
    for (int i = 0; i < columns.length; i++) {
      numInvisible[i] = (i == 0 ? 0 : numInvisible[i - 1]) + (columns[i].isVisible() ? 0 : 1);
    }

    if (numInvisible[numInvisible.length - 1] == 0 && array instanceof String[][]) {
      return (String[][]) array;
    }

    String[][] stringArray = new String[array.length][];
    for (int i = 0; i < stringArray.length; i++) {
      stringArray[i] = new String[array[i].length - numInvisible[Math.min(numInvisible.length, array[i].length) - 1]];
      for (int j = 0, k = 0; k < stringArray[i].length; j++) {
        if (j < columns.length && !columns[j].isVisible()) {
          continue;
        }
        stringArray[i][k++] = array[i][j] == null ? null : array[i][j].toString();
      }
    }
    return stringArray;
  }

  // ===== Public API =====
  public static <T> String getTable(Collection<T> objects, List<ColumnData<T>> columns) {
    return builder().data(objects, columns).asString();
  }

  public static <T> String getTable(Character[] border, Collection<T> objects, List<ColumnData<T>> columns) {
    return builder().data(objects, columns).border(border).asString();
  }

  public static String getTable(Object[][] data) {
    return builder().data(data).asString();
  }

  public static String getTable(String[] header, Object[][] data) {
    return builder().header(header).data(data).asString();
  }

  public static String getTable(String[] header, String[] footer, Object[][] data) {
    return builder().header(header).footer(footer).data(data).asString();
  }

  public static String getTable(Character[] border, String[] header, String[] footer, Object[][] data) {
    return builder().header(header).footer(footer).border(border).data(data).asString();
  }

  public static String getTable(Column[] columns, Object[][] data) {
    return builder().data(columns, data).asString();
  }

  public static String getTable(Character[] border, Column[] rawColumns, Object[][] data) {
    return builder().data(rawColumns, data).border(border).asString();
  }

  public static TableBuilder builder() {
    return new TableBuilder();
  }

  /** Create an empty mutable table. */
  public static Table table() {
    return Table.create();
  }
}
