# lib-ascii-table

Print simple ASCII tables in Java. Dependency-free fork of [freva/ascii-table](https://github.com/freva/ascii-table). Public types live in `net.enjun.ewer.lib.asciitable`.

How to build, format, and print: **[Developer guide](docs/developer-guide.md)**.  
Agents: start at **[AGENTS.md](AGENTS.md)**.

## Get it

Maven:

```xml
<dependency>
  <groupId>enjun.ewer.lib</groupId>
  <artifactId>ascii-table</artifactId>
  <version>1.0.0</version>
</dependency>
```

Gradle: `compile 'enjun.ewer.lib:ascii-table:1.0.0'`

JDK 21. No runtime dependencies.

## How to

One-shot print from arrays:

```java
import net.enjun.ewer.lib.asciitable.TablePrinter;

String[] headers = {"Name", "Mass"};
String[][] data = {
        {"Earth", "1.00"},
        {"Mars", "0.11"}};
System.out.println(TablePrinter.getTable(headers, data));
```

```
+-------+------+
| Name  | Mass |
+-------+------+
| Earth | 1.00 |
+-------+------+
|  Mars | 0.11 |
+-------+------+
```

Build a table, then print. Column names are also keys. A `String.format` pattern such as `"%.2f"` is applied at print time; a value the pattern cannot format is printed raw.

```java
import net.enjun.ewer.lib.asciitable.Table;

Table table = Table.create();
table.addColumn("Name");
table.addColumn("Mass").format("%.2f");
table.addRow("Earth", 1.0);
table.addRow("Mars", 0.107);
System.out.println(table);
```

`maxWidth` and `fixedWidth` include borders. Icons and ANSI color stay aligned because width is measured in display columns.

## Unicode and ANSI

Put `Unicode` icons and `Ansi.format(...)` text in the cells. ANSI sequences have zero display width. House icons such as `Unicode.CHECK` count as one column.

```java
import net.enjun.ewer.lib.asciitable.Ansi;
import net.enjun.ewer.lib.asciitable.Table;
import net.enjun.ewer.lib.asciitable.Unicode;

Table table = Table.create();
table.addColumn("Flag");
table.addColumn("Name");
table.addColumn("Status");
table.addRow(String.valueOf(Unicode.CHECK), "Earth", Ansi.format("OK", Ansi.GREEN));
table.addRow(String.valueOf(Unicode.WARNING), "Mars", Ansi.format("HOLD", Ansi.YELLOW));
table.addRow(String.valueOf(Unicode.STOP), "Venus", Ansi.format("DOWN", Ansi.RED));
System.out.println(table);
```

The console prints the aligned ASCII table with ANSI color. This page shows the same layout with HTML color:

<table>
  <thead>
    <tr><th>Flag</th><th>Name</th><th>Status</th></tr>
  </thead>
  <tbody>
    <tr><td>✓</td><td>Earth</td><td><span style="color:#22863a">OK</span></td></tr>
    <tr><td>⚠</td><td>Mars</td><td><span style="color:#b08800">HOLD</span></td></tr>
    <tr><td>■</td><td>Venus</td><td><span style="color:#cb2431">DOWN</span></td></tr>
  </tbody>
</table>

Collections, streams, alignments, overflow, footers, and border styles are in the [developer guide](docs/developer-guide.md).

## License

MIT. See [`LICENSE`](LICENSE).
