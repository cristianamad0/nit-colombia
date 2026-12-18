package io.github.cristianamad0.nit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.SplittableRandom;
import org.junit.jupiter.api.Test;

/**
 * Pruebas de propiedades: cada regla se revisa con miles de NIT generados al azar, con una
 * semilla fija para que cualquier falla se pueda repetir.
 */
class PropiedadesTest {

  private static final long SEMILLA = 20261218L;
  private static final int CASOS = 20_000;

  /** El algoritmo de la DIAN escrito aparte, para comparar con la librería. */
  private static int digitoDian(String digitos) {
    int[] pesos = {3, 7, 13, 17, 19, 23, 29, 37, 41, 43, 47, 53, 59, 67, 71};
    int suma = 0;
    for (int i = 0; i < digitos.length(); i++) {
      suma += (digitos.charAt(digitos.length() - 1 - i) - '0') * pesos[i];
    }
    int residuo = suma % 11;
    return residuo > 1 ? 11 - residuo : residuo;
  }

  private static String digitos(SplittableRandom azar) {
    int largo = azar.nextInt(1, Nit.MAX_DIGITS + 1);
    StringBuilder texto = new StringBuilder();
    for (int i = 0; i < largo; i++) {
      texto.append((char) ('0' + azar.nextInt(10)));
    }
    return texto.toString();
  }

  @Test
  void elDigitoCoincideConElAlgoritmoDeLaDian() {
    SplittableRandom azar = new SplittableRandom(SEMILLA);
    for (int i = 0; i < CASOS; i++) {
      String numero = digitos(azar);
      int dv = Nit.checkDigit(numero);
      assertEquals(digitoDian(numero), dv, () -> "NIT " + numero);
      assertTrue(dv >= 0 && dv <= 9, () -> "dígito fuera de 0 a 9 para " + numero);
    }
  }

  @Test
  void soloElDigitoCorrectoEsValido() {
    SplittableRandom azar = new SplittableRandom(SEMILLA + 1);
    for (int i = 0; i < CASOS; i++) {
      String numero = digitos(azar);
      int dv = Nit.checkDigit(numero);
      for (int otro = 0; otro <= 9; otro++) {
        String texto = numero + "-" + otro;
        if (otro == dv) {
          assertTrue(Nit.isValid(texto), () -> texto + " debería ser válido");
        } else {
          assertFalse(Nit.isValid(texto), () -> texto + " no debería ser válido");
        }
      }
    }
  }

  @Test
  void formatearYLeerDevuelveElMismoNit() {
    SplittableRandom azar = new SplittableRandom(SEMILLA + 2);
    for (int i = 0; i < CASOS; i++) {
      String numero = digitos(azar);
      Nit nit = Nit.of(numero);
      assertEquals(nit, Nit.parse(Nit.format(numero)), () -> "con puntos: " + numero);
      assertEquals(nit, Nit.parse(nit.toPlainString()), () -> "sin puntos: " + numero);
      assertEquals(nit.checkDigit(), Nit.parse(nit.toString()).checkDigit(), () -> "dígito de " + numero);
    }
  }

  @Test
  void losCerosALaIzquierdaNoCambianElDigito() {
    SplittableRandom azar = new SplittableRandom(SEMILLA + 3);
    for (int i = 0; i < CASOS; i++) {
      String numero = digitos(azar);
      if (numero.length() >= Nit.MAX_DIGITS) {
        continue;
      }
      String conCeros = "0".repeat(azar.nextInt(1, Nit.MAX_DIGITS - numero.length() + 1)) + numero;
      assertEquals(Nit.checkDigit(numero), Nit.checkDigit(conCeros), () -> conCeros);
      assertEquals(Nit.of(numero), Nit.of(conCeros), () -> conCeros);
    }
  }

  @Test
  void rechazaLetrasYNumerosDemasiadoLargos() {
    SplittableRandom azar = new SplittableRandom(SEMILLA + 4);
    String prohibidos = "abcXYZ-_,/#+*";
    for (int i = 0; i < CASOS; i++) {
      String numero = digitos(azar);
      int lugar = azar.nextInt(numero.length() + 1);
      char letra = prohibidos.charAt(azar.nextInt(prohibidos.length()));
      String malo = numero.substring(0, lugar) + letra + numero.substring(lugar);
      assertThrows(IllegalArgumentException.class, () -> Nit.checkDigit(malo), () -> malo);
      String largo = numero + "1".repeat(Nit.MAX_DIGITS + 1 - numero.length());
      assertThrows(IllegalArgumentException.class, () -> Nit.checkDigit(largo), () -> largo);
    }
  }
}
