package net.enjun.ewer.lib.asciitable;

import java.util.function.Function;

public class ColumnData<T> extends Column {
    private final Function<T, String> getter;

    ColumnData(Column column, Function<T, String> getter) {
        super(column.getHeader(), column.getFooter(), column.getHeaderAlign(), column.getDataAlign(), column.getFooterAlign(),
                column.getMinWidth(), column.getMaxWidth(), column.getOverflowBehaviour(), column.isVisible());
        noTruncate(column.isNoTruncate());
        format(column.getFormat());
        this.getter = getter;
    }

    public String getCellValue(T object) {
        String raw = getter.apply(object);
        if (getFormat() == null || getFormat().isEmpty()) {
            return raw;
        }
        return formatValue(raw);
    }
}
