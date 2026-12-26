package net.enjun.ewer.lib.asciitable;

import java.util.function.Function;

public class Column {
    private String header;
    private String footer;
    private HorizontalAlign headerAlign;
    private HorizontalAlign dataAlign;
    private HorizontalAlign footerAlign;
    private int minWidth;
    private int maxWidth;
    private OverflowBehaviour overflowBehaviour;
    private boolean visible;
    private boolean noTruncate;
    private String format;

    public Column() {
        this(null, null, HorizontalAlign.LEFT, HorizontalAlign.RIGHT, HorizontalAlign.LEFT, 0, 80, OverflowBehaviour.NEWLINE, true);
    }

    @Deprecated
    public Column(String header, String footer, HorizontalAlign headerAlign, HorizontalAlign dataAlign,
                  HorizontalAlign footerAlign, int maxWidth) {
        this(header, footer, headerAlign, dataAlign, footerAlign, 0, maxWidth, OverflowBehaviour.NEWLINE, true);
    }

    Column(String header, String footer, HorizontalAlign headerAlign, HorizontalAlign dataAlign,
           HorizontalAlign footerAlign, int minWidth, int maxWidth, OverflowBehaviour overflowBehaviour, boolean visible) {
        this.header = header;
        this.footer = footer;
        this.headerAlign = headerAlign;
        this.dataAlign = dataAlign;
        this.footerAlign = footerAlign;
        this.minWidth = minWidth;
        this.maxWidth = maxWidth;
        this.overflowBehaviour = overflowBehaviour;
        this.visible = visible;
    }

    public String getHeader() {
        return header;
    }

    public String getFooter() {
        return footer;
    }

    public HorizontalAlign getHeaderAlign() {
        return headerAlign;
    }

    public HorizontalAlign getDataAlign() {
        return dataAlign;
    }

    public HorizontalAlign getFooterAlign() {
        return footerAlign;
    }

    public int getMinWidth() {
        return minWidth;
    }

    public int getMaxWidth() {
        return maxWidth;
    }

    /** Use {@link Column#getMaxWidth()} instead */
    @Deprecated
    public int getMaxColumnWidth() {
        return maxWidth;
    }

    public OverflowBehaviour getOverflowBehaviour() {
        return overflowBehaviour;
    }

    public boolean isVisible() {
        return visible;
    }

    public boolean isNoTruncate() {
        return noTruncate;
    }

    public String getFormat() {
        return format;
    }


    public Column header(String header) {
        this.header = header;
        return this;
    }

    public Column footer(String footer) {
        this.footer = footer;
        return this;
    }

    /** Sets horizontal alignment of the header cell for this column */
    public Column headerAlign(HorizontalAlign headerAlign) {
        this.headerAlign = headerAlign;
        return this;
    }

    /** Sets horizontal alignment of all the data cells for this column */
    public Column dataAlign(HorizontalAlign dataAlign) {
        this.dataAlign = dataAlign;
        return this;
    }

    /** Sets horizontal alignment of the footer cells for this column */
    public Column footerAlign(HorizontalAlign footerAlign) {
        this.footerAlign = footerAlign;
        return this;
    }

    /** Min width of this column */
    public Column minWidth(int minWidth) {
        this.minWidth = minWidth;
        return this;
    }

    /** Max width of this column, if data exceeds this length, it will be broken into multiple lines */
    public Column maxWidth(int maxWidth) {
        return maxWidth(maxWidth, OverflowBehaviour.NEWLINE);
    }

    /** Max width of this column, if data exceeds this length, it will be broken into multiple lines */
    public Column maxWidth(int maxWidth, OverflowBehaviour overflowBehaviour) {
        this.maxWidth = maxWidth;
        this.overflowBehaviour = overflowBehaviour;
        return this;
    }

    /**
     * Lock this column at {@code width}, including cell padding.
     * Sets min and max to the same value. Overflow is left unchanged.
     */
    public Column fixedWidth(int width) {
        this.minWidth = width;
        this.maxWidth = width;
        return this;
    }

    /** Use {@link Column#maxWidth(int)} instead */
    @Deprecated
    public Column maxColumnWidth(int maxWidth) { return maxWidth(maxWidth); }

    /** Sets whether this column should be rendered. Default is true */
    public Column visible(boolean visible) {
        this.visible = visible;
        return this;
    }

    /**
     * Keep this column at its content width when the table is squeezed.
     * Does not block growth when the table is stretched.
     * Other columns absorb the horizontal budget. Useful for index and key columns.
     */
    public Column noTruncate() {
        return noTruncate(true);
    }

    /** @param noTruncate {@code true} to keep this column at content width */
    public Column noTruncate(boolean noTruncate) {
        this.noTruncate = noTruncate;
        return this;
    }

    /** Overflow strategy when this column is wider than its allotted width. */
    public Column overflow(OverflowBehaviour overflowBehaviour) {
        this.overflowBehaviour = overflowBehaviour;
        return this;
    }

    /**
     * {@link String#format} pattern applied to cell values, for example {@code "%.2f"}.
     * A {@code null} or empty pattern leaves the raw value unchanged.
     *
     * @param format format pattern, or {@code null} to clear
     * @return this column
     */
    public Column format(String format) {
        this.format = format;
        return this;
    }

    /**
     * Render {@code value} with this column's format pattern.
     * {@code null} becomes empty. If formatting fails, the raw {@code toString()} is returned.
     *
     * @param value cell value
     * @return printable cell text
     */
    public String formatValue(Object value) {
        if (value == null) {
            return "";
        }
        if (format == null || format.isEmpty()) {
            return value.toString();
        }
        try {
            return String.format(format, value);
        } catch (Exception e) {
            // bad pattern or type mismatch: keep the raw value
            return value.toString();
        }
    }

    public <T> ColumnData<T> with(Function<T, String> getter) {
        return new ColumnData<>(this, getter);
    }
}