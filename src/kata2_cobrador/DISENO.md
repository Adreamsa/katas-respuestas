# DISENO.md — Kata 2, `Cobrador` de estacionamiento

> Entregable de la **fase 0**, más las tres decisiones que el enunciado pide documentar.

---

## 1. El reparto de responsabilidades, en una frase cada uno

| Quién | Sabe | No sabe |
|---|---|---|
| `Estancia` | cuántos minutos y qué vehículo | cuánto cuesta |
| `PoliticaTarifa` | cómo convertir una estancia en un monto base | qué descuentos existen |
| `Ajuste` | cómo transformar un monto | de dónde salió ese monto |
| `Cobrador` | que hay que preguntarle a la política y luego encadenar los ajustes **en orden** | absolutamente nada más |

La línea importante es la última. `Cobrador` no conoce ni un solo nombre de clase concreta. Si en algún momento aparece un `instanceof`, un `switch (tipo)` o el nombre `TarifaPlana` dentro de `Cobrador.java`, el diseño ya se rompió aunque las pruebas sigan pasando.

Cuidado con la trampa de `Estancia`: es tentador darle un método `calcularCosto()`, porque "ella sabe sus minutos". Sería el mismo error con otra cara — el cálculo volvería a estar amarrado al dato, y una segunda tarifa obligaría a abrir `Estancia`.

---

## Pregunta 1 — Los objetos en memoria

Para esta línea:

```java
Cobrador c = new Cobrador(
        new TarifaPorHoraIniciada(2500),
        new Ajuste[] { new DescuentoPorcentual(20), new TopeMaximo(9000) });
```

```
                    ┌──────────────────────────┐
                    │ Cobrador                 │   (1)
                    │  politica ───────────────┼──► TarifaPorHoraIniciada   (2)
                    │  ajustes  ───────┐       │      centavosPorHora = 2500
                    └──────────────────┼───────┘
                                       │
                                       ▼
                    ┌──────────────────────────┐
                    │ Ajuste[]  (la COPIA)     │   (3)
                    │  [0] ────────────────────┼──► DescuentoPorcentual     (5)
                    │  [1] ────────────────────┼──┐    porcentaje = 20
                    └──────────────────────────┘  │
                                                  └► TopeMaximo             (6)
                    ┌──────────────────────────┐       maximoCentavos = 9000
                    │ Ajuste[]  (el ORIGINAL)  │   (4)      ▲
                    │  [0] ───────────────────────────────► │ (a (5))
                    │  [1] ─────────────────────────────────┘
                    └──────────────────────────┘
```

**Seis objetos.** El desglose y las dos sorpresas:

| # | Objeto | Comentario |
|---|---|---|
| 1 | el `Cobrador` | |
| 2 | la `TarifaPorHoraIniciada` | |
| 3 | el arreglo **copia**, el que guarda el Cobrador | **sorpresa 1:** en Java un arreglo es un objeto, no un tipo primitivo. Cuenta |
| 4 | el arreglo **original**, el del `new Ajuste[]{...}` | **sorpresa 2:** hay dos arreglos, porque el constructor copia (ver decisión 4) |
| 5 | el `DescuentoPorcentual` | |
| 6 | el `TopeMaximo` | |

Lo que el dibujo deja ver, y que es todo el punto de la kata:

- **La copia es del arreglo, no de los ajustes.** Los dos arreglos apuntan a los **mismos** objetos (5) y (6). Copiar protege de que alguien reemplace un ajuste desde fuera; no protegería de un ajuste mutable que cambiara por dentro. Por eso los ajustes no tienen setters.
- **El `Cobrador` no tiene un solo campo que diga qué tipo de tarifa es.** Solo tiene una flecha. Cuando llama a `politica.calcular(...)`, Java sigue la flecha en tiempo de ejecución y encuentra el método de `TarifaPorHoraIniciada`. Eso es el polimorfismo, y aquí se ve como lo que es: una flecha que el compilador no necesita resolver.
- Si intercambiaras el objeto (2) por un `TarifaPlana`, **el dibujo no cambia de forma**. Es la misma caja con otra etiqueta. Por eso `Cobrador` no se entera.
- Al llamar a `c.cobrar(new Estancia(90, "auto"))` aparece un séptimo objeto temporal, la `Estancia`, que vive solo mientras dura la llamada.

---

## Pregunta 2 — Agregar la quinta tarifa: interfaces contra un `if` gigante

### Con un `if` dentro de `Cobrador`

La versión que la kata prohíbe se ve más o menos así:

```java
public class Cobrador {
    private String tipoTarifa;
    private long centavosPorHora;      // solo la usa HORA
    private long montoPlano;           // solo la usa PLANA
    private long centavosPorMinuto;    // solo la usa MINUTO
    // ... un campo o dos por cada tarifa que exista

    public Cobrador(String tipoTarifa, long centavosPorHora, long montoPlano, ...) { }

    public long cobrar(Estancia e) {
        long monto;
        if (tipoTarifa.equals("HORA")) {
            monto = ((e.getMinutos() + 59) / 60) * centavosPorHora;
        } else if (tipoTarifa.equals("PLANA")) {
            monto = montoPlano;
        } else if (...) {
        }
        // y otro if igual de largo para los ajustes
    }
}
```

Para agregar la quinta tarifa hay que tocar:

| Dónde | Cuánto |
|---|---|
| un campo nuevo en `Cobrador` (o dos, si la tarifa tiene dos parámetros) | 1–2 líneas |
| un parámetro nuevo en el constructor | 1 línea |
| una rama nueva en la cadena de `if` | 3–4 líneas |
| **cada lugar del programa que construye un `Cobrador`** | 1 línea **por cada uno** |

**Unas 6 a 8 líneas dentro de `Cobrador`, más una línea en cada sitio de construcción.** Y esa última fila es la que de verdad duele: al cambiar la firma del constructor, **el código que ya funcionaba deja de compilar**. Alguien que solo quería agregar una tarifa termina editando archivos que no tienen nada que ver con tarifas.

Y hay un costo que no se mide en líneas: como `Cobrador` cambió, hay que volver a probar **todas** las tarifas, no solo la nueva. El archivo del que todos dependen es el que nunca deberías tener que abrir.

### Con interfaces

| Dónde | Cuánto |
|---|---|
| `Cobrador.java` | **0 líneas** |
| `PoliticaTarifa.java` | **0 líneas** |
| las otras cuatro tarifas y ajustes | **0 líneas** |
| un archivo nuevo | ~15 líneas, todas de la tarifa nueva |

Y como no se tocó nada viejo, **nada viejo puede haberse roto**. Se prueba la clase nueva y ya.

Esto no es teoría: `RecargoFijo.java` de esta carpeta se escribió después de que la kata estaba terminada y probada, y `Cobrador.java` no se abrió. Las pruebas `10a` y `10b` de `MainCobrador` lo demuestran.

---

## Pregunta 3 — ¿Quién evita que un `Ajuste` devuelva un negativo?

**Regla, escrita como comentario en la interfaz `Ajuste`:**

> `aplicar()` nunca devuelve un número negativo. La responsabilidad es de cada `Ajuste`, no del `Cobrador`.

**Por qué cada ajuste y no el `Cobrador`:**

1. **Para que el culpable no se esconda.** Si el `Cobrador` recortara los negativos al final, un ajuste roto quedaría tapado: el total se vería razonable y nadie sabría cuál de los tres ajustes de la cadena metió el número malo. Cada objeto responde por lo que devuelve, y así el defecto se encuentra donde se cometió.

2. **Para que el `Cobrador` siga sin saber nada.** Si recortara después de cada ajuste, estaría imponiendo una regla de negocio a objetos que no conoce. La única cosa que el `Cobrador` sabe hacer es **encadenar**; en el momento en que empieza a corregir, deja de ser genérico y vuelve a acumular reglas — que es justo lo que la kata trata de evitar.

3. **Porque cada ajuste sabe qué significa su propio cero.** `DescuentoPorcentual` sabe que su piso es 0. `TopeMaximo` sabe que su piso es el máximo. `RecargoFijo` sabe que sumar nunca baja de donde estaba. El `Cobrador` no tiene esa información y solo podría aplicar un `if (monto < 0) monto = 0` genérico, que es una respuesta peor.

**El precio de esta decisión, dicho en voz alta:** la regla vive en un comentario, y un comentario no obliga a nadie. Un `Ajuste` escrito por otra persona puede incumplirla y el compilador no dirá una palabra. La herramienta que convertiría esto en una regla que el sistema hace cumplir son las **excepciones** (fuera del alcance actual del curso): con ellas, `aplicar()` podría reventar en el acto al detectar un negativo, señalando la clase culpable, en vez de confiar en que todo el mundo leyó el comentario.

---

## Decisión 1 — El orden de los ajustes

**Elegí: descuento primero, tope después.**

Con monto 10000, descuento 20 %, tope 9000:

| Orden | Cuenta | Resultado |
|---|---|---|
| **descuento → tope** | 10000 → 8000 → 8000 | **8000** ← el elegido |
| tope → descuento | 10000 → 9000 → 7200 | 7200 |

**Por qué.** Un tope es una promesa que se le hace al cliente: *"pase lo que pase, hoy no pagas más de $90"*. Para que esa frase sea verdad, el tope tiene que ser lo último que se aplica. Si se aplica antes del descuento, deja de ser el techo del precio **final** y se convierte en un número intermedio que no significa nada para nadie: ni el cliente ni el negocio pueden señalar el 9000 y decir qué representa.

Con el orden elegido, el sistema cumple una propiedad que se puede escribir y probar: **el resultado nunca es mayor que el tope**, sin importar cuántos ajustes haya antes. Es la prueba `8c` de `MainCobrador`.

Un argumento secundario, del lado del negocio: en el orden inverso el cliente paga 7200 en vez de 8000, o sea que el negocio regala 800 centavos que nunca decidió regalar. El descuento se está aplicando sobre un monto que ya fue recortado, y los dos beneficios se apilan.

**Está verificado con ese caso exacto:** pruebas `8a` (8000), `8b` (7200, para dejar ver que el orden sí cambia el resultado) y `8c` (la propiedad del techo).

**Lo que esta decisión implica:** el orden vive en el **arreglo** que se le pasa al `Cobrador`, no dentro del `Cobrador`. Quien arma el cobrador decide el orden, y el `Cobrador` solo promete respetarlo. Es lo correcto: en un estacionamiento real, ese orden es una política comercial que puede cambiar por sucursal o por temporada, y cambiarla no debería requerir recompilar nada.

## Decisión 2 — El redondeo y el centavo perdido

```java
long descuento = (montoCentavos * porcentaje) / 100;   // trunca hacia abajo
return montoCentavos - descuento;
```

**A favor de quién cae el centavo perdido: de la casa.**

La división entera trunca hacia abajo, así que el **descuento** se redondea hacia abajo, y por lo tanto **lo que paga el cliente se redondea hacia arriba**. El 10 % de 333 es 33.3; el descuento aplicado es 33; el cliente paga 300, no 299.7.

**Por qué me parece aceptable**, y ninguna de las dos razones es "porque es poquito":

1. **Es predecible y siempre para el mismo lado.** No depende del monto ni del humor del redondeo. Se puede escribir en el contrato: *"los descuentos se redondean al centavo inferior"*. Un cliente puede verificar cualquier cobro con una calculadora y llegar al mismo número. Un redondeo que a veces sube y a veces baja es imposible de auditar.
2. **El error está acotado y no se acumula dentro de una cuenta.** Es como máximo 1 centavo por operación, y como cada estancia se cobra una sola vez, no hay forma de que se apile dentro de la misma transacción.

**Si el negocio prefiriera lo contrario**, que el centavo cayera del lado del cliente, la línea sería:

```java
long descuento = (montoCentavos * porcentaje + 99) / 100;   // redondea el descuento hacia arriba
```

Lo importante no es cuál de las dos se elige. Es que alguien la haya elegido, en vez de que salga de un accidente del lenguaje.

**Lo que nunca se hace:** `(long)(monto * 0.9)`. Está medido: en Java, `333 * 0.9` da `299.7` y `(long)(333 * 0.9)` da **299**, cuando la respuesta correcta es 300. `0.9` no existe en binario, y el `(long)` trunca lo que sobra. Es el error más frecuente en las respuestas de IA para esta kata.

## Decisión 3 — Las horas iniciadas

```java
long horasIniciadas = (minutos + 59) / 60;
```

**Por qué funciona.** La división entera de Java trunca hacia abajo, así que `minutos / 60` cuenta horas **completas**, no horas iniciadas: da 1 para 61 minutos, y 61 minutos son dos horas iniciadas.

Sumar 59 antes de dividir empuja cualquier resto, por chico que sea, hasta el siguiente múltiplo de 60, y deja quietos a los múltiplos exactos:

| minutos | `(minutos + 59) / 60` | |
|---|---|---|
| 0 | `59 / 60` = **0** | no se inició ninguna hora |
| 1 | `60 / 60` = **1** | |
| 59 | `118 / 60` = **1** | |
| 60 | `119 / 60` = **1** | exacto: **no** se pasa a 2 |
| 61 | `120 / 60` = **2** | |
| 120 | `179 / 60` = **2** | exacto otra vez |

La clave está en las filas de los múltiplos exactos: 59 es el número más grande que **no** alcanza a cruzar el siguiente umbral por sí solo. Solo cruza cuando ya había un resto distinto de cero que lo ayudara. Por eso 60 sigue dando 1 y 61 salta a 2.

Es el truco general de redondear hacia arriba con enteros: `(a + b - 1) / b`.

## Decisión 4 — Con 0 minutos, ¿se cobra?

**No lo decide el `Cobrador`. Lo decide la política**, y las dos respuestas son correctas:

- `TarifaPorHoraIniciada` cobra **0**. "Hora iniciada" quiere decir que hay que haber iniciado una.
- `TarifaPlana` cobra **la plana completa**. Es un precio por entrar, no por quedarse.

Que la misma pregunta tenga dos respuestas según el objeto es la señal de que el diseño quedó en el lugar correcto. Si el `Cobrador` tuviera que decidirlo, tendría que preguntar de qué tipo es la política, y ahí volvería el `instanceof`.

Si el negocio quisiera cobrar un mínimo por entrar aun con tarifa por hora, eso es un **`RecargoFijo`**, no un parche dentro de `TarifaPorHoraIniciada`. Cuando una regla nueva se puede expresar combinando objetos que ya existen, el diseño está haciendo su trabajo.

## Decisión 5 — El `Cobrador` copia el arreglo que recibe

Es la lección de la Kata 1 vista del otro lado de la puerta. Allá no entregábamos el arreglo interno; aquí no nos quedamos con el arreglo de otro.

Sin la copia:

```java
Ajuste[] mis = { new DescuentoPorcentual(20) };
Cobrador c = new Cobrador(plana10000, mis);
c.cobrar(estancia);              // 8000
mis[0] = new DescuentoPorcentual(90);
c.cobrar(estancia);              // 1000  <-- al cobrador le cambiaron los ajustes
```

El `Cobrador` quedaría a merced de quien lo construyó, y lo peor es que **no hay forma de que se entere**. Es la prueba `11b` de `MainCobrador`.

El límite de esta protección, ya dicho en la pregunta 1: se copia el arreglo, no los ajustes. Alcanza únicamente porque los ajustes no tienen setters.
