/*
 * Copyright (C) 2024 Key Bridge. All rights reserved. Use is subject to license
 * terms.
 *
 * This software code is protected by Copyrights and remains the property of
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

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Defined Unicode characters.
 *
 * @author Key Bridge
 * @since v0.0.1 created 2024-02-11
 * @see <a href="https://unicodeplus.com/block/2200">Mathematical Operators</a>
 * @see <a href="https://symbl.cc/en/unicode/blocks/block-elements/">Block
 * Elements</a>
 * @see <a href="https://symbl.cc/en/unicode/blocks/dingbats/">Dingbats</a>
 * @see <a href="https://www.compart.com/en/unicode/block/U+25A0">Geometric
 * Shapes</a>
 */
public class Unicode {

  /**
   * 0020 ' ' Blank space
   */
  public static final char BLANK = '\u0020';
  /**
   * 2400 ␀ Symbol for Null
   */
  public static final char NULL = '\u2400';

  /**
   * Block elements array of 8 elements populated according to the following
   * table.
   * <pre>
   * +---+------+------------------------------+
   * | # | Code | Description                  |
   * +---+------+------------------------------+
   * | 0 | 2581 | ▁ Lower One Eighth Block     |
   * | 1 | 2582 | ▂ Lower One Quarter Block    |
   * | 2 | 2583 | ▃ Lower Three Eighths Block  |
   * | 3 | 2584 | ▄ Lower Half Block           |
   * | 4 | 2585 | ▅ Lower Five Eighths Block   |
   * | 5 | 2586 | ▆ Lower Three Quarters Block |
   * | 6 | 2587 | ▇ Lower Seven Eighths Block  |
   * | 7 | 2588 | █ Full Block                 |
   * +---+------+------------------------------+
   * </pre>
   *
   * @see <a href="https://symbl.cc/en/unicode/blocks/block-elements/">Block
   * Elements</a>
   */
  public static final char[] BLOCK = new char[]{'\u2581', '\u2582', '\u2583', '\u2584', '\u2585', '\u2586', '\u2587', '\u2588'};
  /**
   * Block elements array of 9 elements populated according to the following
   * table. This array includes a blank space.
   * <pre>
   * +---+------+------------------------------+
   * | # | Code | Description                  |
   * +---+------+------------------------------+
   * | 0 | 0020 |' 'Space - BLANK              |
   * | 1 | 2581 | ▁ Lower One Eighth Block     |
   * | 2 | 2582 | ▂ Lower One Quarter Block    |
   * | 3 | 2583 | ▃ Lower Three Eighths Block  |
   * | 4 | 2584 | ▄ Lower Half Block           |
   * | 5 | 2585 | ▅ Lower Five Eighths Block   |
   * | 6 | 2586 | ▆ Lower Three Quarters Block |
   * | 7 | 2587 | ▇ Lower Seven Eighths Block  |
   * | 8 | 2588 | █ Full Block                 |
   * +---+------+------------------------------+
   * </pre>
   *
   * @see <a href="https://symbl.cc/en/unicode/blocks/block-elements/">Block
   * Elements</a>
   */
  public static final char[] BLOCK_WITH_NULL = new char[]{'\u0020', '\u2581', '\u2582', '\u2583', '\u2584', '\u2585', '\u2586', '\u2587', '\u2588'};
  /**
   * Shade elements array of 5 elements populated according to the following
   * table.
   * <pre>
   * +---+------+------------------------------+
   * | # | Code | Description                  |
   * +---+------+------------------------------+
   * | 0 | 0020 |' 'Space - BLANK              |
   * | 1 | 2591 | ░ Light Shade                |
   * | 2 | 2592 | ▒ Medium Shade               |
   * | 3 | 2593 | ▓ Dark Shade                 |
   * | 4 | 2588 | █ Full Block                 |
   * +---+------+------------------------------+
   * </pre>
   *
   * @see <a href="https://symbl.cc/en/unicode/blocks/block-elements/">Block
   * Elements</a>
   */
  public static final char[] SHADE = new char[]{'\u0020', '\u2591', '\u2592', '\u2593', '\u2588'};

  /**
   * 0020 ' ' Blank space.
   */
  public static final char SHADE_NONE = '\u0020';
  /**
   * 2591 ░ Light Shade
   */
  public static final char SHADE_LIGHT = '\u2591';
  /**
   * 2592 ▒ Medium Shade
   */
  public static final char SHADE_MEDIUM = '\u2592';
  /**
   * 2593 ▓ Dark Shade
   */
  public static final char SHADE_DARK = '\u2593';
  /**
   * 2588 █ Full Block
   */
  public static final char SHADE_SOLID = '\u2588';

  /**
   * 25B2 ▲ Black Up-Pointing Triangle
   */
  public static final char TRIANGLE_UP_BLACK = '\u25B2';
  /**
   * 25B3 △ White Up-Pointing Triangle
   */
  public static final char TRIANGLE_UP_WHITE = '\u25B3';
  /**
   * 25BC ▼ Black Down-Pointing Triangle
   */
  public static final char TRIANGLE_DOWN_BLACK = '\u25BC';
  /**
   * 25BD ▽ White Down-Pointing Triangle
   */
  public static final char TRIANGLE_DOWN_WHITE = '\u25BD';
  /**
   * 25BF ▿ White Down-Pointing Small Triangle
   */
  public static final char TRIANGLE_DOWN_WHITE_SMALL = '\u25BF';
  /**
   * 25BE ▾ Black Down-Pointing Small Triangle
   */
  public static final char TRIANGLE_DOWN_BLACK_SMALL = '\u25BE';

  /**
   * 25B5 ▵ White Up-Pointing Small Triangle
   */
  public static final char TRIANGLE_UP_WHITE_SMALL = '\u25B5';
  /**
   * 25B4 ▴ Black Up-Pointing Small Triangle
   */
  public static final char TRIANGLE_UP_BLACK_SMALL = '\u25B4';

  /**
   * 25C3 ◃ White Left-Pointing Small Triangle
   */
  public static final char TRIANGLE_LEFT_WHITE = '\u25C3';
  /**
   * 25B9 ▹ White Right-Pointing Small Triangle
   */
  public static final char TRIANGLE_RIGHT_WHITE = '\u25B9';

  /**
   * 25C2 ◂ Black Left-Pointing Small Triangle
   */
  public static final char TRIANGLE_LEFT_BLACK = '\u25C2';
  /**
   * 25B8 ▸ Black Right-Pointing Small Triangle
   */
  public static final char TRIANGLE_RIGHT_BLACK = '\u25B8';

  /**
   * 25C9 ◉ Fisheye
   */
  public static final char FISHEYE = '\u25C9';

  /**
   * 25E6 ◦ White Bullet
   */
  public static final char BULLET_WHITE = '\u25E6';

  /**
   * 25C6 ◆ Black Diamond
   */
  public static final char DIAMOND_BLACK = '\u25C6';
  /**
   * 25C7 ◇ White Diamond
   */
  public static final char DIAMOND_WHITE = '\u25C7';

  /**
   * 26A0 ⚠ Warning Sign
   */
  public static final char WARNING = '\u26A0';

  /**
   * 25CA ◊ Lozenge
   */
  public static final char DIAMOND_LOZENGE = '\u25CA';

  /**
   * 2352 ⍒ Apl Functional Symbol Del Stile
   */
  public static final char DELTA_STILE = '\u2352';
  /**
   * 236F ⍯ Apl Functional Symbol Quad Not Equal
   */
  public static final char NOT_EQUAL_FUNCTION = '\u236F';
  /**
   * 2370 ⍰ Apl Functional Symbol Quad Question
   */
  public static final char QUESTION_FUNCTION = '\u2370';

  /**
   * 2713 ✓ Check Mark
   */
  public static final char CHECK = '\u2713';
  /**
   * 2714 Heavy Check Mark
   */
  public static final char CHECK_HEAVY = '\u2714';
  /**
   * 2715 ✕ Multiplication X
   */
  public static final char X_MULTIPLICATION = '\u2715';
  /**
   * 2716 X Heavy Multiplication X
   */
  public static final char X_MULTIPLICATION_HEAVY = '\u2716';
  /**
   * 2717 ✗ Ballot X
   */
  public static final char X_BALLOT = '\u2717';

  /**
   * 25CB ○ White Circle
   */
  public static final char CIRCLE_WHITE = '\u25CB';
  /**
   * 25CF ● Black Circle
   */
  public static final char CIRCLE_BLACK = '\u25CF';
  /**
   * 25CD ◍ Circle with Vertical Fill
   */
  public static final char CIRCLE_FILL_VERTICAL = '\u25CD';
  /**
   * 25CE ◎ Circle with Bullseye
   */
  public static final char CIRCLE_BULLSEYE = '\u25CE';
  /**
   * 25EF ◯ Large Circle
   */
  public static final char CIRCLE_LARGE = '\u25EF';

  /**
   * U+2295 ⊕ Circled Plus
   */
  public static final char CIRCLE_PLUS = '\u2295';
  /**
   * U+2296 ⊖ Circled Minus
   */
  public static final char CIRCLE_MINUS = '\u2296';
  /**
   * U+2297 ⊗ Circled Times
   */
  public static final char CIRCLE_TIMES = '\u2297';
  /**
   * U+2298 ⊘ Circled Division Slash
   */
  public static final char CIRCLE_DIVISION = '\u2298';
  /**
   * U+2299 ⊙ Circled Dot Operator
   */
  public static final char CIRCLE_DOT = '\u2299';
  /**
   * U+229A ⊚ Circled Ring Operator
   */
  public static final char CIRCLE_RING = '\u229A';
  /**
   * U+229B ⊛ Circled Asterisk Operator
   */
  public static final char CIRCLE_ASTERISK = '\u229B';
  /**
   * U+229C ⊜ Circled Equals
   */
  public static final char CIRCLE_EQUALS = '\u229C';
  /**
   * U+229D ⊝ Circled Dash
   */
  public static final char CIRCLE_DASH = '\u229D';

  /**
   * 25CB ○ White Circle
   */
  public static final char CIRCLE_ZERO_QUARTER = '\u25CB'; // CIRCLE_WHITE
  /**
   * 25D4 ◔ Circle with Upper Right Quadrant Black
   */
  public static final char CIRCLE_ONE_QUARTER = '\u25D4';
  /**
   * 25D1 ◑ Circle with Right Half Black
   */
  public static final char CIRCLE_TWO_QUARTER = '\u25D1';
  /**
   * 25D5 ◕ Circle with All But Upper Left Quadrant Black
   */
  public static final char CIRCLE_THREE_QUARTER = '\u25D5';
  /**
   * 25CF ● Black Circle
   */
  public static final char CIRCLE_FOUR_QUARTER = '\u25CF'; // CIRCLE_BLACK

  /**
   * 25CC ◌ Dotted Circle
   */
  public static final char CIRCLE_ZERO_QUARTER_WHITE = '\u25CC'; // CIRCLE_WHITE
  /**
   * 25F7 ◷ White Circle with Upper Right Quadrant
   */
  public static final char CIRCLE_ONE_QUARTER_WHITE = '\u25F7';
  /**
   * 29B6 ⦶ Circled Vertical Bar
   */
  public static final char CIRCLE_TWO_QUARTER_WHITE = '\u29B6';
  /**
   * 25F4 ◴ White Circle with Upper Left Quadrant
   */
  public static final char CIRCLE_THREE_QUARTER_WHITE = '\u25F4';
  /**
   * 25CD ◍ Circle with Vertical Fill
   */
  public static final char CIRCLE_FOUR_QUARTER_WHITE = '\u25CD';

  /**
   * 25DC ◜ Upper Left Quadrant Circular Arc
   */
  public static final char CIRCLE_ARC_UL = '\u25DC';
  /**
   * 25DD ◝ Upper Right Quadrant Circular Arc
   */
  public static final char CIRCLE_ARC_UR = '\u25DD';
  /**
   * 25DE ◞ Lower Right Quadrant Circular Arc
   */
  public static final char CIRCLE_ARC_RR = '\u25DE';
  /**
   * 25DF ◟ Lower Left Quadrant Circular Arc
   */
  public static final char CIRCLE_ARC_LL = '\u25DF';

  /**
   * House: Unicode Character "⌂" (U+2302). Encoded in the Miscellaneous
   * Technical block.
   */
  public static final char HOUSE = '\u2302';

  /**
   * U+22EF ⋯ Midline Horizontal Ellipsis
   */
  public static final char ELLIPSIS_HORIZONTAL = '\u22EF';
  /**
   * U+22EE ⋮ Vertical Ellipsis
   */
  public static final char ELLIPSIS_VERTICAL = '\u22EE';
  /**
   * U+22F0 ⋰ Up Right Diagonal Ellipsis
   */
  public static final char ELLIPSIS_UP_RIGHT = '\u22F0';
  /**
   * U+22F1 ⋱ Down Right Diagonal Ellipsis
   */
  public static final char ELLIPSIS_DOWN_RIGHT = '\u22F1';

  /**
   * U+2208 ∈ Element Of
   */
  public static final char ELEMENT_OF = '\u2208';
  /**
   * U+2209 ∉ Not An Element Of
   */
  public static final char NOT_ELEMENT_OF = '\u2209';

  /**
   * U+224B ≋ Triple Tilde
   */
  public static final char TRIPLE_TILDE = '\u2248';

  /**
   * U+224E ≎ Geometrically Equivalent To
   */
  public static final char GEOMETRICALLY_EQUIVALENT = '\u224E';
  /**
   * U+2251 ≑ Geometrically Equal To
   */
  public static final char GEOMETRICALLY_EQUAL = '\u2251';

  /**
   * U+2260 ≠ Not Equal To
   */
  public static final char NOT_EQUAL = '\u2260';
  /**
   * U+2298 ⊘ Circled Division Slash
   */
  public static final char BAN = '\u2298';

  /**
   * U+2016 ‖ Double vertical bar
   */
  public static final char PAUSE = '\u2016';
  /**
   * U+36B6 ▶	Black right-pointing triangle
   */
  public static final char PLAY = '\u25B6';
  /**
   * U+25B7 ▷	White Right-pointing Triangle
   */
  public static final char PLAY_WHITE = '\u25b7';
  /**
   * U+25A0 ■	Black square
   */
  public static final char STOP = '\u25A0';
  /**
   * U+25A1 □	White square
   */
  public static final char STOP_WHITE = '\u25A1';
  /**
   * U+21B4 ↴	Rightwards arrow with corner downwards
   */
  public static final char SKIP = '\u21B4';
  /**
   * U+2611 ☑	Ballot box with check
   */
  public static final char COMPLETE = '\u2611';

  /**
   * U+3390 ㎐	Square hz
   */
  public static final char HZ = '\u3390';
  /**
   * U+3391 ㎑	Square hz
   */
  public static final char KHZ = '\u3391';
  /**
   * U+3392 ㎒	Square khz
   */
  public static final char MHZ = '\u3392';
  /**
   * U+3393 ㎓ Square ghz
   */
  public static final char GHZ = '\u3393';
  /**
   * U+3394 ㎔ Square thz
   */
  public static final char THZ = '\u3394';

  /**
   * Generate a Unicode circled number between 1 and 20
   *
   * @param digit the digit from 1 to 20
   * @return the Unicode character. e.g. ⑤ for input value 5
   */
  public static char circleDigit(int digit) {
    /**
     * Unicode 2460 (Circled Digit One) translates to decimal 9312. We back off
     * the starting value by one (to 9311) since we're always adding the query
     * digit.
     */
    if (digit > 0 && digit <= 20) {
      return Character.toChars(9311 + digit)[0];
    } else {
      return '?';
    }
  }

  /**
   * Generate a Unicode Negative Circled Digit 1 and 10
   *
   * @param digit the digit from 1 to 10
   * @return the Unicode character. e.g. ❶ for input value 5
   */
  public static char circleDigitNegative(int digit) {
    /**
     * Unicode 2776 ❶ (Dingbat Negative Circled Digit One) translates to decimal
     * 10102. We back off the starting value by one (to 10101) since we're
     * always adding the query digit.
     */
    if (digit > 0 && digit <= 10) {
      return Character.toChars(10101 + digit)[0];
    } else {
      return '?';
    }
  }

  /**
   * Evaluate a block character from the {@link #BLOCK} elements array.
   *
   * @param value a value
   * @param scale the max value to scale against
   * @return the block character
   */
  public static char evaluateBlockChar(double value, double scale) {
    if (scale <= 0) {
      scale = Unicode.BLOCK.length;
    }
    BigDecimal bd = BigDecimal.valueOf((Unicode.BLOCK.length - 1) * value / scale).setScale(0, RoundingMode.HALF_UP);
    return evaluate(BLOCK, bd.intValue());
//    return Unicode.BLOCK[Math.abs(Math.min(Unicode.BLOCK.length - 1, bd.intValue()))]; // ensure valid index
  }

  /**
   * Evaluate a block character from the {@link #BLOCK} elements array.
   *
   * @param value a value
   * @param scale the max value to scale against
   * @return the block character
   */
  public static char evaluateBlockChar(long value, long scale) {
    if (scale <= 0) {
      scale = Unicode.BLOCK.length;
    }
    BigDecimal bd = BigDecimal.valueOf((Unicode.BLOCK.length - 1) * value / scale).setScale(0, RoundingMode.HALF_UP);
    return evaluate(BLOCK, bd.intValue());
//    return Unicode.BLOCK[Math.abs(Math.min(Unicode.BLOCK.length - 1, bd.intValue()))]; // ensure valid index
  }

  /**
   * Evaluate a block character from the {@link #SHADE} elements array.
   *
   * @param value a value
   * @param scale the max value to scale against
   * @return the shade character
   */
  public static char evaluateShadeChar(double value, double scale) {
    if (scale <= 0) {
      scale = Unicode.SHADE.length;
    }
    BigDecimal bd = BigDecimal.valueOf((Unicode.SHADE.length - 1) * value / scale).setScale(0, RoundingMode.HALF_UP);
    return evaluate(SHADE, bd.intValue());
//    return Unicode.SHADE[Math.abs(Math.min(Unicode.SHADE.length - 1, bd.intValue()))]; // ensure valid index
  }

  /**
   * Evaluate a block character from the {@link #SHADE} elements array.
   *
   * @param value a value
   * @param scale the max value to scale against
   * @return the shade character
   */
  public static char evaluateShadeChar(long value, long scale) {
    if (scale <= 0) {
      scale = Unicode.SHADE.length;
    }
    BigDecimal bd = BigDecimal.valueOf((Unicode.SHADE.length - 1) * value / scale).setScale(0, RoundingMode.HALF_UP);
    return evaluate(SHADE, bd.intValue());
//    return Unicode.SHADE[Math.abs(Math.min(Unicode.SHADE.length - 1, bd.intValue()))]; // ensure valid index
  }

  /**
   * Internal helper function to evaluate an index value and ensure that the
   * value does not exceed the character array capacity
   *
   * @param array      a character array
   * @param indexValue the index value
   * @return the character entry
   */
  private static char evaluate(char[] array, int indexValue) {
    int len = array.length - 1;
    int index = indexValue > len ? len : indexValue < 0 ? 0 : indexValue;
    return array[index];
  }

  /**
   * Convert a (unicode) character to HTML.
   * <p>
   * To include a Unicode character, use the format {@code &#xUNICODE;}. For
   * instance, to display the heart symbol (♥), you would use:
   * <p>
   * Heart Symbol: &#x2665; (♥)
   *
   * @param ch the character
   * @return the HTML-encoded string
   */
  public static String toHtml(char ch) {
    return String.format("&#x%04x;", (int) ch);
  }

}
