package io.github.cristianamad0.nit;

import java.util.Objects;

/**
 * The Colombian tax id (NIT) and its check digit ("dígito de verificación", DV).
 *
 * <p>The DIAN check digit uses modulo 11 with the weights 3, 7, 13, 17, 19, 23, 29, 37, 41, 43,
 * 47, 53, 59, 67 and 71, applied from the rightmost digit.
 *
 * <pre>{@code
 * Nit.checkDigit("800197268");      // 4
 * Nit.isValid("800.197.268-4");     // true
 * Nit.format("800197268");          // "800.197.268-4"
 * Nit nit = Nit.parse("800197268-4");
 * }</pre>
 *
 * <p>A valid check digit only means the number is well formed; it does not mean the NIT exists or
 * is active in the RUT.
 */
public final class Nit {

  /** Most digits a NIT can have without its check digit. */
  public static final int MAX_DIGITS = 15;

  private static final int[] WEIGHTS = {3, 7, 13, 17, 19, 23, 29, 37, 41, 43, 47, 53, 59, 67, 71};

  private final String number;
  private final int checkDigit;

  private Nit(String number, int checkDigit) {
    this.number = number;
    this.checkDigit = checkDigit;
  }

  /**
   * Calculates the check digit of a NIT.
   *
   * @param number the NIT without check digit; dots and spaces are ignored
   * @return the check digit, from 0 to 9
   * @throws IllegalArgumentException if the number is empty, too long or has other characters
   */
  public static int checkDigit(String number) {
    String digits = digitsOf(number);
    int sum = 0;
    for (int i = 0; i < digits.length(); i++) {
      int digit = digits.charAt(digits.length() - 1 - i) - '0';
      sum += digit * WEIGHTS[i];
    }
    int remainder = sum % 11;
    return remainder > 1 ? 11 - remainder : remainder;
  }

  /**
   * Creates a NIT from its number, calculating the check digit.
   *
   * @param number the NIT without check digit; dots and spaces are ignored
   * @return the NIT
   */
  public static Nit of(String number) {
    String digits = stripLeadingZeros(digitsOf(number));
    return new Nit(digits, checkDigit(digits));
  }

  /**
   * Reads a NIT written with its check digit, as {@code 800197268-4} or {@code 800.197.268-4}.
   *
   * @param text the NIT and its check digit separated by a hyphen
   * @return the NIT
   * @throws IllegalArgumentException if the text is malformed or the check digit is wrong
   */
  public static Nit parse(String text) {
    Objects.requireNonNull(text, "text");
    int dash = text.lastIndexOf('-');
    if (dash < 0) {
      throw new IllegalArgumentException("Expected the check digit after a hyphen, as 800197268-4");
    }
    String dvText = text.substring(dash + 1).trim();
    if (dvText.length() != 1 || !Character.isDigit(dvText.charAt(0))) {
      throw new IllegalArgumentException("The check digit must be a single digit");
    }
    Nit nit = of(text.substring(0, dash));
    if (nit.checkDigit != dvText.charAt(0) - '0') {
      throw new IllegalArgumentException(
          "Wrong check digit: expected " + nit.checkDigit + " but found " + dvText);
    }
    return nit;
  }

  /**
   * Tells whether a NIT written with its check digit is well formed.
   *
   * @param text for example {@code 800.197.268-4}
   * @return true if {@link #parse(String)} would succeed
   */
  public static boolean isValid(String text) {
    if (text == null) {
      return false;
    }
    try {
      parse(text);
      return true;
    } catch (IllegalArgumentException e) {
      return false;
    }
  }

  /**
   * Formats a NIT with thousands dots and its check digit.
   *
   * @param number the NIT without check digit
   * @return for example {@code 800.197.268-4}
   */
  public static String format(String number) {
    return of(number).toString();
  }

  /**
   * Returns the number without check digit or dots.
   *
   * @return for example {@code 800197268}
   */
  public String number() {
    return number;
  }

  /**
   * Returns the check digit.
   *
   * @return a digit from 0 to 9
   */
  public int checkDigit() {
    return checkDigit;
  }

  /**
   * Returns the NIT without dots, as many forms ask for it.
   *
   * @return for example {@code 800197268-4}
   */
  public String toPlainString() {
    return number + "-" + checkDigit;
  }

  /**
   * Returns the NIT with thousands dots.
   *
   * @return for example {@code 800.197.268-4}
   */
  @Override
  public String toString() {
    StringBuilder grouped = new StringBuilder();
    int firstGroup = number.length() % 3 == 0 ? 3 : number.length() % 3;
    grouped.append(number, 0, firstGroup);
    for (int i = firstGroup; i < number.length(); i += 3) {
      grouped.append('.').append(number, i, i + 3);
    }
    return grouped + "-" + checkDigit;
  }

  /** Two NITs are equal when their numbers are equal. */
  @Override
  public boolean equals(Object other) {
    return other instanceof Nit && ((Nit) other).number.equals(number);
  }

  @Override
  public int hashCode() {
    return number.hashCode();
  }

  private static String digitsOf(String number) {
    Objects.requireNonNull(number, "number");
    StringBuilder digits = new StringBuilder();
    for (int i = 0; i < number.length(); i++) {
      char c = number.charAt(i);
      if (c >= '0' && c <= '9') {
        digits.append(c);
      } else if (c != '.' && c != ' ') {
        throw new IllegalArgumentException("A NIT can only contain digits, dots and spaces");
      }
    }
    if (digits.length() == 0) {
      throw new IllegalArgumentException("A NIT needs at least one digit");
    }
    if (digits.length() > MAX_DIGITS) {
      throw new IllegalArgumentException("A NIT has at most " + MAX_DIGITS + " digits");
    }
    return digits.toString();
  }

  private static String stripLeadingZeros(String digits) {
    int i = 0;
    while (i < digits.length() - 1 && digits.charAt(i) == '0') {
      i++;
    }
    return digits.substring(i);
  }
}
