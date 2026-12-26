/*
 * Copyright (C) 2024 Key Bridge. All rights reserved. Use is subject to license
 * terms.
 *
 * This software is protected by Copyrights and remains the property of
 * Key Bridge and its suppliers, if any. Key Bridge reserves all rights in and to
 * Copyrights and no license is granted under Copyrights in this Software
 * License Agreement.
 *
 * Key Bridge may license Copyrights for commercialization pursuant to
 * the terms of either a Standard Software Source Code License Agreement or a
 * Standard Product License Agreement. A copy of either Agreement can be
 * obtained upon request by sending an email to info@keybridgewireless.com.
 *
 * All information contained herein is the property of Key Bridge and its
 * suppliers, if any. The intellectual and technical concepts contained herein
 * are proprietary.
 */
package net.enjun.ewer.lib.asciitable;

/**
 * An enumerated set of ANSI color and text attribute codes.
 * <p>
 * This enum provides type-safe, reusable ANSI escape sequences for controlling
 * terminal text color, background color, and text styling (bold, underline,
 * blink, etc.).
 * </p>
 * <p>
 * The {@link #format(String, Ansi...)} method is the primary entry point for
 * most use cases. It resets and re-applies formatting on each CR, LF, or CRLF
 * line break so color does not bleed across lines. Enum {@code toString()}
 * returns the constant name; print {@link #getCode()} or use {@code format}.
 * </p>
 * <p>
 * This type is thread-safe. Enum instances and static fields are immutable, and
 * {@code format} uses only local variables.
 * </p>
 *
 * @see <a href="https://en.wikipedia.org/wiki/ANSI_escape_code">ANSI escape
 * code</a>
 * @see
 * <a href="https://stackoverflow.com/questions/5762491/how-to-print-color-in-console-using-system-out-println">
 * How to print color in console</a>
 * @see <a href="https://github.com/fidian/ansi">ANSI Code Generator</a>
 *
 * @author Key Bridge
 * @since v0.0.1 created 2024-02-11
 * @since v3.7.0 rewritten 2024-12-03 as enum with format function
 * @since v1.0.0 fixed 2026-12-26 CR/LF reset, NONE, FAINT, and NORMAL
 */
public enum Ansi {

  /**
   * No formatting (empty code).
   */
  NONE(""),
  // === Reset ===
  /**
   * Reset all attributes (text color, background, style) to terminal defaults.
   */
  CLEAR("0"),
  // === Text Styles ===
  /**
   * Bold / increased intensity.
   */
  BOLD("1"),
  /**
   * Faint / decreased intensity (not widely supported).
   */
  FAINT("2"),
  /**
   * Normal intensity: neither bold nor faint.
   */
  NORMAL("22"),
  /**
   * Italic (not consistently supported across terminals).
   */
  ITALIC("3"),
  /**
   * Underline.
   */
  UNDERLINE("4"),
  /**
   * Slow blink (less than 150 per minute).
   */
  SLOW_BLINK("5"),
  /**
   * Rapid blink (MS-DOS only, rarely supported).
   */
  RAPID_BLINK("6"),
  /**
   * Swap foreground and background colors.
   */
  REVERSE("7"),
  /**
   * Conceal text (rarely supported).
   */
  HIDDEN("8"),
  /**
   * Strikethrough.
   */
  STRIKETHROUGH("9"),
  /**
   * Framed text (rarely supported).
   */
  FRAMED("51"),
  /**
   * Encircled text (rarely supported).
   */
  ENCIRCLED("52"),
  /**
   * Overlined text.
   */
  OVERLINED("53"),
  // === Foreground Colors ===
  /**
   * Black foreground.
   */
  BLACK("30"),
  /**
   * Red foreground.
   */
  RED("31"),
  /**
   * Green foreground.
   */
  GREEN("32"),
  /**
   * Yellow foreground.
   */
  YELLOW("33"),
  /**
   * Blue foreground.
   */
  BLUE("34"),
  /**
   * Purple / magenta foreground.
   */
  PURPLE("35"),
  /**
   * Cyan foreground.
   */
  CYAN("36"),
  /**
   * White foreground.
   */
  WHITE("37"),
  // === Background Colors ===
  /**
   * Black background.
   */
  BLACK_BACKGROUND("40"),
  /**
   * Red background.
   */
  RED_BACKGROUND("41"),
  /**
   * Green background.
   */
  GREEN_BACKGROUND("42"),
  /**
   * Yellow background.
   */
  YELLOW_BACKGROUND("43"),
  /**
   * Blue background.
   */
  BLUE_BACKGROUND("44"),
  /**
   * Purple / magenta background.
   */
  PURPLE_BACKGROUND("45"),
  /**
   * Cyan background.
   */
  CYAN_BACKGROUND("46"),
  /**
   * White background.
   */
  WHITE_BACKGROUND("47");

  /**
   * Escape character used to start an ANSI escape sequence.
   * <p>
   * Value is {@code '\033'} (octal) which equals decimal 27.
   * </p>
   */
  private static final char ESC = '\033';

  /**
   * Every ANSI escape sequence begins with this prefix.
   * <p>
   * Value: {@code ESC + "["}
   * </p>
   */
  private static final String PREFIX = ESC + "[";

  /**
   * Separator used between multiple ANSI codes in a single escape sequence.
   */
  private static final String SEPARATOR = ";";

  /**
   * Every ANSI escape sequence ends with this postfix.
   * <p>
   * Value: {@code "m"}
   * </p>
   */
  private static final String POSTFIX = "m";

  /**
   * Shorthand for the ANSI reset sequence.
   * <p>
   * Equivalent to {@code CLEAR.getCode()}.
   * </p>
   */
  public static final String RESET = PREFIX + CLEAR.code + POSTFIX;

  /**
   * The raw ANSI numeric code for this attribute. Empty for {@link #NONE}.
   */
  private final String code;

  /**
   * Private constructor used only during enum initialization.
   *
   * @param ansiCode the raw ANSI code (without prefix or postfix)
   */
  private Ansi(String ansiCode) {
    this.code = ansiCode;
  }

  /**
   * Returns the full ANSI escape sequence for this single attribute, ready to
   * be printed to a terminal.
   * <p>
   * Example: {@code Ansi.RED.getCode()} returns {@code "\u001B[31m"}.
   * {@link #NONE} returns an empty string.
   * </p>
   *
   * @return the encoded ANSI string for this attribute, or {@code ""} for
   *         {@link #NONE}
   */
  public String getCode() {
    if (code.isEmpty()) {
      return "";
    }
    return PREFIX + code + POSTFIX;
  }

  /**
   * Generates a combined ANSI escape sequence from one or more attributes.
   * {@code null} and {@link #NONE} entries are skipped. The method is private
   * because the public API is {@link #format(String, Ansi...)}.
   *
   * @param ansi the attributes to combine, may be {@code null}
   * @return a complete ANSI escape sequence (e.g. {@code "\u001B[1;31m"}), or
   *         {@code ""} when no printable codes remain
   */
  private static String generate(Ansi... ansi) {
    if (ansi == null || ansi.length == 0) {
      return "";
    }
    StringBuilder sb = new StringBuilder();
    boolean first = true;
    for (Ansi a : ansi) {
      // skip missing and NONE so the sequence never contains an empty parameter
      if (a == null || a.code.isEmpty()) {
        continue;
      }
      if (first) {
        sb.append(PREFIX);
        first = false;
      } else {
        sb.append(SEPARATOR);
      }
      sb.append(a.code);
    }
    if (first) {
      return "";
    }
    sb.append(POSTFIX);
    return sb.toString();
  }

  /**
   * Formats a string with the specified ANSI attributes.
   * <p>
   * This is the recommended method for most applications. It wraps the input
   * text with the requested formatting codes and guarantees that the terminal
   * is returned to its default state after the text (via {@link #RESET}).
   * </p>
   * <p>
   * Multi-line strings are handled specially: each {@code \r\n}, {@code \n}, or
   * {@code \r} is preceded by {@code RESET} and the formatting is re-applied
   * after the break. The original break characters are preserved. This prevents
   * background colors from "spilling" into empty areas of the terminal.
   * </p>
   * <p>
   * A {@code null} string is treated as empty. {@code null} format arrays,
   * empty format arrays, and arrays that contain only {@code null} or
   * {@link #NONE} leave the text unchanged.
   * </p>
   *
   * <h4>Example</h4>
   * <pre>{@code
   * System.out.println(Ansi.format("Hello World", Ansi.BOLD, Ansi.RED));
   * }</pre>
   *
   * @param string  the text to format (may contain CR/LF line breaks), or
   *                {@code null}
   * @param formats zero or more {@link Ansi} attributes to apply
   * @return the fully formatted string with proper reset codes
   */
  public static String format(String string, Ansi... formats) {
    if (string == null) {
      string = "";
    }
    String ansiCode = generate(formats);
    if (ansiCode.isEmpty()) {
      return string;
    }
    StringBuilder sb = new StringBuilder();
    sb.append(ansiCode);
    int i = 0;
    while (i < string.length()) {
      char ch = string.charAt(i);
      if (ch == '\r' || ch == '\n') {
        // close the current line before the break so padding cannot inherit color
        sb.append(RESET);
        if (ch == '\r' && i + 1 < string.length() && string.charAt(i + 1) == '\n') {
          sb.append('\r').append('\n');
          i += 2;
        } else {
          sb.append(ch);
          i++;
        }
        sb.append(ansiCode);
      } else {
        sb.append(ch);
        i++;
      }
    }
    sb.append(RESET);
    return sb.toString();
  }
}
