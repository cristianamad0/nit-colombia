# nit-colombia

[![CI](https://github.com/cristianamad0/nit-colombia/actions/workflows/ci.yml/badge.svg)](https://github.com/cristianamad0/nit-colombia/actions/workflows/ci.yml) [![Maven Central](https://img.shields.io/maven-central/v/io.github.cristianamad0/nit-colombia)](https://central.sonatype.com/artifact/io.github.cristianamad0/nit-colombia) [![Javadoc](https://www.javadoc.io/badge/io.github.cristianamad0/nit-colombia.svg)](https://www.javadoc.io/doc/io.github.cristianamad0/nit-colombia) [![OpenSSF Best Practices](https://www.bestpractices.dev/projects/18330/badge)](https://www.bestpractices.dev/projects/18330)

Dígito de verificación (DV) del **NIT** colombiano para Java 17+, **sin dependencias**: calcularlo, validar un NIT escrito y darle formato.

## Instalación

```xml
<dependency>
  <groupId>io.github.cristianamad0</groupId>
  <artifactId>nit-colombia</artifactId>
  <version>0.1.0</version>
</dependency>
```

Gradle: `implementation("io.github.cristianamad0:nit-colombia:0.1.0")`

## Uso

```java
Nit.checkDigit("800197268");        // 4
Nit.isValid("800.197.268-4");       // true
Nit.isValid("800197268-5");         // false
Nit.format("800197268");            // "800.197.268-4"

Nit nit = Nit.parse("899.999.068-1");
nit.number();                       // "899999068"
nit.checkDigit();                   // 1
nit.toPlainString();                // "899999068-1"
```

`parse` lanza `IllegalArgumentException` con un mensaje claro ("Wrong check digit: expected 4 but found 5"); `isValid` solo responde sí o no.

## Cómo se calcula

Es el algoritmo de la DIAN: cada dígito, de derecha a izquierda, se multiplica por 3, 7, 13, 17, 19, 23, 29, 37, 41, 43, 47, 53, 59, 67 y 71. Se suma todo y se saca el residuo entre 11. Si el residuo es 0 o 1, ese es el DV; si no, el DV es 11 menos el residuo.

Un DV correcto solo significa que el número está bien escrito, no que el NIT exista o esté activo en el RUT.

## Promesas y cómo se comprueban

Solo aparece aquí lo que una prueba o el build revisa. Las pruebas de propiedades generan miles de casos al azar con una semilla fija, así que si una falla, el mensaje trae el caso y se repite igual.

| Promesa | Cómo se comprueba |
| --- | --- |
| El DV es el del algoritmo de la DIAN | `PropiedadesTest` lo compara con una implementación escrita aparte en la prueba, en 20.000 NIT al azar de 1 a 15 dígitos. |
| Solo el DV correcto se acepta | En los mismos NIT, cualquier otro dígito se rechaza. |
| Formatear y volver a leer da el mismo NIT, y los ceros a la izquierda no cambian el DV | `PropiedadesTest`, con NIT al azar. |
| Rechaza letras y números de más de 15 dígitos | `PropiedadesTest`, con textos y números al azar. |
| No trae dependencias | Se ve en `pom.xml`: la única dependencia es JUnit, y solo para las pruebas. |
| Funciona en Java 17 y 21 | CI compila y corre todas las pruebas en ambas versiones en cada cambio. |
| La cobertura no baja | JaCoCo mide líneas y ramas cubiertas; el build falla si quedan por debajo del piso fijado en `pom.xml`. La cifra de cada ejecución aparece en el resumen del job de CI. |
| Los casos conocidos dan el resultado esperado | 6 pruebas de ejemplo con valores escritos a mano. |

No cubren: un DV correcto no dice que el NIT exista ni que esté activo en el RUT; eso no lo comprueba ninguna prueba.

## Seguridad

[![OpenSSF Scorecard](https://api.scorecard.dev/projects/github.com/cristianamad0/nit-colombia/badge)](https://scorecard.dev/viewer/?uri=github.com/cristianamad0/nit-colombia)

Cada semana y en cada cambio a `main`, [OpenSSF Scorecard](https://scorecard.dev) revisa las prácticas de seguridad del repositorio: permisos de los workflows, acciones fijadas, dependencias al día y política de seguridad, entre otras. El detalle queda en la pestaña *Security* de GitHub.

Además, [CodeQL](https://codeql.github.com) revisa el código y los workflows en cada pull request, las acciones están fijadas por SHA y [SECURITY.md](SECURITY.md) explica cómo reportar una vulnerabilidad.

## Contribuir

Mira [CONTRIBUTING.md](CONTRIBUTING.md). Ideas: anotación de Bean Validation (`@NitValido`), validación de otros documentos colombianos.

## Licencia

[MIT](LICENSE)

---

## English

Check digit (DV) of the Colombian tax id (NIT) for Java 17+, with no dependencies: calculate it, validate a written NIT and format it.

What is tested: property-based tests over thousands of random inputs (fixed seed, so any failure can be replayed), plus example tests; CI on Java 17 and 21; a JaCoCo line and branch coverage floor that fails the build if coverage drops. Details in the Spanish table above.
