# lib-ascii-table

How to **use** this library. Path: `~/Workspace/lib/oss/lib-ascii-table`. Public types: `net.enjun.ewer.lib.asciitable`.

Maven: `enjun.ewer.lib:ascii-table:2.0.0`. JDK 21. Parent: `enjun.pom:enjun-lib:1.0.0`. No runtime dependencies. JUnit 4 via the parent. No `record`.

Docs: [README.md](README.md), [developer guide](docs/developer-guide.md).

```text
Table.create() / AsciiTable.table()     mutable: add columns and rows, then print
AsciiTable.getTable(...) / builder()    one-shot print of arrays or collections
AsciiTableCollector.toAsciiTable(...)   stream → table string
```

## Task → call

| Task | Call |
|---|---|
| Mutable table | `Table.create()` then `addColumn` / `addRow` / `System.out.println(table)` |
| Array table | `AsciiTable.getTable(headers, data)` |
| Collection table | `AsciiTable.getTable(list, columns)` with `new Column().header(...).with(...)` |
| Stream table | `stream.collect(AsciiTableCollector.toAsciiTable(columns))` |
| Numeric cells | `column.format("%.2f")` — failed format prints the raw value |
| Key column that must stay intact | `column.noTruncate()` |
| Fit a terminal | `table.maxWidth(n)` or `table.fixedWidth(n)` (borders included) |
| Icon or color in a cell | `Unicode.CHECK` and `Ansi.format(text, Ansi.GREEN)` |
| Fancy borders | `table.border(AsciiTable.FANCY_ASCII)` |
| Footer row | classic `Column.footer(...)` or `AsciiTable.builder().footer(...)` |

## Do

- Import from `net.enjun.ewer.lib.asciitable`.
- Treat column headers as map keys for `addRow(Map)` and `setCell(row, name, value)`.
- Let `DisplayWidth` measure cells. Do not pad with `String.length()`.
- Keep a squeezed key column with `noTruncate()`. Flexible columns absorb the budget.
- Use `"%.2f"` (or a pattern with an explicit width). `"%0.2f"` is invalid Java and falls back to the raw value.

## Do not

- Do not import `ch.keybridge.asciitable` or `com.github.freva.asciitable`.
- Do not add a runtime dependency. This jar is JDK-only.
- Do not combine builder `header`/`footer` with `Column[]` data.
- Do not put visible characters in a `Styler`. It may add only zero-width codes such as ANSI.
- Do not add JUnit 5.

## Packages (do not search the tree for these)

| Path | Open for |
|---|---|
| `src/main/java/net/enjun/ewer/lib/asciitable/` | `Table`, `AsciiTable`, `Column`, `DisplayWidth`, `Ansi`, `Unicode` |
| `src/test/java/net/enjun/ewer/lib/asciitable/` | JUnit 4 tests and `TableDemo` |

## Off the rails

| Problem | Then |
|---|---|
| Human-oriented how | [docs/developer-guide.md](docs/developer-guide.md) |
| First print and coordinates | [README.md](README.md) |
| Printed gallery | run `TableDemo` |
