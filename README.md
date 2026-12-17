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
