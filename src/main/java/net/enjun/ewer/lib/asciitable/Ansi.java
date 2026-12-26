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
 * most use cases. It correctly handles multi-line strings by resetting and
 * re-applying formatting on each line to prevent color bleed.
 * </p>
 *
 * <h3>Thread Safety</h3>
 * <p>
 * This class is explicitly thread-safe. All static fields are final, the enum
 * instances are immutable, and the {@code format} and {@code generate} methods
 * use only local variables and thread-confined {@link StringBuilder} instances.
 * </p>
 *
 * <h3>Resource Management</h3>
 * <p>
 * No external resources (files, sockets, etc.) are used. All memory is managed
 * on the stack via immutable strings and locally scoped builders.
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
   * Normal / decreased intensity (not widely supported).
   */
  NORMAL("2"),
  /**
   * Italic (not consistently supported across terminals).
   */
  ITALIC("3"),
  /**
   * Underline.
   */
  UNDERLINE("4"),
  /**
   * Slow blink (less than 150ms).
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
   * The raw ANSI numeric code for this attribute.
   * <p>
   * <strong>Design note:</strong> Kept package-private (default visibility)
   * because it is only used internally by {@link #generate(Ansi...)} and
   * {@link #getCode()}. This maintains strict encapsulation while avoiding
   * unnecessary accessor overhead.
   */
  /*
   * package-private
   */ final String code;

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
   * </p>
   *
   * @return the encoded ANSI string for this attribute
   */
  public String getCode() {
    return PREFIX + code + POSTFIX;
  }

  /**
   * Escape character used to start an ANSI escape sequence.
   * <p>
   * Value is {@code '\033'} (octal) which equals decimal 27.
   * </p>
   */
  private static final char ESC = '\033';

  /**
   * Platform-specific line separator.
   * <p>
   * Used in {@link #format(String, Ansi...)} to ensure each line is
   * independently formatted, preventing color bleed across line boundaries.
   * </p>
   */
  private static final String NEWLINE = System.getProperty("line.separator");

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
   * Equivalent to {@code CLEAR.getCode()}. This is intentionally declared after
   * the static constants it depends on to ensure correct initialization order.
   * </p>
   */
  public static final String RESET = PREFIX + CLEAR.code + POSTFIX;

  /**
   * Generates a combined ANSI escape sequence from one or more attributes.
   * <p>
   * <strong>Implementation note:</strong> A trailing separator is removed by
   * string replacement rather than conditional logic inside the loop. This
   * produces cleaner, more maintainable code at negligible performance cost.
   * The method is private because the public API is
   * {@link #format(String, Ansi...)}.
   * </p>
   *
   * @param ansi the attributes to combine
   * @return a complete ANSI escape sequence (e.g. {@code "\u001B[1;31m"})
   */
  private static String generate(Ansi... ansi) {
    StringBuilder sb = new StringBuilder();
    sb.append(PREFIX);
    for (Ansi a : ansi) {
      sb.append(a.code);
      sb.append(SEPARATOR);
    }
    sb.append(POSTFIX);
    // because the sequence must not end with SEPARATOR
    return sb.toString().replace(SEPARATOR + POSTFIX, POSTFIX);
  }

  /**
   * Formats a string with the specified ANSI attributes.
   * <p>
   * This is the recommended method for most applications. It wraps the input
   * text with the requested formatting codes and guarantees that the terminal
   * is returned to its default state after the text (via {@link #RESET}).
   * </p>
   * <p>
   * Multi-line strings are handled specially: each line is terminated with a
   * {@code RESET} and the formatting is re-applied on the next line. This
   * prevents background colors from "spilling" into empty areas of the
   * terminal.
   * </p>
   *
   * <h4>Example</h4>
   * <pre>{@code
   * System.out.println(Ansi.format("Hello World", Ansi.BOLD, Ansi.RED));
   * }</pre>
   *
   * @param string  the text to format (may contain newlines)
   * @param formats zero or more {@link Ansi} attributes to apply
   * @return the fully formatted string with proper reset codes
   */
  public static String format(String string, Ansi... formats) {
    StringBuilder sb = new StringBuilder();
    String ansiCode = generate(formats);
    sb.append(ansiCode);

    // Each line needs to end the current format (RESET) and start it on the next line.
    // This avoids spilling, i.e. a long line without text but formatted background.
    sb.append(string.replace(NEWLINE, RESET + NEWLINE + ansiCode));
    sb.append(RESET);

    return sb.toString();
  }
}
