# Kata 2 — POO II: `Cobrador` de estacionamiento

**Tema:** composición, interfaces y diseño de objetos.
**Idea central:** cuando el comportamiento varía, se **combinan objetos pequeños**; no se hacen clases cada vez más grandes ni cadenas de `if`.
**Tiempo:** 75 min.

## Enunciado

Calcular cuánto cobrar por una estancia en un estacionamiento. El tiempo se maneja en **minutos** (nada de fechas). Existen varias tarifas y varios ajustes (descuentos, topes), y deben poder combinarse libremente.

## Contrato obligatorio

```java
public class Estancia {
    public Estancia(int minutos, String tipoVehiculo) { }  // minutos negativos -> 0
    public int    getMinutos()      { }
    public String getTipoVehiculo() { }
}

public interface PoliticaTarifa {
    long calcular(Estancia estancia);
}

public interface Ajuste {
    long aplicar(long montoCentavos, Estancia estancia);
}

public class Cobrador {
    public Cobrador(PoliticaTarifa politica, Ajuste[] ajustes) { }
    public long cobrar(Estancia estancia) { }
}
```

`cobrar` hace exactamente esto: pide el monto a la política y luego pasa ese monto por cada ajuste, **en orden**.

## Clases a entregar

| Clase | Implementa | Comportamiento |
|---|---|---|
| `TarifaPorHoraIniciada` | `PoliticaTarifa` | Toda fracción de hora se cobra completa |
| `TarifaPlana` | `PoliticaTarifa` | Precio único sin importar el tiempo |
| `DescuentoPorcentual` | `Ajuste` | Resta un porcentaje (0 a 100) |
| `TopeMaximo` | `Ajuste` | Si el monto pasa del máximo, lo baja al máximo |

## Restricciones

- `Cobrador` **no puede nombrar ninguna de esas cuatro clases**. Nada de `instanceof`, nada de `switch` por tipo, nada de `import` de las implementaciones. Solo conoce las dos interfaces.
- Prohibido `extends`. Solo `implements`.
- Prohibido `double` en el cálculo del monto.
- **Prueba de fuego del diseño:** el instructor va a pedir en clase un ajuste nuevo (por ejemplo `RecargoFijo`). Si para agregarlo hay que tocar `Cobrador`, el diseño está mal.

## Decisiones que debes tomar y documentar (no hay una sola respuesta correcta)

**1. El orden de los ajustes importa.** Monto 10000, descuento 20 %, tope 9000:

- descuento y luego tope: `8000` → `8000`
- tope y luego descuento: `9000` → `7200`

Elige un orden, escribe por qué, y **verifica ese caso exacto** con `Prueba.igual`.

**2. El redondeo.** El 10 % de 333 centavos es 33.3. Usa división entera:

```java
long descuento = (monto * porcentaje) / 100;   // trunca
return monto - descuento;
```

Escribe en un comentario a favor de quién cae el centavo perdido y por qué te parece aceptable.

**3. Horas iniciadas.** `minutos / 60` da 1 para 61 minutos, y eso está mal. La forma correcta es `(minutos + 59) / 60`. Explica en un comentario por qué funciona.

## Casos límite obligatorios

| # | Caso | Qué revela |
|---|---|---|
| 1 | 0 minutos | ¿Cobra el mínimo o cobra 0? Decídelo y escríbelo |
| 2 | Exactamente 60 minutos, tarifa por hora | ¿1 hora o 2? |
| 3 | 61 minutos | 2 horas |
| 4 | Arreglo de ajustes vacío (`new Ajuste[0]`) | Devuelve la tarifa base sin tocar nada |
| 5 | Descuento de 0 % y de 100 % | El monto original y 0 |
| 6 | `new Estancia(-30, "auto")` | `getMinutos()` devuelve 0 |
| 7 | Tope más alto que el monto | El monto no cambia |
| 8 | Los dos ajustes en el orden que elegiste | El número exacto que documentaste |

## Preguntas para `DISENO.md`

1. Dibuja qué objetos existen en memoria cuando creas un `Cobrador` con 2 ajustes. ¿Cuántos objetos hay en total?
2. Si en vez de interfaces usaras un `if` gigante dentro de `Cobrador` con todas las tarifas, ¿cuántas líneas tendrías que tocar para agregar la quinta tarifa? ¿Y con interfaces?
3. Un `Ajuste` mal escrito podría devolver un número negativo. ¿Quién debería evitarlo: cada ajuste o el `Cobrador`? Escribe tu regla como comentario en la interfaz `Ajuste`.

## Notas para el instructor

- Trampa 1: meter un `switch (tipo)` dentro de `Cobrador`. Se ve polimórfico y no lo es.
- Trampa 2: `(long)(monto * 0.9)`. Es el error más frecuente en las respuestas de IA para esta kata.
- Trampa 3: `minutos / 60`. El caso 3 lo caza.
- El ajuste sorpresa en vivo es la mejor parte de la sesión: quien diseñó bien lo agrega en 6 líneas sin abrir `Cobrador`.
