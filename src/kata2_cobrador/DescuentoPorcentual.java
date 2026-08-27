package kata2_cobrador;

/**
 * Resta un porcentaje del monto.
 *
 * OJO: esta clase se corrigio despues de la revision. Ver REVISION.md, fila A1.
 * La primera version recortaba un porcentaje invalido a la orilla mas cercana
 * (150 -> 100), y eso convertia un dedazo del cajero en un regalo del 100%.
 */
public class DescuentoPorcentual implements Ajuste {

    private int porcentaje;
    private boolean valido;

    public DescuentoPorcentual(int porcentaje) {
        // Regla del curso: el dinero NO se normaliza en silencio. Un
        // porcentaje fuera de 0..100 no tiene una interpretacion razonable,
        // asi que el objeto se marca invalido (Regla 2, primera salida), como
        // la tarjeta de la Kata 1.
        this.valido = porcentaje >= 0 && porcentaje <= 100;
        this.porcentaje = porcentaje;
    }

    /**
     * No forma parte de la interfaz Ajuste. Sirve para que quien arma el
     * Cobrador pueda revisar sus ajustes ANTES de cobrarle a alguien.
     */
    public boolean esValido() {
        return valido;
    }

    public long aplicar(long montoCentavos, Estancia estancia) {
        // Un ajuste invalido NO se aplica: devuelve el monto intacto.
        //
        // La eleccion importante aqui no es "hacer algo" sino hacia que lado
        // fallar. Un descuento invalido que no se aplica cobra de mas y el
        // cliente reclama en la caseta, en ese momento, y alguien lo arregla.
        // Un descuento invalido que se aplica al 100% cobra de menos, no
        // reclama nadie, y el negocio se entera hasta el corte del mes.
        // Se falla del lado que hace ruido.
        if (!valido) {
            return montoCentavos;
        }
        if (montoCentavos <= 0) {
            return 0;
        }

        // NUNCA (long)(monto * 0.9). Ese es el error mas comun en esta kata.
        // 0.9 no existe en binario. Medido de verdad: en Java, 333 * 0.9 da
        // 299.7 y (long)(333 * 0.9) da 299, cuando la respuesta correcta es
        // 300. Un centavo por operacion, por un ano de operaciones, es un
        // descuadre real en la contabilidad.
        //
        // Con enteros no hay nada que interpretar: es exacto por definicion.
        long descuento = (montoCentavos * porcentaje) / 100;

        // A quien le cae el centavo perdido:
        //
        // La division entera trunca hacia abajo, asi que el DESCUENTO se
        // redondea hacia abajo, y por lo tanto lo que paga el cliente se
        // redondea hacia ARRIBA. El centavo se queda en la casa.
        // 10% de 333 = 33.3 -> descuento 33 -> el cliente paga 300.
        //
        // Es aceptable por dos razones, y ninguna de las dos es "porque es
        // poquito": (1) es una regla fija y predecible, siempre el mismo
        // lado, y se le puede escribir en el contrato al cliente; (2) el
        // error esta acotado a un centavo por operacion y no se acumula
        // dentro de una misma cuenta.
        //
        // Si el negocio prefiriera que el centavo cayera del lado del
        // cliente, la linea seria:  (montoCentavos * porcentaje + 99) / 100
        // Lo importante no es cual se elige, sino haberlo elegido.
        return montoCentavos - descuento;
    }
}
