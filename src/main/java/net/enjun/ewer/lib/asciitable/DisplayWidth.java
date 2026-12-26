package net.enjun.ewer.lib.asciitable;

import java.util.ArrayList;
import java.util.List;

/**
 * Display-column measurement for table cells.
 * <p>
 * Width ignores ANSI escape sequences, counts Unicode code points rather than
 * UTF-16 units, treats combining marks as zero columns, and treats East Asian
 * Wide characters as two columns. Ambiguous-width characters such as
 * {@link Unicode#WARNING} default to one column.
 *
 * @author Key Bridge
 * @since v2.0.0 created 2026-12-25
 */
public class DisplayWidth {

  static final char ELLIPSIS = '…';

  private DisplayWidth() {
  }

  /**
   * Visible column count of {@code text}. ANSI sequences contribute 0.
   *
   * @param text cell text, may be {@code null}
   * @return display columns
   */
  public static int width(String text) {
    return width(text, false);
  }

  /**
   * Visible column count of {@code text}.
   *
   * @param text          cell text, may be {@code null}
   * @param ambiguousWide {@code true} to count East Asian Ambiguous characters as two columns
   * @return display columns
   */
  public static int width(String text, boolean ambiguousWide) {
    if (text == null || text.isEmpty()) {
      return 0;
    }
    int width = 0;
    int i = 0;
    while (i < text.length()) {
      int escaped = skipEscape(text, i);
      if (escaped != i) {
        i = escaped;
        continue;
      }
      int cp = text.codePointAt(i);
      width += codePointWidth(cp, ambiguousWide);
      i += Character.charCount(cp);
    }
    return width;
  }

  /**
   * Longest display line in {@code text}, splitting on CR/LF like {@link LineUtils}.
   *
   * @param text cell text, may be {@code null}
   * @return display columns of the widest line
   */
  public static int maxLineWidth(String text) {
    return maxLineWidth(text, false);
  }

  /**
   * Longest display line in {@code text}.
   *
   * @param text          cell text, may be {@code null}
   * @param ambiguousWide {@code true} to count East Asian Ambiguous characters as two columns
   * @return display columns of the widest line
   */
  public static int maxLineWidth(String text, boolean ambiguousWide) {
    if (text == null || text.isEmpty()) {
      return 0;
    }
    int max = 0;
    int start = 0;
    for (int i = 0; i < text.length(); i++) {
      char ch = text.charAt(i);
      if (ch == '\n' || ch == '\r') {
        max = Math.max(max, width(text.substring(start, i), ambiguousWide));
        if (ch == '\r' && i + 1 < text.length() && text.charAt(i + 1) == '\n') {
          i++;
        }
        start = i + 1;
      }
    }
    return Math.max(max, width(text.substring(start), ambiguousWide));
  }

  /**
   * Remove ANSI escape sequences, leaving visible text.
   *
   * @param text source, may be {@code null}
   * @return visible text, never {@code null}
   */
  public static String stripAnsi(String text) {
    if (text == null || text.isEmpty()) {
      return "";
    }
    StringBuilder sb = new StringBuilder(text.length());
    int i = 0;
    while (i < text.length()) {
      int escaped = skipEscape(text, i);
      if (escaped != i) {
        i = escaped;
        continue;
      }
      int cp = text.codePointAt(i);
      sb.appendCodePoint(cp);
      i += Character.charCount(cp);
    }
    return sb.toString();
  }

  /**
   * Fit {@code text} into {@code limit} display columns using {@code overflow}.
   *
   * @param text          source line
   * @param limit         display columns available for content
   * @param overflow      overflow strategy
   * @param ambiguousWide East Asian Ambiguous width flag
   * @return one or more lines that each fit {@code limit}
   */
  public static List<String> fit(String text, int limit, OverflowBehaviour overflow, boolean ambiguousWide) {
    List<String> lines = new ArrayList<>();
    if (text == null) {
      text = "";
    }
    if (limit <= 0) {
      lines.add("");
      return lines;
    }
    if (width(text, ambiguousWide) <= limit) {
      lines.add(text);
      return lines;
    }
    OverflowBehaviour mode = overflow == null ? OverflowBehaviour.ELLIPSIS_RIGHT : overflow;
    switch (mode) {
      case CLIP_LEFT:
        lines.add(takeSuffix(text, limit, ambiguousWide));
        break;
      case CLIP:
      case CLIP_RIGHT:
        lines.add(takePrefix(text, limit, ambiguousWide));
        break;
      case ELLIPSIS_LEFT:
        lines.add(ellipsisLeft(text, limit, ambiguousWide));
        break;
      case ELLIPSIS_CENTER:
        lines.add(ellipsisCenter(text, limit, ambiguousWide));
        break;
      case NEWLINE:
        lines.addAll(splitToWidth(text, limit, ambiguousWide));
        break;
      case ELLIPSIS:
      case ELLIPSIS_RIGHT:
      default:
        lines.add(ellipsisRight(text, limit, ambiguousWide));
        break;
    }
    return lines;
  }

  /**
   * Wrap {@code text} onto lines of at most {@code limit} display columns.
   * Prefers breaking at spaces, matching {@link LineUtils#splitTextIntoLinesOfMaxLength}.
   *
   * @param text          source line
   * @param limit         display columns per line
   * @param ambiguousWide East Asian Ambiguous width flag
   * @return wrapped lines
   */
  public static List<String> splitToWidth(String text, int limit, boolean ambiguousWide) {
    List<String> lines = new ArrayList<>();
    if (text == null) {
      text = "";
    }
    if (limit <= 0) {
      lines.add("");
      return lines;
    }
    if (isPlainAscii(text)) {
      // keep the historical ASCII wrap, including space handling
      return LineUtils.splitTextIntoLinesOfMaxLength(text, limit);
    }
    List<Glyph> glyphs = glyphs(text, ambiguousWide);
    int offset = 0;
    while (offset < glyphs.size()) {
      int remaining = displayWidth(glyphs, offset, glyphs.size());
      if (remaining <= limit) {
        lines.add(join(glyphs, offset, glyphs.size(), false));
        break;
      }
      int fitEnd = endFitting(glyphs, offset, limit);
      int spaceAt = lastSpace(glyphs, offset, fitEnd);
      int cut;
      if (spaceAt > offset) {
        cut = spaceAt;
        lines.add(join(glyphs, offset, cut, false));
        offset = cut + 1; // drop the space we split on
      } else {
        cut = Math.max(fitEnd, offset + 1);
        lines.add(join(glyphs, offset, cut, false));
        offset = cut;
      }
    }
    if (lines.isEmpty()) {
      lines.add("");
    }
    return lines;
  }

  static int codePointWidth(int cp, boolean ambiguousWide) {
    if (cp == 0) {
      return 0;
    }
    if (cp < 32 || (cp >= 0x7F && cp < 0xA0)) {
      return 0;
    }
    int type = Character.getType(cp);
    if (type == Character.NON_SPACING_MARK
            || type == Character.ENCLOSING_MARK
            || type == Character.COMBINING_SPACING_MARK
            || type == Character.FORMAT) {
      return 0;
    }
    if (isWide(cp)) {
      return 2;
    }
    if (ambiguousWide && isAmbiguous(cp)) {
      return 2;
    }
    return 1;
  }

  static int skipEscape(String text, int i) {
    if (i >= text.length() || text.charAt(i) != '\u001B') {
      return i;
    }
    if (i + 1 >= text.length()) {
      return i + 1;
    }
    char next = text.charAt(i + 1);
    if (next == '[') {
      int j = i + 2;
      while (j < text.length()) {
        char c = text.charAt(j++);
        if (c >= 0x40 && c <= 0x7E) {
          break;
        }
      }
      return j;
    }
    if (next == ']') {
      int j = i + 2;
      while (j < text.length()) {
        char c = text.charAt(j);
        if (c == '\u0007') {
          return j + 1;
        }
        if (c == '\u001B' && j + 1 < text.length() && text.charAt(j + 1) == '\\') {
          return j + 2;
        }
        j++;
      }
      return j;
    }
    return i + 2;
  }

  private static String ellipsisRight(String text, int limit, boolean ambiguousWide) {
    if (limit <= 1) {
      return closeAnsi(text, String.valueOf(ELLIPSIS));
    }
    return closeAnsi(text, takePrefix(text, limit - 1, ambiguousWide) + ELLIPSIS);
  }

  private static String ellipsisLeft(String text, int limit, boolean ambiguousWide) {
    if (limit <= 1) {
      return closeAnsi(text, String.valueOf(ELLIPSIS));
    }
    return closeAnsi(text, ELLIPSIS + takeSuffix(text, limit - 1, ambiguousWide));
  }

  private static String ellipsisCenter(String text, int limit, boolean ambiguousWide) {
    if (limit <= 1) {
      return closeAnsi(text, String.valueOf(ELLIPSIS));
    }
    int prefixLen = (limit - 1) / 2;
    int suffixLen = limit - 1 - prefixLen;
    return closeAnsi(text, takePrefix(text, prefixLen, ambiguousWide)
            + ELLIPSIS
            + takeSuffix(text, suffixLen, ambiguousWide));
  }

  private static String takePrefix(String text, int limit, boolean ambiguousWide) {
    List<Glyph> glyphs = glyphs(text, ambiguousWide);
    int end = endFitting(glyphs, 0, limit);
    return closeAnsi(text, join(glyphs, 0, end, false));
  }

  private static String takeSuffix(String text, int limit, boolean ambiguousWide) {
    List<Glyph> glyphs = glyphs(text, ambiguousWide);
    int width = 0;
    int start = glyphs.size();
    while (start > 0) {
      int next = width + glyphs.get(start - 1).width;
      if (next > limit) {
        break;
      }
      width = next;
      start--;
    }
    return closeAnsi(text, join(glyphs, start, glyphs.size(), true));
  }

  private static String closeAnsi(String original, String clipped) {
    if (original != null && original.indexOf('\u001B') >= 0 && !clipped.endsWith(Ansi.RESET)) {
      return clipped + Ansi.RESET;
    }
    return clipped;
  }

  private static List<Glyph> glyphs(String text, boolean ambiguousWide) {
    List<Glyph> glyphs = new ArrayList<>();
    StringBuilder pendingAnsi = new StringBuilder();
    int i = 0;
    while (i < text.length()) {
      int escaped = skipEscape(text, i);
      if (escaped != i) {
        pendingAnsi.append(text, i, escaped);
        i = escaped;
        continue;
      }
      int cp = text.codePointAt(i);
      int chars = Character.charCount(cp);
      String raw = pendingAnsi.toString() + text.substring(i, i + chars);
      pendingAnsi.setLength(0);
      glyphs.add(new Glyph(raw, codePointWidth(cp, ambiguousWide), cp == ' '));
      i += chars;
    }
    if (pendingAnsi.length() > 0) {
      // trailing ANSI still belongs on the last glyph, or as a zero-width tail
      if (glyphs.isEmpty()) {
        glyphs.add(new Glyph(pendingAnsi.toString(), 0, false));
      } else {
        Glyph last = glyphs.get(glyphs.size() - 1);
        glyphs.set(glyphs.size() - 1, new Glyph(last.raw + pendingAnsi, last.width, last.space));
      }
    }
    return glyphs;
  }

  private static int displayWidth(List<Glyph> glyphs, int from, int to) {
    int width = 0;
    for (int i = from; i < to; i++) {
      width += glyphs.get(i).width;
    }
    return width;
  }

  private static int endFitting(List<Glyph> glyphs, int from, int limit) {
    int width = 0;
    int i = from;
    while (i < glyphs.size()) {
      int next = width + glyphs.get(i).width;
      if (next > limit) {
        break;
      }
      width = next;
      i++;
    }
    return i;
  }

  private static int lastSpace(List<Glyph> glyphs, int from, int to) {
    for (int i = to - 1; i >= from; i--) {
      if (glyphs.get(i).space) {
        return i;
      }
    }
    return -1;
  }

  private static String join(List<Glyph> glyphs, int from, int to, boolean keepLeadingAnsi) {
    StringBuilder sb = new StringBuilder();
    for (int i = from; i < to; i++) {
      sb.append(glyphs.get(i).raw);
    }
    return sb.toString();
  }

  private static boolean isWide(int cp) {
    return in(cp, 0x1100, 0x115F)
            || in(cp, 0x231A, 0x231B)
            || in(cp, 0x2329, 0x232A)
            || in(cp, 0x23E9, 0x23EC)
            || cp == 0x23F0 || cp == 0x23F3
            || in(cp, 0x25FD, 0x25FE)
            || in(cp, 0x2614, 0x2615)
            || in(cp, 0x2648, 0x2653)
            || cp == 0x267F || cp == 0x2693 || cp == 0x26A1
            || in(cp, 0x26AA, 0x26AB)
            || in(cp, 0x26BD, 0x26BE)
            || in(cp, 0x26C4, 0x26C5)
            || cp == 0x26CE || cp == 0x26D4 || cp == 0x26EA
            || in(cp, 0x26F2, 0x26F3)
            || cp == 0x26F5 || cp == 0x26FA || cp == 0x26FD
            || cp == 0x2705
            || in(cp, 0x270A, 0x270B)
            || cp == 0x2728 || cp == 0x274C || cp == 0x274E
            || in(cp, 0x2753, 0x2755)
            || cp == 0x2757
            || in(cp, 0x2795, 0x2797)
            || cp == 0x27B0 || cp == 0x27BF
            || in(cp, 0x2B1B, 0x2B1C)
            || cp == 0x2B50 || cp == 0x2B55
            || in(cp, 0x2E80, 0x2E99)
            || in(cp, 0x2E9B, 0x2EF3)
            || in(cp, 0x2F00, 0x2FD5)
            || in(cp, 0x2FF0, 0x2FFB)
            || in(cp, 0x3000, 0x303E)
            || in(cp, 0x3041, 0x3096)
            || in(cp, 0x3099, 0x30FF)
            || in(cp, 0x3105, 0x312F)
            || in(cp, 0x3131, 0x318E)
            || in(cp, 0x3190, 0x31E3)
            || in(cp, 0x31F0, 0x321E)
            || in(cp, 0x3220, 0x3247)
            || in(cp, 0x3250, 0x4DBF)
            || in(cp, 0x4E00, 0xA48C)
            || in(cp, 0xA490, 0xA4C6)
            || in(cp, 0xA960, 0xA97C)
            || in(cp, 0xAC00, 0xD7A3)
            || in(cp, 0xF900, 0xFAFF)
            || in(cp, 0xFE10, 0xFE19)
            || in(cp, 0xFE30, 0xFE52)
            || in(cp, 0xFE54, 0xFE66)
            || in(cp, 0xFE68, 0xFE6B)
            || in(cp, 0xFF01, 0xFF60)
            || in(cp, 0xFFE0, 0xFFE6)
            || cp == 0x1F004 || cp == 0x1F0CF || cp == 0x1F18E
            || in(cp, 0x1F191, 0x1F19A)
            || in(cp, 0x1F200, 0x1F202)
            || in(cp, 0x1F210, 0x1F23B)
            || in(cp, 0x1F240, 0x1F248)
            || in(cp, 0x1F250, 0x1F251)
            || in(cp, 0x1F300, 0x1F64F)
            || in(cp, 0x1F680, 0x1F6FF)
            || in(cp, 0x1F900, 0x1F9FF)
            || in(cp, 0x1FA70, 0x1FAFF)
            || in(cp, 0x20000, 0x3FFFD);
  }

  private static boolean isAmbiguous(int cp) {
    // House icons such as WARNING, CHECK, and geometric shapes are Ambiguous.
    return in(cp, 0x00A1, 0x00A1)
            || cp == 0x00A4 || cp == 0x00A7 || cp == 0x00A8 || cp == 0x00AA
            || in(cp, 0x00AD, 0x00AE)
            || cp == 0x00B0 || cp == 0x00B1 || in(cp, 0x00B2, 0x00B3)
            || cp == 0x00B4 || in(cp, 0x00B6, 0x00B7) || cp == 0x00B8 || cp == 0x00B9
            || cp == 0x00BA || in(cp, 0x00BC, 0x00BE) || cp == 0x00BF
            || cp == 0x00D7 || cp == 0x00F7
            || in(cp, 0x2010, 0x2010) || in(cp, 0x2013, 0x2016)
            || in(cp, 0x2018, 0x2019) || in(cp, 0x201C, 0x201D)
            || in(cp, 0x2020, 0x2022) || in(cp, 0x2024, 0x2027)
            || cp == 0x2030 || in(cp, 0x2032, 0x2033) || cp == 0x2035 || cp == 0x203B
            || cp == 0x203E
            || in(cp, 0x2074, 0x2074) || cp == 0x207F
            || in(cp, 0x2081, 0x2084)
            || in(cp, 0x2103, 0x2103) || cp == 0x2105 || cp == 0x2109 || cp == 0x2113
            || cp == 0x2116
            || in(cp, 0x2121, 0x2122) || cp == 0x2126 || cp == 0x212B
            || in(cp, 0x2153, 0x2154) || in(cp, 0x215B, 0x215E)
            || in(cp, 0x2160, 0x216B) || in(cp, 0x2170, 0x2179)
            || in(cp, 0x2189, 0x2189)
            || in(cp, 0x2190, 0x2199)
            || in(cp, 0x21B8, 0x21B9) || cp == 0x21D2 || cp == 0x21D4 || cp == 0x21E7
            || cp == 0x2200 || in(cp, 0x2202, 0x2203) || in(cp, 0x2207, 0x2208)
            || cp == 0x220B || cp == 0x220F || cp == 0x2211 || cp == 0x2215
            || cp == 0x221A || in(cp, 0x221D, 0x2220) || cp == 0x2223 || cp == 0x2225
            || in(cp, 0x2227, 0x222C) || cp == 0x222E
            || in(cp, 0x2234, 0x2237) || in(cp, 0x223C, 0x223D) || cp == 0x2248
            || cp == 0x224C || cp == 0x2252
            || in(cp, 0x2260, 0x2261) || in(cp, 0x2264, 0x2267)
            || in(cp, 0x226A, 0x226B) || in(cp, 0x226E, 0x226F)
            || in(cp, 0x2282, 0x2283) || in(cp, 0x2286, 0x2287) || cp == 0x2295
            || cp == 0x2299 || cp == 0x22A5 || cp == 0x22BF
            || cp == 0x2312
            || in(cp, 0x2460, 0x24E9) || in(cp, 0x24EB, 0x254B)
            || in(cp, 0x2550, 0x2573) || in(cp, 0x2580, 0x258F)
            || in(cp, 0x2592, 0x2595)
            || in(cp, 0x25A0, 0x25A1) || in(cp, 0x25A3, 0x25A9)
            || in(cp, 0x25B2, 0x25B3) || in(cp, 0x25B6, 0x25B7)
            || in(cp, 0x25BC, 0x25BD) || in(cp, 0x25C0, 0x25C1)
            || in(cp, 0x25C6, 0x25C8) || cp == 0x25CB
            || in(cp, 0x25CE, 0x25D1)
            || in(cp, 0x25E2, 0x25E5) || cp == 0x25EF
            || in(cp, 0x2605, 0x2606) || cp == 0x2609 || in(cp, 0x260E, 0x260F)
            || in(cp, 0x261C, 0x261F) || cp == 0x262F || in(cp, 0x2640, 0x2642)
            || in(cp, 0x2660, 0x2661) || in(cp, 0x2663, 0x2665)
            || in(cp, 0x2667, 0x266A) || in(cp, 0x266C, 0x266D) || cp == 0x266F
            || cp == 0x269E || cp == 0x269F || in(cp, 0x26BF, 0x26BF)
            || in(cp, 0x26C6, 0x26CD) || in(cp, 0x26CF, 0x26D3)
            || in(cp, 0x26D5, 0x26E1) || cp == 0x26E3 || in(cp, 0x26E8, 0x26E9)
            || in(cp, 0x26EB, 0x26F1) || cp == 0x26F4 || in(cp, 0x26F6, 0x26F9)
            || in(cp, 0x26FB, 0x26FC) || in(cp, 0x26FE, 0x26FF)
            || cp == 0x273D || cp == 0x2776 || in(cp, 0x277F, 0x277F)
            || in(cp, 0x2B56, 0x2B59)
            || in(cp, 0x3248, 0x324F);
  }

  private static boolean in(int cp, int from, int to) {
    return cp >= from && cp <= to;
  }

  private static boolean isPlainAscii(String text) {
    for (int i = 0; i < text.length(); i++) {
      char ch = text.charAt(i);
      if (ch > 0x7F || ch == '\u001B') {
        return false;
      }
    }
    return true;
  }

  /**
   * One visible code point plus any ANSI prefix that arrived with it.
   */
  private static final class Glyph {
    private final String raw;
    private final int width;
    private final boolean space;

    Glyph(String raw, int width, boolean space) {
      this.raw = raw;
      this.width = width;
      this.space = space;
    }
  }
}
