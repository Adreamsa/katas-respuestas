# Solución de referencia — las 3 katas

> **Material del instructor.** Se muestra a los alumnos **al final**, después de que entregaron.
> No es la única solución correcta: varias decisiones documentadas aquí podían resolverse al revés
> y seguir siendo válidas, siempre que estuvieran argumentadas. Eso es justo lo que se califica.

---

## Cómo correrlo

Hay tres formas y las tres están probadas. Todas compilan a `out/production/katas`, así que no se estorban entre sí.

**1. Desde IntelliJ.** Abre el proyecto y elige una de las tres configuraciones del menú de arriba:

```
Kata 1 - TarjetaPrepago
Kata 2 - Cobrador
Kata 3 - AgendaDeSala
```

Flecha verde y listo. También funciona la flecha del margen junto a cualquier `main`.

**2. Desde la terminal, con el script.** Compila las tres y ejecuta la que le pidas:

```powershell
.\run.ps1              # las tres
.\run.ps1 2            # solo la kata 2
.\run.ps1 -Detalle     # imprime las 177 líneas, no solo el resumen
```

En Git Bash, macOS o Linux es `./run.sh`, `./run.sh 2`, `./run.sh -d`.

Sin `-Detalle` solo imprime las aserciones que **fallaron**, que son las que interesan, más un resumen. Devuelve código de salida 1 si algo falla, así que sirve para un *hook* o para CI.

**3. A mano, con `javac` y `java`.** Desde la raíz del proyecto:

```
javac -d out/production/katas $(find src -name '*.java')
java -cp out/production/katas kata1_tarjeta.MainTarjeta
java -cp out/production/katas kata2_cobrador.MainCobrador
java -cp out/production/katas kata3_agenda.MainAgenda
```

### Estado verificado con JDK 21

| Kata | Aserciones | Resultado |
|---|---|---|
| 1 — `TarjetaPrepago` | 58 | `TODAS LAS PRUEBAS PASARON` |
| 2 — `Cobrador` | 34 | `TODAS LAS PRUEBAS PASARON` |
| 3 — `AgendaDeSala` | 85 | `TODAS LAS PRUEBAS PASARON` |
| | **177** | |
| 2B — `Notificador` (alternativa a la 2, se corre aparte) | 53 | `TODAS LAS PRUEBAS PASARON` |

### La Kata 2B, para sesiones de dos horas

`kata2b_notificador/` es una **alternativa** a la Kata 2, no una cuarta kata. Existe por una razón de reloj: la Kata 2 pide 75 minutos y hay sesiones de dos horas donde solo caben 25 para la kata guiada en vivo.

Enseña lo mismo —composición e interfaces— con la mitad de piezas: **un solo `interface`** (`Canal`) en vez de dos, sin la aritmética de horas iniciadas ni el redondeo de centavos. Y cambia la forma de la composición: el `Cobrador` es un *pipeline* (cada ajuste transforma el monto y se lo pasa al siguiente), el `Notificador` es un *fan-out* (todos los canales reciben lo mismo).

Ese cambio trae su propio caso límite, que es el mejor de la kata corta: **si un canal rechaza, ¿los demás siguen recibiendo?** Cortar al primer fallo hace que el resultado dependa del orden del arreglo, y ese orden no significa nada para nadie.

Dos detalles del diseño que vale la pena señalar en clase:

- **`CanalMemoria` guarda los mensajes en vez de imprimirlos.** Un `CanalConsola` con `System.out.println` no se puede probar: para saber si funcionó habría que leer la pantalla. Es el instrumento de medición de la kata y por eso se entrega ya escrito, con su copia defensiva en `getEnviados()`.
- **`notificar` devuelve `int`, no `boolean`,** y eso parece romper la regla 1 del curso. No la rompe: la regla aplica a operaciones de todo-o-nada. Con tres canales de los que dos aceptaron, un `boolean` tendría que mentir. Es buena pregunta para el pizarrón.

El guion minuto a minuto está en [`02b-kata-notificador.md`](../02b-kata-notificador.md). No tiene `DISENO.md` ni `REVISION.md`: al ser guiada en vivo, el razonamiento se hace en voz alta y las decisiones quedan como comentarios en el código.

### Sobre los paquetes y la `Prueba` repetida

Cada kata es un paquete (`kata1_tarjeta`, `kata2_cobrador`, `kata3_agenda`) y cada archivo empieza con su línea `package`. Es lo único que se agregó al código para que el proyecto compile como un solo módulo.

La razón es concreta: `Prueba.java` está **copiada en las tres carpetas**, porque es el archivo textual de `00-reglas-del-curso.md` y cada kata debe poder verse sola. Sin paquetes, las tres copias caen en el paquete por omisión y chocan:

```
src\kata2_cobrador\Prueba.java:1: error: duplicate class: Prueba
```

Los paquetes le dan a cada copia su propio espacio de nombres y el conflicto desaparece.

> **Al mostrarlo en clase:** la línea `package` es la única del código que los alumnos no han visto. Vale la pena decir en una frase que solo sirve para que las tres katas convivan en un proyecto, y que no cambia nada de lo que hace cada clase.

---

## Qué cubre cada archivo de la rúbrica

| Criterio de `04-rubrica.md` | Peso | Dónde se ve |
|---|---|---|
| El objeto se protege solo | 30 % | Las tres clases validan **todo** antes de la primera asignación, con la frontera marcada por un comentario. Cada operación rechazada tiene dos líneas de prueba en los `Main*` |
| Diseño | 25 % | `kata2_cobrador/RecargoFijo.java` — el ajuste sorpresa, agregado sin abrir `Cobrador.java`. Pruebas `10a` y `10b` |
| Revisión con Claude Code | 30 % | Los tres `REVISION.md`, con filas A, B y C |
| Complejidad y casos límite | 15 % | `kata3_agenda/ANALISIS.md` |

### Entregables por kata

```
kata1_tarjeta/    DISENO.md   TarjetaPrepago.java   MainTarjeta.java   REVISION.md
kata2_cobrador/   DISENO.md   9 clases e interfaces MainCobrador.java  REVISION.md
kata3_agenda/     ANALISIS.md Reserva/AgendaDeSala  MainAgenda.java    REVISION.md
```

---

## Los tres `REVISION.md` no son iguales, y es a propósito

Es lo que más conviene señalar en clase, porque enseña que una revisión puede salir de dos formas muy distintas y las dos son correctas.

| Archivo | Sobre qué código | Qué se ve |
|---|---|---|
| `kata1_tarjeta/REVISION.md` | El **código sembrado del anexo** de `04-rubrica.md` | Cómo se llena la tabla cuando hay defectos graves: **5 filas A**, cada una con su línea de prueba fallando y la salida real |
| `kata2_cobrador/REVISION.md` | La solución de referencia | Cómo se ve una revisión sobre código que ya está bien: **1 fila A**, pero de las que importan |
| `kata3_agenda/REVISION.md` | La solución de referencia | Igual: **1 fila A**, que además casi se clasifica mal |

El de la Kata 1 usa el anexo porque el código de esta carpeta ya está corregido, y una tabla sin hallazgos no le enseña nada a nadie.

**Que salga un solo hallazgo A no significa que la revisión falló.** Es el resultado normal cuando la fase 0 se hizo en serio. Lo que se califica es el argumento, no el conteo.

---

## Los dos defectos que la revisión encontró de verdad

Estos dos **no** son inventados para llenar la tabla. Salieron de revisar el código de referencia después de que ya pasaba todas sus pruebas, y las correcciones están aplicadas.

**Kata 2 — los ajustes normalizaban dinero en silencio, hacia el lado de máximo daño.**
`DescuentoPorcentual(150)` se recortaba a 100 % y regalaba el servicio; `TopeMaximo(-500)` se recortaba a 0 y dejaba todo gratis. Un dedazo en un dígito. Corregido: parámetro inválido ⇒ el ajuste no se aplica. Se falla hacia el lado que hace ruido.

**Kata 3 — `reservar` aceptaba ids repetidos.**
Y entonces `cancelar("D1")` borraba una de las dos sin que quien llamó pudiera saber cuál. Medido: Ana pidió cancelar, recibió `true`, y la sala quedó apartada a nombre de Beto.

Los dos tienen la misma moraleja y vale la pena decirla junta: **las pruebas pasaban antes y pasan ahora.** En el de la Kata 2, yo mismo había escrito el caso esperando el resultado equivocado — o sea que la prueba documentaba mi error en vez de mi intención. Una prueba confirma lo que ya decidiste; no decide por ti.

---

## Para usar en clase

**El momento de la Kata 1.** En `REVISION.md`, fila A2, la primera línea de prueba **pasa** y la segunda falla:

```
OK    recarga que se pasa del tope se rechaza   esperado=false   obtenido=false
FALLA y el saldo NO cambio                      esperado=4900.0  obtenido=5100.0
```

Ahí se justifica sola la regla dura de la rúbrica. Vale la pena proyectarlo antes de que empiecen a escribir su `Main`.

**El momento de la Kata 2.** Pedir `RecargoFijo` en vivo, cronometrando. Quien diseñó bien lo escribe sin abrir `Cobrador.java`. Está en la carpeta con el conteo de líneas tocadas por archivo en el comentario de cabecera.

**El momento de la Kata 3.** El caso 4: `600–660` y `660–720` **se aceptan**. Preguntar quién usó `<=` antes de mostrar la respuesta.

**El de fondo, para el cierre.** Las tres katas son el mismo error visto desde tres alturas distintas:

| | Qué se protege | Cómo |
|---|---|---|
| Kata 1 | un campo | validar antes de asignar; no entregar el arreglo interno |
| Kata 2 | una decisión | ponerla en un objeto que se pueda cambiar sin abrir a los demás |
| Kata 3 | un invariante sobre un conjunto | que ninguna operación deje el conjunto a medias |

---

## Nota sobre las categorías B

`04-rubrica.md` dice que la categoría B es la más valiosa del ejercicio, y estos documentos están escritos para mostrarlo. Cada fila B responde **qué problema resuelve** la herramienta que todavía no tienen, con el ejemplo concreto que la vuelve necesaria:

| Herramienta | Dónde | Qué problema resuelve |
|---|---|---|
| Excepciones | k1 B1, k2 B1, k3 B1 | Que `false` se puede ignorar en silencio, y que es un solo bit para 4 o 6 causas distintas |
| `ArrayList` / `List` | k1 B2, k2 B3 | Que el arreglo fijo te obliga a llevar tú el contador y a saber el tamaño antes de tener el primer elemento |
| `record` | k1 B3, k2 B4, k3 B3 | Que guardar datos como texto tira la estructura para tener que reconstruirla después |
| `HashMap` | k3 B2 | Que buscar por id en un arreglo cuesta `n` porque el arreglo está organizado por otra cosa |

En dos de ellas (`record` y `ArrayList`) los documentos señalan además **lo que la herramienta no resuelve**, que suele ser la parte que sí era el ejercicio.
