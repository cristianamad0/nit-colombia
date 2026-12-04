package io.github.cristianamad0.nit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Check digits of public NITs: DIAN, Ecopetrol and Bancolombia. */
class NitTest {

  @Test
  void checkDigitsOfKnownNits() {
    assertEquals(4, Nit.checkDigit("800197268"));
    assertEquals(1, Nit.checkDigit("899999068"));
    assertEquals(8, Nit.checkDigit("890903938"));
    assertEquals(4, Nit.checkDigit("800.197.268"));
  }

  @Test
  void remaindersZeroAndOneAreKept() {
    // "1": 1*3 = 3 -> 11 - 3 = 8. "4": 4*3 = 12 -> remainder 1 -> DV 1. "0": DV 0.
    assertEquals(8, Nit.checkDigit("1"));
    assertEquals(1, Nit.checkDigit("4"));
    assertEquals(0, Nit.checkDigit("0"));
  }

  @Test
  void validatesWrittenNits() {
    assertTrue(Nit.isValid("800197268-4"));
    assertTrue(Nit.isValid("800.197.268-4"));
    assertTrue(Nit.isValid(" 899.999.068 - 1 "));
    assertFalse(Nit.isValid("800197268-5"));
    assertFalse(Nit.isValid("8001972684"));
    assertFalse(Nit.isValid("80019726A-4"));
    assertFalse(Nit.isValid("-4"));
    assertFalse(Nit.isValid(null));
  }

  @Test
  void parsesAndFormats() {
    Nit nit = Nit.parse("890.903.938-8");
    assertEquals("890903938", nit.number());
    assertEquals(8, nit.checkDigit());
    assertEquals("890.903.938-8", nit.toString());
    assertEquals("890903938-8", nit.toPlainString());
    assertEquals("800.197.268-4", Nit.format("800197268"));
    assertEquals("1.234-1", Nit.format("1234"));
    assertEquals(Nit.of("800197268"), Nit.parse("800.197.268-4"));
  }

  @Test
  void parseExplainsAWrongCheckDigit() {
    IllegalArgumentException error =
        assertThrows(IllegalArgumentException.class, () -> Nit.parse("800197268-5"));
    assertEquals("Wrong check digit: expected 4 but found 5", error.getMessage());
  }

  @Test
  void rejectsTooLongNumbers() {
    assertThrows(IllegalArgumentException.class, () -> Nit.checkDigit("1234567890123456"));
    assertEquals(Nit.checkDigit("123456789012345"), Nit.checkDigit("123.456.789.012.345"));
  }
}
