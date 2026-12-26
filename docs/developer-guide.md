# Developer guide — lib-ascii-table

How to print ASCII tables with this library: the mutable `Table`, the one-shot `TablePrinter` helpers, columns, width, overflow, borders and data separators, Unicode, and ANSI color.

If you only need coordinates and a first print, start at the [README](../README.md). Agents: start at [AGENTS.md](../AGENTS.md).

## Who this is for

Someone who needs a monospaced table in a console, a log, or a file. The library measures display columns, so icons, CJK glyphs, and ANSI color stay aligned.

This jar is a dependency-free fork of [freva/ascii-table](https://github.com/freva/ascii-table) 1.13.0, itself based on [nedtwigg/asciitable](https://github.com/nedtwigg/asciitable) and [klaus31/ascii-art-table](https://github.com/klaus31/ascii-art-table). Public types live in `net.enjun.ewer.lib.asciitable`.

## Maven

Coordinates: `enjun.ewer.lib:ascii-table:1.0.0`. Language: JDK 21. Parent: `enjun.pom:enjun-lib:1.0.0`. Runtime dependencies: none. Tests: JUnit 4.13.2 from the parent.

```xml
<dependency>
  <groupId>enjun.ewer.lib</groupId>
  <artifactId>ascii-table</artifactId>
  <version>1.0.0</version>
</dependency>
```

```text
compile 'enjun.ewer.lib:ascii-table:1.0.0'
```

Project path: `~/Workspace/lib/oss/lib-ascii-table`.

```java
import net.enjun.ewer.lib.asciitable.Ansi;
import net.enjun.ewer.lib.asciitable.TablePrinter;
import net.enjun.ewer.lib.asciitable.TableCollector;
import net.enjun.ewer.lib.asciitable.Column;
import net.enjun.ewer.lib.asciitable.ColumnData;
import net.enjun.ewer.lib.asciitable.DisplayWidth;
import net.enjun.ewer.lib.asciitable.HorizontalAlign;
import net.enjun.ewer.lib.asciitable.OverflowBehaviour;
import net.enjun.ewer.lib.asciitable.Styler;
import net.enjun.ewer.lib.asciitable.Table;
import net.enjun.ewer.lib.asciitable.Unicode;
```

## Two ways to print

| Need | Use |
|---|---|
| Build, edit, then print | `Table.create()` or `TablePrinter.table()` |
| Print a finished array or collection once | `TablePrinter.getTable(...)` or `TablePrinter.builder()` |
| Collect a stream into a table string | `TableCollector.toTable(...)` |

`Table` is the mutable path. Column names are headers and map keys. Rows can be added, cells updated, columns and rows removed.

The classic helpers take data that is already complete and return a string (or write to a stream). They keep the original freva surface: headers, footers, `Column.with(...)` getters, alignments, min/max width, overflow, and border styles.

## Mutable table

```java
import java.util.HashMap;
import java.util.Map;
import net.enjun.ewer.lib.asciitable.Ansi;
import net.enjun.ewer.lib.asciitable.Table;
import net.enjun.ewer.lib.asciitable.Unicode;

Table table = Table.create().maxWidth(80);
table.addColumn("Id").noTruncate();
table.addColumn("Name");
table.addColumn("Mass").format("%.2f");
table.addColumn("Status");

table.addRow("PK-1", "Earth", 1.0, Ansi.format(Unicode.CHECK + " OK", Ansi.GREEN));
table.addRow("PK-2", "Mars"); // missing Mass and Status become empty cells

Map<String, Object> row = new HashMap<>();
row.put("Id", "PK-3");
row.put("Name", "Venus");
row.put("Mass", 0.82);
row.put("Status", "HOLD");
table.addRow(row);

table.setCell(0, "Status", "READY");
table.removeColumn("Status");
System.out.println(table);
```

`Table.create()` and `TablePrinter.table()` both return an empty table. `toString()` renders the table.

### Columns

`addColumn("Name")` uses the name as the header and as the key for `addRow(Map)` and `setCell(row, name, value)`. `addColumn()` adds an unnamed column. `addColumn(column)` accepts a prepared `Column`.

`addColumn` returns the live `Column`, so alignment, width, overflow, visibility, `noTruncate()`, `fixedWidth(...)`, and `format(...)` can be set on the same call.

A `Table` column sizes to its content until a table or column width is set. Overflow on a squeezed `Table` column defaults to `ELLIPSIS_RIGHT`.

### Rows and cells

| Call | Behavior |
|---|---|
| `addRow(Object...)` | Positional values. A short row pads with empty cells. A long row adds unnamed columns. `null` cells print empty. |
| `addRow(Collection)` | Same, in collection order. |
| `addRow(Map)` | Keys are column headers. Unknown keys add columns. Missing keys become empty cells. |
| `setCell(row, col, value)` | Replace one cell. Extra indexes extend the table. Negative indexes are ignored. |
| `setCell(row, name, value)` | Same, by column name. An unknown name adds a column. |
| `removeColumn(index)` / `removeColumn(name)` | Drop a column. Out-of-range indexes and unknown names are ignored. |
| `removeRow(index)` | Drop a row. Out-of-range indexes are ignored. |
| `getCell(row, col)` | Formatted cell text, or empty if out of range. |
| `getColumn(index)` / `getColumn(name)` | The live column, or `null`. |

Row addition is forgiving. A malformed shape is the caller's responsibility.

`Table` stores the original cell `Object`. `Column.format` is applied when the cell is read or the table is printed, so a pattern set after rows were added still formats earlier cells.

### Format patterns

```java
table.addColumn("Mass").format("%.2f");
table.addRow("Earth", 1.0);   // prints 1.00
table.addRow("Mars", "n/a");  // prints n/a
```

`format` is a `String.format` pattern. A `null` or empty pattern leaves the raw `toString()`. If the pattern cannot be applied, the raw value is printed and formatting does not throw. Java's `"%0.2f"` is invalid (`0` needs a width); use `"%.2f"` or `"%04.2f"`. A `null` cell stays empty even when a format is set.

### Table width

`maxWidth` and `fixedWidth` include borders.

- `maxWidth(n)` is a ceiling. Flexible columns shrink first. A `noTruncate()` column keeps its content width when squeezed. `noTruncate()` does not block growth.
- `fixedWidth(n)` is exact when the columns can absorb the difference. Narrow tables grow columns that are still under their max width. Wide tables shrink them. A column at max width stays there. If every column is at max, the printed table may be narrower than `n`.
- `column.fixedWidth(n)` sets that column's min and max to `n`, including cell padding.
- If the minimum widths cannot fit, printing throws `IllegalArgumentException`.

When a `Table` column is squeezed, the default overflow is a trailing `…`.

### Other table settings

| Call | Default |
|---|---|
| `border(Character[])` | `TablePrinter.BASIC_ASCII` |
| `lineSeparator(String)` | `System.lineSeparator()` |
| `styler(Styler)` | none |
| `ambiguousWide(boolean)` | `false` (East Asian Ambiguous characters count as one column) |
| `asString()` / `writeTo(OutputStream)` | caller closes the stream |

An empty table (no columns) writes nothing.

## Classic one-shot tables

```java
import net.enjun.ewer.lib.asciitable.TablePrinter;

String[] headers = {"", "Name", "Diameter", "Mass", "Atmosphere"};
String[][] data = {
        {"1", "Mercury", "0.382", "0.06", "minimal"},
        {"2", "Venus", "0.949", "0.82", "Carbon dioxide, Nitrogen"},
        {"3", "Earth", "1.000", "1.00", "Nitrogen, Oxygen, Argon"},
        {"4", "Mars", "0.532", "0.11", "Carbon dioxide, Nitrogen, Argon"}};

System.out.println(TablePrinter.getTable(headers, data));
```

Prints:

```
+---+---------+----------+------+---------------------------------+
|   | Name    | Diameter | Mass | Atmosphere                      |
+---+---------+----------+------+---------------------------------+
| 1 | Mercury |    0.382 | 0.06 |                         minimal |
+---+---------+----------+------+---------------------------------+
| 2 |   Venus |    0.949 | 0.82 |        Carbon dioxide, Nitrogen |
+---+---------+----------+------+---------------------------------+
| 3 |   Earth |    1.000 | 1.00 |         Nitrogen, Oxygen, Argon |
+---+---------+----------+------+---------------------------------+
| 4 |    Mars |    0.532 | 0.11 | Carbon dioxide, Nitrogen, Argon |
+---+---------+----------+------+---------------------------------+
```

Other `getTable` overloads:

- `getTable(Object[][] data)`
- `getTable(String[] header, String[] footer, Object[][] data)`
- `getTable(Character[] border, String[] header, String[] footer, Object[][] data)`
- `getTable(Column[] columns, Object[][] data)`
- `getTable(Character[] border, Column[] columns, Object[][] data)`
- `getTable(Collection<T> objects, List<ColumnData<T>> columns)`
- `getTable(Character[] border, Collection<T> objects, List<ColumnData<T>> columns)`

## Collections

`Column.with(getter)` binds a column to a property. The getter returns the cell string.

```java
import java.util.Arrays;
import java.util.List;
import net.enjun.ewer.lib.asciitable.TablePrinter;
import net.enjun.ewer.lib.asciitable.Column;

List<Planet> planets = Arrays.asList(
        new Planet(1, "Mercury", 0.382, 0.06, "minimal"),
        new Planet(2, "Venus", 0.949, 0.82, "Carbon dioxide, Nitrogen"),
        new Planet(3, "Earth", 1.0, 1.0, "Nitrogen, Oxygen, Argon"),
        new Planet(4, "Mars", 0.532, 0.11, "Carbon dioxide, Nitrogen, Argon"));

System.out.println(TablePrinter.getTable(planets, Arrays.asList(
        new Column().with(planet -> Integer.toString(planet.num)),
        new Column().header("Name").with(planet -> planet.name),
        new Column().header("Diameter").with(planet -> String.format("%.03f", planet.diameter)),
        new Column().header("Mass").with(planet -> String.format("%.02f", planet.mass)),
        new Column().header("Atmosphere").with(planet -> planet.atmosphere))));
```

If the column also has `format(...)`, `ColumnData` applies that pattern to the getter result. A failed format falls back to the getter string.

## Streams

`TableCollector` maps each element to a row as it arrives. The stream does not have to be collected into a `List` first. Row order follows encounter order, so an ordered parallel stream prints the same table as a sequential one.

```java
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.stream.Stream;
import net.enjun.ewer.lib.asciitable.TablePrinter;
import net.enjun.ewer.lib.asciitable.TableCollector;
import net.enjun.ewer.lib.asciitable.Column;
import net.enjun.ewer.lib.asciitable.HorizontalAlign;

try (Stream<String> lines = Files.lines(Paths.get("planets.csv"))) {
    String table = lines
            .skip(1)
            .map(line -> parsePlanet(line))
            .collect(TableCollector.toTable(
                    new Column().with(planet -> Integer.toString(planet.num)),
                    new Column().header("Name").with(planet -> planet.name),
                    new Column().header("Diameter").dataAlign(HorizontalAlign.RIGHT)
                            .with(planet -> String.format("%.03f", planet.diameter))));
    System.out.println(table);
}
```

Columns may also be passed as a `List<ColumnData<T>>`. Either form accepts a border style as the first argument:

```java
String table = planets.stream()
        .collect(TableCollector.toTable(TablePrinter.FANCY_ASCII, columns));
```

## Column settings

A standalone `Column` (the classic API) defaults to:

| Setting | Default |
|---|---|
| Header align | `LEFT` |
| Data align | `RIGHT` |
| Footer align | `LEFT` |
| Min width | `0` |
| Max width | `80` |
| Overflow | `NEWLINE` |
| Visible | `true` |

`maxWidth` includes the padding inside the cell. Data alignment, header alignment, and footer alignment are independent:

```java
new Column().header("Name")
        .headerAlign(HorizontalAlign.CENTER)
        .dataAlign(HorizontalAlign.LEFT)
        .with(planet -> planet.name);
```

`visible(false)` drops the column from the printed table. `minWidth(n)` keeps a column from shrinking below `n`. `fixedWidth(n)` locks min and max at `n`. `footer("Average")` prints a summary row. `header(...)` / `footer(...)` on the builder cannot be combined with `Column[]` data.

### Overflow

When a cell is wider than the column, `OverflowBehaviour` chooses the cut:

| Value | Result |
|---|---|
| `NEWLINE` | Wrap onto more lines. Default for a standalone `Column`. |
| `CLIP_LEFT` | Drop characters from the left. |
| `CLIP_RIGHT` | Drop characters from the right. |
| `ELLIPSIS_LEFT` | Clip from the left and prefix `…`. |
| `ELLIPSIS_RIGHT` | Clip from the right and suffix `…`. Default when a `Table` column is squeezed. |
| `ELLIPSIS_CENTER` | Keep both ends and replace the middle with `…`. |

`CLIP` and `ELLIPSIS` are deprecated aliases of `CLIP_RIGHT` and `ELLIPSIS_RIGHT`.

Existing line breaks in a cell are preserved. You can wrap text yourself before printing.

### Max table width on the builder

```java
System.out.println(TablePrinter.builder()
        .data(planets, Arrays.asList(
                new Column().with(planet -> Integer.toString(planet.num)),
                new Column().minWidth(10).with(planet -> planet.name),
                new Column().with(planet -> String.format("%.03f", planet.diameter)),
                new Column().with(planet -> String.format("%.02f", planet.mass)),
                new Column().maxWidth(12).with(planet -> planet.atmosphere)))
        .maxTableWidth(50)
        .asString());
```

`maxTableWidth` includes borders. Flexible columns share the squeeze.

## Builder

`TablePrinter.builder()` sets the line separator, border, styler, header, footer, data, and max table width, then `asString()` or `writeTo(OutputStream)`. The caller closes the stream. `header`/`footer` cannot be combined with `Column[]`. Data must be set.

```java
import java.nio.file.Files;
import java.nio.file.Paths;
import java.io.OutputStream;
import net.enjun.ewer.lib.asciitable.TablePrinter;

try (OutputStream fos = Files.newOutputStream(Paths.get("table.txt"))) {
    TablePrinter.builder()
            .lineSeparator("\r\n")
            .border(TablePrinter.BASIC_ASCII_NO_OUTSIDE_BORDER)
            .data(planets, columns)
            .writeTo(fos);
}
```

## Format a table

The printed look is a border style: a `Character[]` of length 29. Default is `TablePrinter.BASIC_ASCII`, a full `+ - |` grid with a rule between every data row.

The examples below use this table:

```java
Table table = Table.create();
table.addColumn("Name");
table.addColumn("Mass");
table.addRow("Earth", "1.00");
table.addRow("Mars", "0.11");
```

Default print:

```
+-------+------+
| Name  | Mass |
+-------+------+
| Earth | 1.00 |
+-------+------+
|  Mars | 0.11 |
+-------+------+
```

### Set a border

Pass a built-in constant, or a custom 29-slot array, on whichever printer you use:

```java
table.border(TablePrinter.FANCY_ASCII);

TablePrinter.getTable(TablePrinter.FANCY_ASCII, headers, null, data);

TablePrinter.builder()
        .border(TablePrinter.FANCY_ASCII)
        .data(planets, columns)
        .asString();

planets.stream()
        .collect(TableCollector.toTable(TablePrinter.FANCY_ASCII, columns));
```

`maxWidth` and `fixedWidth` include borders. The counted border width is the header row: left edge, right edge, and the `|` between columns. Dropping those header pieces leaves more of the budget for cell text.

### Built-in styles

| Constant | Look |
|---|---|
| `BASIC_ASCII` | Full `+ - \|` grid, rules between data rows |
| `BASIC_ASCII_NO_DATA_SEPARATORS` | Full outside border, header rule, no rules between data rows |
| `BASIC_ASCII_NO_OUTSIDE_BORDER` | Inner grid only |
| `BASIC_ASCII_NO_DATA_SEPARATORS_NO_OUTSIDE_BORDER` | Column bars and a header rule |
| `NO_BORDERS` | Cell padding only |
| `FANCY_ASCII` | Unicode box drawing |
| `RE_STRUCTURED_TEXT` | `=` under the header |

### Remove the rules between data rows

`BASIC_ASCII_NO_DATA_SEPARATORS` keeps the outside border and the header rule. Data rows sit together.

```java
table.border(TablePrinter.BASIC_ASCII_NO_DATA_SEPARATORS);
System.out.println(table);
```

```
+-------+------+
| Name  | Mass |
+-------+------+
| Earth | 1.00 |
|  Mars | 0.11 |
+-------+------+
```

### Remove the outside border

`BASIC_ASCII_NO_OUTSIDE_BORDER` keeps the inner `|` bars and the `-+-` rules. Cell padding stays, so a row with no right border still ends with a space.

```java
table.border(TablePrinter.BASIC_ASCII_NO_OUTSIDE_BORDER);
System.out.println(table);
```

```
 Name  | Mass 
-------+------
 Earth | 1.00 
-------+------
  Mars | 0.11 
```

### Remove data separators and the outside border

```java
table.border(TablePrinter.BASIC_ASCII_NO_DATA_SEPARATORS_NO_OUTSIDE_BORDER);
System.out.println(table);
```

```
 Name  | Mass 
-------+------
 Earth | 1.00 
  Mars | 0.11 
```

### Remove every border

`NO_BORDERS` is 29 `null` slots. Columns stay aligned by padding.

```java
table.border(TablePrinter.NO_BORDERS);
System.out.println(table);
```

```
 Name   Mass 
 Earth  1.00 
  Mars  0.11 
```

### Fancy borders and reStructuredText

```java
table.border(TablePrinter.FANCY_ASCII);
```

```
╔═══════╤══════╗
║ Name  │ Mass ║
╠═══════╪══════╣
║ Earth │ 1.00 ║
╟───────┼──────╢
║  Mars │ 0.11 ║
╚═══════╧══════╝
```

```java
table.border(TablePrinter.RE_STRUCTURED_TEXT);
```

```
+-------+------+
| Name  | Mass |
+=======+======+
| Earth | 1.00 |
+-------+------+
|  Mars | 0.11 |
+-------+------+
```

The earlier classic planet table with `FANCY_ASCII` and a footer prints:

```
╔═══╤═════════╤══════════╤══════╤═════════════════════════════════╗
║   │ Name    │ Diameter │ Mass │ Atmosphere                      ║
╠═══╪═════════╪══════════╪══════╪═════════════════════════════════╣
║ 1 │ Mercury │    0.382 │ 0.06 │                         minimal ║
╟───┼─────────┼──────────┼──────┼─────────────────────────────────╢
║ 2 │   Venus │    0.949 │ 0.82 │        Carbon dioxide, Nitrogen ║
╟───┼─────────┼──────────┼──────┼─────────────────────────────────╢
║ 3 │   Earth │    1.000 │ 1.00 │         Nitrogen, Oxygen, Argon ║
╟───┼─────────┼──────────┼──────┼─────────────────────────────────╢
║ 4 │    Mars │    0.532 │ 0.11 │ Carbon dioxide, Nitrogen, Argon ║
╠═══╪═════════╪══════════╪══════╪═════════════════════════════════╣
║   │ Average │ 0.716    │ 0.50 │                                 ║
╚═══╧═════════╧══════════╧══════╧═════════════════════════════════╝
```

### Add or remove one piece

Clone a built-in style before editing it. The constants are live arrays.

A `null` slot omits that character. A rule is skipped entirely when its repeating middle character is `null`. A space keeps the slot occupied.

Data separators are slots 14–17 (`O`–`R`): left, horizontal, join, right. Set those four to `null` to drop the rules between data rows:

```java
Character[] border = TablePrinter.BASIC_ASCII.clone();
border[14] = null; // data-rule left
border[15] = null; // data-rule horizontal
border[16] = null; // data-rule join
border[17] = null; // data-rule right
table.border(border);
```

That prints the same table as `BASIC_ASCII_NO_DATA_SEPARATORS`. Put the characters back to restore the rules:

```java
border[14] = '+';
border[15] = '-';
border[16] = '+';
border[17] = '+';
table.border(border);
```

Column separators are the vertical bars: slot 5 on the header, slot 12 on data rows, slot 23 on the footer. The `+` joins on the rules are separate slots: 2, 9, 16, and 27. Null the bars and the joins to keep a plain outside box:

```java
Character[] border = TablePrinter.BASIC_ASCII.clone();
border[2] = null;  // top join
border[5] = null;  // header separator
border[9] = null;  // header-rule join
border[12] = null; // data separator
border[16] = null; // data-rule join
border[23] = null; // footer separator
border[27] = null; // bottom join
table.border(border);
```

```
+-------------+
| Name   Mass |
+-------------+
| Earth  1.00 |
+-------------+
|  Mars  0.11 |
+-------------+
```

Leave the join slots set and the rules still print `+` at each former column boundary.

To see which index draws which piece, print a table whose border is the alphabet:

```java
Character[] borderStyles = "ABCDEFGHIJKLMNOPQRSTUVWXYZ123".chars()
        .mapToObj(c -> (char) c)
        .toArray(Character[]::new);
```

The 29 slots, in order:

```java
public static final Character[] CUSTOM = {
        null, // A  top-left
        null, // B  top horizontal
        null, // C  top join
        null, // D  top-right
        null, // E  header left
        null, // F  header separator
        null, // G  header right
        null, // H  header-rule left
        null, // I  header-rule horizontal
        null, // J  header-rule join
        null, // K  header-rule right
        null, // L  data left
        null, // M  data separator
        null, // N  data right
        null, // O  data-rule left
        null, // P  data-rule horizontal
        null, // Q  data-rule join
        null, // R  data-rule right
        null, // S  footer-rule left
        null, // T  footer-rule horizontal
        null, // U  footer-rule join
        null, // V  footer-rule right
        null, // W  footer left
        null, // X  footer separator
        null, // Y  footer right
        null, // Z  bottom-left
        null, // 1  bottom horizontal
        null, // 2  bottom join
        null  // 3  bottom-right
};
```

A border array whose length is not 29 throws `IllegalArgumentException`. `border(null)` throws `NullPointerException`.

### Line separator

`lineSeparator(String)` sets the string between printed rows. Default is `System.lineSeparator()`. Use `"\r\n"` when the table is written for a system that expects CRLF:

```java
table.lineSeparator("\r\n");
```

The builder takes the same setting: `TablePrinter.builder().lineSeparator("\r\n")`.

## Unicode, ANSI, and display width

`DisplayWidth` is what the renderer uses for column width and justification.

- ANSI escape sequences contribute 0 columns.
- Combining marks and variation selectors contribute 0.
- East Asian Wide characters, including `Unicode.MHZ`, count as 2.
- House icons such as `Unicode.CHECK`, `Unicode.WARNING`, and `Unicode.DIAMOND_BLACK` count as 1 by default.
- `Table.ambiguousWide(true)` counts East Asian Ambiguous characters as 2.

Put icons and color in the cell text:

```java
table.addRow(String.valueOf(Unicode.CHECK), "Earth", Ansi.format("OK", Ansi.GREEN));
table.addRow(String.valueOf(Unicode.WARNING), "Mars", Ansi.format("HOLD", Ansi.YELLOW));
```

`Ansi.format(text, Ansi.GREEN)` wraps the text and resets at each CR, LF, or CRLF line break so color does not bleed. `Ansi` and `Unicode` are local copies in this package; the library does not depend on another module for them.

`DisplayWidth.width(text)` and `DisplayWidth.maxLineWidth(text)` are public if a caller needs the same measurement.

## Styler

`Styler` runs after wrapping and justification. Use it to add zero-width characters such as ANSI codes. Adding or removing visible characters misaligns the table.

```java
TablePrinter.builder()
        .data(data)
        .styler(new Styler() {
            @Override
            public java.util.List<String> styleCell(Column column, int row, int col,
                    java.util.List<String> data) {
                if (col == 2) {
                    java.util.List<String> styled = new java.util.ArrayList<>();
                    for (String line : data) {
                        styled.add(Ansi.format(line, Ansi.CYAN));
                    }
                    return styled;
                }
                return data;
            }
        })
        .asString();
```

`styleHeader` and `styleFooter` work the same way. Default methods return the input unchanged.

ANSI already present in the cell text is measured correctly without a `Styler`. Prefer putting `Ansi.format(...)` in the cell when the color belongs to the value.

## Footer

A footer is a special last row: repeated headers on a long table, or a total.

```java
System.out.println(TablePrinter.getTable(planets, Arrays.asList(
        new Column().with(planet -> Integer.toString(planet.num)),
        new Column().header("Name").footer("Average").with(planet -> planet.name),
        new Column().header("Diameter")
                .footer(String.format("%.03f",
                        planets.stream().mapToDouble(planet -> planet.diameter).average().orElse(0)))
                .with(planet -> String.format("%.03f", planet.diameter)),
        new Column().header("Mass")
                .footer(String.format("%.02f",
                        planets.stream().mapToDouble(planet -> planet.mass).average().orElse(0)))
                .with(planet -> String.format("%.02f", planet.mass)),
        new Column().header("Atmosphere").with(planet -> planet.atmosphere))));
```

The mutable `Table` API prints columns and data rows. Use the classic builder when you need a footer.

## Tests and demo

JUnit 4 tests live under `src/test/java/net/enjun/ewer/lib/asciitable/`: `TablePrinterTest`, `TableBuilderTest`, `TableCollectorTest`, `LineUtilsTest`, `TableTest`, and `DisplayWidthTest`.

`TableDemo` in that same test tree prints a console gallery: classic arrays, mutable tables, forgiving rows, map rows, format fallback, Unicode and ANSI, `maxWidth` with `noTruncate()`, `fixedWidth`, edits, and a fancy border.

## License

MIT. See [`LICENSE`](../LICENSE). The upstream copyright notice is retained.
