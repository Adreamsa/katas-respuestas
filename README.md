# Katas de POO en Java — enunciados y soluciones

Material de un taller de programación orientada a objetos para estudiantes principiantes. Tres katas, con enunciados, rúbrica, **soluciones de referencia completas** y las pruebas que las verifican.

> ### ⚠️ Este repositorio contiene las respuestas
>
> Si eres alumno del taller y todavía no entregas, **no sigas leyendo**. La parte que enseña es
> equivocarse solo y después revisarlo. Las soluciones están en `src/` y arruinan el ejercicio si
> las lees antes.

---

## Las tres katas

| # | Kata | Tema | Enunciado |
|---|---|---|---|
| 1 | `TarjetaPrepago` | Clases, encapsulación, constructores | [`01-kata-tarjeta.md`](01-kata-tarjeta.md) |
| 2 | `Cobrador` de estacionamiento | Composición e interfaces | [`02-kata-cobrador.md`](02-kata-cobrador.md) |
| 3 | `AgendaDeSala` | Invariantes sobre un conjunto, complejidad | [`03-kata-agenda.md`](03-kata-agenda.md) |

Hay una cuarta, que es una **alternativa** a la kata 2, no una kata más:

| # | Kata | Cuándo usarla | Enunciado |
|---|---|---|---|
| 2B | `Notificador` | Sesión de 2 horas: la kata 2 en 25 min guiados en vivo | [`02b-kata-notificador.md`](02b-kata-notificador.md) |

La 2B enseña lo mismo que la 2 —composición e interfaces— con un solo `interface` en vez de dos, y sin
la aritmética de horas iniciadas ni el redondeo de centavos. Si tienes los 75 minutos completos, usa la 2:
es más rica. Si tienes 25, usa la 2B.

Antes de cualquiera: [`00-reglas-del-curso.md`](00-reglas-del-curso.md). La rúbrica está en [`04-rubrica.md`](04-rubrica.md).

**La idea que atraviesa las tres:** encapsular no es poner `private` y generar getters y setters. Es que no exista ninguna secuencia de llamadas que deje al objeto en un estado imposible.

## Restricciones del taller

Las soluciones están escritas con lo que un alumno de este punto del temario ya vio. **Sin** excepciones, colecciones, genéricos, herencia, `record`, streams, `var` ni librerías externas. Solo clases, `interface`, arreglos de tamaño fijo y tipos primitivos.

Las convenciones que sustituyen a lo que falta:

- El dinero se maneja en `long` de **centavos**. Nunca `double`.
- Los métodos que pueden fallar devuelven `boolean`. `false` significa que la operación se rechazó y que **el estado del objeto no cambió**.
- Un constructor no puede avisar de un error, así que el objeto se marca inválido (`esValida()`) o el dato se normaliza. Cuál de las dos es parte del ejercicio.
- Las pruebas se escriben a mano con una clase `Prueba` de 20 líneas, que es un `assertEquals` casero.

## Cómo correr las soluciones

Necesitas un JDK 21 o más nuevo. Desde la raíz del proyecto:

```powershell
.\run.ps1              # compila y corre las tres
.\run.ps1 2            # solo la kata 2
.\run.ps1 2b           # la alternativa express de la kata 2
.\run.ps1 -Detalle     # imprime las 177 aserciones, no solo el resumen
```

En Git Bash, macOS o Linux: `./run.sh`, `./run.sh 2`, `./run.sh 2b`, `./run.sh -d`.

La 2B no entra en `.\run.ps1` sin argumento a propósito: es una alternativa a la kata 2, no una cuarta kata.

Devuelve código de salida 1 si algo falla, así que sirve para CI. También puedes abrir el proyecto en IntelliJ y usar las configuraciones de ejecución que ya vienen listas, o compilar a mano:

```
javac -d out/production/katas $(find src -name '*.java')
java -cp out/production/katas kata1_tarjeta.MainTarjeta
```

### Estado

| Kata | Aserciones | |
|---|---|---|
| 1 — `TarjetaPrepago` | 58 | ✅ |
| 2 — `Cobrador` | 34 | ✅ |
| 3 — `AgendaDeSala` | 85 | ✅ |
| | **177** | |

Y la alternativa, que se corre aparte:

| Kata | Aserciones | |
|---|---|---|
| 2B — `Notificador` | 53 | ✅ |

## Qué hay en `src/`

Cada kata es un paquete con su código, sus pruebas y sus documentos de razonamiento:

```
src/kata1_tarjeta/    DISENO.md    TarjetaPrepago.java    MainTarjeta.java    REVISION.md
src/kata2_cobrador/   DISENO.md    9 clases e interfaces  MainCobrador.java   REVISION.md
src/kata3_agenda/     ANALISIS.md  Reserva, AgendaDeSala  MainAgenda.java     REVISION.md
src/kata2b_notificador/            Canal + 3 canales      MainNotificador.java
```

Los documentos son la mitad del ejercicio, no un anexo:

- **`DISENO.md`** — lo que se escribe *antes* de programar: el invariante, el orden de las validaciones y las decisiones que el enunciado deja abiertas.
- **`ANALISIS.md`** (kata 3) — la tabla de complejidad contada a mano y el porqué de cada número. Incluye el resultado bonito de la kata: `cancelar` cuesta exactamente `n` recorridos **siempre**, porque lo que ahorras buscando lo pagas corriendo elementos.
- **`REVISION.md`** — la revisión del código con una IA, clasificando cada observación en tres categorías: **A** defecto real, **B** correcto pero fuera del temario, **C** lo rechazo y aquí está por qué. Lo que se califica es el argumento, no cuántos errores encontró la herramienta.

Detalles en [`src/README.md`](src/README.md).

## Lo que quizá te interese aunque no hagas las katas

Los tres `REVISION.md` no son iguales, y es a propósito:

- El de la **kata 1** revisa un código sembrado con cinco fallas reales, así que muestra cómo se ve la tabla llena de hallazgos graves — con la salida medida de cada uno: el `3.0000000000000013` de sumar 30 veces `0.10` en `double`, el `esperado=4900.0 obtenido=5100.0` de un método que devuelve `false` con el objeto ya corrupto.
- Los de las **katas 2 y 3** revisan la solución de referencia, que ya estaba bien, y encuentran **un solo defecto cada uno**. Los dos son reales y están corregidos:
  - Los ajustes del cobrador normalizaban dinero en silencio *hacia el lado de máximo daño*: `DescuentoPorcentual(150)` se recortaba a 100 % y regalaba el servicio.
  - `reservar` aceptaba ids repetidos, y entonces `cancelar("D1")` borraba una de las dos sin que quien llamó pudiera saber cuál.

Los dos comparten una moraleja que vale más que los defectos: **las pruebas pasaban antes y pasan ahora.** En el primero, el caso de prueba estaba escrito esperando el resultado equivocado — documentaba el error en vez de la intención. Una prueba confirma lo que ya decidiste; no decide por ti.

## Licencia

Material educativo de libre uso. Si lo aprovechas para dar clase, adelante.
