# REVISION.md — Kata 2

> Esta revisión **sí** se hizo sobre el código de esta carpeta. A diferencia de la Kata 1, aquí el
> código de partida ya estaba razonablemente bien, y así se ve una revisión de ese tipo: **un solo
> defecto real, pero de los que importan**, y varias filas de las otras dos categorías.
>
> Que salga un solo hallazgo de categoría A no es señal de que la revisión falló. Es el resultado
> normal cuando la fase 0 se hizo en serio.
>
> Todos los números están medidos.

**Prompt que se le pasó a Claude Code:** el textual de `00-reglas-del-curso.md`, fase 3.

---

## La tabla

| # | Qué dijo Claude | Cat. | Mi decisión y por qué |
|---|---|---|---|
| 1 | `DescuentoPorcentual` y `TopeMaximo` recortan en silencio un parámetro de dinero inválido, y lo hacen hacia el lado de máximo daño | **A** | Tiene razón, y es peor de lo que él dijo. Corrijo los tres ajustes: parámetro inválido ⇒ el ajuste no se aplica |
| 2 | `Cobrador.cobrar` truena con `NullPointerException` si `politica` es `null` | **B** | El defecto es real, pero no tengo herramienta en el curso para resolverlo bien |
| 3 | El contrato "`aplicar()` nunca devuelve negativo" vive en un comentario y nada lo hace cumplir | **B** | Correcto. La herramienta que lo resolvería está fuera del alcance actual del curso |
| 4 | `Ajuste[]` de tamaño fijo debería ser `List<Ajuste>` | **B** | Correcto, pero fuera del alcance actual del curso |
| 5 | `Estancia` debería ser un `record` | **B** | Correcto, pero fuera del alcance actual del curso |
| 6 | `montoCentavos * porcentaje` se puede desbordar | **C** | Lo rechazo con números. El desbordamiento es real pero inalcanzable en este dominio |
| 7 | Extrae una clase base `AjusteBase` con la validación compartida | **C** | Lo rechazo. Usa herencia (prohibida) y además debilita justo la decisión que documenté |
| 8 | Copiar el arreglo con un `for` es innecesario, usa `Arrays.copyOf` | **C** | Lo rechazo para este ejercicio, aunque en un proyecto real le daría la razón |

---

## Categoría A — el defecto real

### A1 · Los ajustes normalizan dinero en silencio, hacia el lado equivocado

**Lo que dijo Claude:**

> En `DescuentoPorcentual`, un porcentaje mayor a 100 se recorta a 100. Considera si ese es el
> comportamiento deseado o si el objeto debería marcarse como inválido.

**La línea de prueba, escrita primero:**

```java
Ajuste[] dedazo = { new DescuentoPorcentual(150) };   // el cajero quiso teclear 15
Prueba.igual("un porcentaje absurdo no regala el servicio", 5000L,
        new Cobrador(porHora, dedazo).cobrar(new Estancia(90, "auto")));
```

**Resultado medido, con el código como estaba:**

```
ANTES  DescuentoPorcentual(15)  -> 4250     <- lo que el cajero quería
ANTES  DescuentoPorcentual(150) -> 0        <- lo que obtuvo
ANTES  TopeMaximo(9000)         -> 5000
ANTES  TopeMaximo(-500)         -> 0        <- todo gratis
```

**Por qué está mal.** Empecé por dudarlo, porque recortar a la orilla más cercana es lo que uno hace de forma automática y las pruebas pasaban. Lo que me convenció fue releer la regla del curso: **el dinero no se normaliza en silencio; una duración sí.** Un porcentaje de descuento es dinero. Los minutos de la `Estancia` sí se normalizan, y eso está bien, porque "estuvo -30 minutos" tiene una lectura razonable: no estuvo. Pero "descuento del 150 %" no tiene ninguna lectura razonable, y convertirlo en 100 % es **inventar** una intención que nadie expresó.

Y hay algo que Claude no dijo, que es lo que vuelve grave la fila: **el recorte cae hacia el lado de máximo daño en los dos ajustes.**

| Lo que alguien tecleó | Probablemente quiso | Lo que hacía el código | Efecto |
|---|---|---|---|
| `DescuentoPorcentual(150)` | 15 % | descuento del 100 % | **todo gratis** |
| `TopeMaximo(-500)` | 500 pesos | tope de 0 centavos | **todo gratis** |

Un dedazo en un dígito convierte un descuento del 15 % en un servicio regalado. Y del lado del negocio, este error es **silencioso por diseño**: cobrar de menos no genera reclamos. El cliente no va a la caseta a avisar que le cobraron poco. El error se descubriría en el corte del mes, o no se descubriría.

**Lo que corrijo,** en los tres ajustes:

1. Un parámetro fuera de rango marca el ajuste como inválido (`esValido()`), igual que la tarjeta de la Kata 1. Es la regla 2 del curso, primera salida.
2. Un ajuste inválido **no se aplica**: `aplicar()` devuelve el monto intacto.

El criterio de la segunda parte es el que quiero dejar escrito, porque es más general que esta kata: **cuando no se puede evitar fallar, hay que elegir hacia qué lado.** Un descuento que no se aplica cobra de más, el cliente reclama en la caseta, en ese momento, y alguien lo arregla ese día. Un descuento inválido aplicado al 100 % cobra de menos, no reclama nadie, y el negocio se entera semanas después. **Se falla hacia el lado que hace ruido.**

`RecargoFijo` se corrigió igual aunque ahí las dos opciones caían del mismo lado, para que la regla sea una sola en toda la familia de ajustes y no haya que recordar cuál es la excepción.

**Pruebas que lo demuestran, ya pasando:** `5c` a `5j` de `MainCobrador`.

**Lo que aprendí:** las pruebas pasaban antes y pasan ahora. Ninguna prueba iba a encontrar esto, porque yo mismo había escrito el caso `5c` esperando `0` — o sea, **había convertido el bug en el resultado esperado**. Lo que lo encontró fue releer una regla del curso y preguntarme si el porcentaje contaba como dinero. Una prueba solo puede confirmar lo que ya decidiste; no decide por ti.

---

## Categoría B — correcto, pero fuera del alcance actual del curso

### B1 · `politica == null` truena

> `Cobrador.cobrar` llama a `politica.calcular(estancia)` sin verificar que `politica` no sea `null`.
> `new Cobrador(null, new Ajuste[0]).cobrar(e)` lanza `NullPointerException`.

**Tiene razón, el defecto es real**, y lo dejo sin corregir a propósito. Vale la pena explicar por qué, porque es distinto de las otras filas B.

Con las herramientas del curso, las tres salidas son malas:

| Salida | Por qué no |
|---|---|
| Tratar `null` como una tarifa de 0 | Cobrar 0 en silencio es exactamente el error de A1 otra vez, y ahora en el peor lugar |
| Un campo `valido` + `esValido()`, como en los ajustes | `cobrar` devuelve `long`, no `boolean`. No hay ningún valor de `long` que signifique "no pude" y no signifique también una cantidad de dinero |
| Dejar que truene | Es lo que hace hoy. Feo, pero al menos es ruidoso |

Elegí la tercera, que es la menos mala: si alguien construye un `Cobrador` sin política, el programa se detiene de inmediato y en el lugar del error. Un cobro de 0 en silencio sería peor.

**Qué problema resuelve la herramienta que falta.** Con excepciones, el constructor podría rechazar el `null` en el momento de la construcción:

```java
if (politica == null) throw new IllegalArgumentException("el cobrador necesita una politica");
```

La diferencia no es cosmética: hoy el error revienta en `cobrar()`, que puede ser mucho después y muy lejos del `new Cobrador(...)` que lo causó, y el `NullPointerException` no dice qué faltaba. Con la excepción en el constructor, **el objeto mal formado nunca llega a existir**, y el mensaje señala la línea culpable. Es el mismo problema que el curso resuelve hoy con el campo `valido`; las excepciones son la versión que además funciona cuando el método no puede devolver `boolean`.

### B2 · El contrato de `Ajuste` no lo hace cumplir nadie

> El comentario dice que `aplicar()` nunca devuelve negativo, pero nada lo verifica. Un `Ajuste`
> escrito por otra persona puede incumplirlo y el `Cobrador` lo va a encadenar sin protestar.

**Correcto, y es el punto débil conocido de la decisión que documenté** en `DISENO.md`, pregunta 3. Elegí que la responsabilidad fuera de cada ajuste y no del `Cobrador`, con buenas razones, pero el precio es este: la regla vive en un comentario y un comentario no obliga a nadie. El compilador acepta feliz un `Ajuste` que devuelve `-9999`.

**Qué problema resuelve.** Las excepciones convierten un acuerdo en una regla que el sistema hace cumplir. Cada implementación podría reventar al detectar que va a devolver un negativo, señalando **su propia clase** — que era justo el objetivo de mi decisión: que el culpable no se esconda. Hoy consigo ese objetivo a medias, por convención; con excepciones se conseguiría de verdad.

### B3 · `List<Ajuste>` en vez de `Ajuste[]`

**Qué problema resuelve:** que el arreglo de tamaño fijo obliga a saber cuántos ajustes hay **antes** de tener el primero.

Hoy hay que escribir `new Ajuste[3]` y contar. Con una lista, los ajustes se agregan cuando aparecen, y en un sistema real aparecen de a poco: uno viene de la promoción del día, otro del tipo de cliente, otro del horario. Con `Ajuste[]` habría que contarlos todos primero y luego llenar el arreglo, o crear arreglos temporales y copiarlos.

Aquí se ve además que el problema no es solo de tamaño sino de **orden de construcción**: la lista deja construir la cadena incrementalmente, y el orden importa (decisión 1 de `DISENO.md`).

### B4 · `record` para `Estancia`

**Qué problema resuelve:** `Estancia` es exactamente el caso de uso de un `record` — dos datos, sin comportamiento, inmutable. Los 30 y pico renglones del archivo se vuelven uno.

**Ojo con el detalle**, y por eso esta fila es interesante: un `record` **no** haría la normalización de minutos negativos por sí solo. Habría que escribirla a mano en un constructor compacto. O sea que el `record` ahorra los campos, el constructor trivial y los dos getters, pero **no** la decisión de diseño, que era la parte que valía la pena de esta clase. Es un buen recordatorio de que los atajos del lenguaje ahorran tecleo, no pensamiento.

---

## Categoría C — lo rechazo

### C1 · El desbordamiento de `montoCentavos * porcentaje`

> En `DescuentoPorcentual.aplicar`, la multiplicación `montoCentavos * porcentaje` puede
> desbordarse si `montoCentavos` es muy grande.

**Es técnicamente cierto y lo rechazo, con números.**

Está medido. La multiplicación se desborda cuando `montoCentavos > Long.MAX_VALUE / 100`:

```
Long.MAX_VALUE       = 9223372036854775807
Long.MAX_VALUE / 100 = 92233720368547758 centavos
  o sea              = 922337203685477 pesos
```

Novecientos veintidós **billones** de pesos. Por una estancia de estacionamiento.

Para llegar a ese monto con `TarifaPorHoraIniciada(2500)` haría falta una estancia de unos 36 mil millones de horas, que son más de cuatro millones de años. La `Estancia` recibe los minutos en un `int`, cuyo máximo es 2 147 483 647 minutos ≈ 4 084 años, y a $25 la hora eso da 89 478 485 000 centavos — **siete órdenes de magnitud por debajo** del punto de desbordamiento. El `int` de los minutos ya hace imposible el escenario, aunque nadie lo haya diseñado para eso.

**Por qué sí acepté el argumento de desbordamiento en la Kata 1 y aquí no.** Es la misma objeción y merece la misma vara, así que vale la pena la comparación:

| | Kata 1, `recargar` | Aquí, `DescuentoPorcentual` |
|---|---|---|
| ¿De dónde viene el número grande? | Del **parámetro público**: `recargar(long)` acepta cualquier `long` que le pasen desde fuera | Del **resultado de una política**, que a su vez viene de un `int` de minutos |
| ¿Se puede alcanzar? | Sí, con una sola línea: `t.recargar(Long.MAX_VALUE)` | No, sin cambiar antes el tipo de los minutos |
| Costo de blindarlo | Escribir la resta en vez de la suma. **Cero líneas extra** | Un `if` nuevo, más pruebas para un caso imposible |

La regla que saco de la comparación, y que es lo que quiero recordar: **un desbordamiento que entra por un parámetro público es un defecto; uno que solo se alcanza violando otro límite del sistema es ruido.** Y cuando blindar cuesta cero líneas, se blinda aunque el caso parezca lejano.

### C2 · Extraer una clase base `AjusteBase`

> Los tres ajustes repiten la validación del parámetro y el `if (!valido) return montoCentavos`.
> Extrae una clase abstracta `AjusteBase` que centralice ese comportamiento.

**Lo rechazo, por dos razones, y la segunda es la que importa.**

La primera es de alcance: `extends` está prohibido en esta kata, explícitamente. Solo `implements`.

La segunda es que **la sugerencia contradice la decisión que documenté en `DISENO.md`, pregunta 3**, y esa decisión me sigue pareciendo correcta. El argumento de fondo ahí era: cada `Ajuste` responde por lo que devuelve, para que un ajuste roto no se esconda detrás de una corrección central. Un `AjusteBase` que centraliza el "qué hacer cuando soy inválido" es exactamente esa corrección central, movida un piso más arriba. Mueve la responsabilidad al mismo lugar equivocado del que la saqué a propósito.

Y con números, la duplicación es chica: son 3 líneas por clase, en 3 clases. Nueve líneas contra un archivo nuevo, una jerarquía, y una regla de diseño rota.

Hay una versión de la sugerencia que **sí** aceptaría el día que veamos el tema, y vale la pena anotarla: no una clase base, sino un `Ajuste` que envuelve a otro (`AjusteSeguro`, que recibe un `Ajuste` y le aplica un piso al resultado). Eso se compone en vez de heredar, no toca las clases existentes, y quien quiere la red de seguridad la pide explícitamente. Es la misma idea que ya usa esta kata: **cuando el comportamiento varía, se combinan objetos pequeños.**

### C3 · `Arrays.copyOf` en vez del `for`

> El bucle de copia del constructor de `Cobrador` se escribe en una línea con
> `Arrays.copyOf(ajustes, ajustes.length)`.

**Lo rechazo para este ejercicio, y aquí soy honesto: en un proyecto real le daría la razón.** `Arrays.copyOf` es más corto, más rápido y menos propenso a un error de índice.

Lo rechazo por dos motivos:

1. `java.util.Arrays` no está en la lista de lo disponible en `00-reglas-del-curso.md`.
2. Y el motivo real: **el bucle es el contenido**. Lo que esta kata y la Kata 1 están enseñando es *qué* es una copia y por qué hace falta — que copiar el arreglo no copia los objetos, que hay dos arreglos distintos en memoria, que uno de ellos ya no lo alcanza nadie de fuera. `Arrays.copyOf` esconde justo eso detrás de un nombre. El día que la copia defensiva sea evidente, cambiarlo por la versión de una línea es lo correcto.

---

## Lo que aprendí de esta revisión

Lo que más me sirvió no fue lo que Claude encontró, sino **hasta dónde no llegó**. En A1 vio que recortar el 150 a 100 era discutible, pero no vio que el recorte caía hacia el lado del máximo daño, ni que la misma falla estaba en `TopeMaximo`. La observación estaba a medias; la parte que la volvía grave la puse yo al ir a comprobarla.

Lo segundo es el contraste entre A1 y C1: las dos son objeciones sobre un número que se sale de rango, y una es un defecto grave y la otra es ruido. La diferencia no está en el código, está en **si alguien puede llegar ahí desde fuera**. Un revisor que no conoce el dominio no puede distinguirlas, y por eso la decisión no se le puede delegar.

Lo tercero, y lo más incómodo: en A1 yo había escrito la prueba `5c` esperando el resultado equivocado. Mis pruebas no me protegieron porque documentaban mi error en vez de mi intención.
