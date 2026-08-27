package kata2_cobrador;

/**
 * Precio unico sin importar el tiempo.
 *
 * Ni siquiera mira la Estancia, y eso esta bien: el parametro forma parte
 * del contrato de la interfaz, no de la obligacion de usarlo.
 *
 * Nota para el caso limite 1: con 0 minutos esta tarifa cobra la plana
 * completa, mientras que TarifaPorHoraIniciada cobra 0. Las dos respuestas
 * son correctas porque la pregunta "cuanto se cobra por 0 minutos" es una
 * decision de la POLITICA, no del Cobrador. Ese es justo el punto de la kata.
 */
public class TarifaPlana implements PoliticaTarifa {

    private long centavos;

    public TarifaPlana(long centavos) {
        if (centavos < 0) {
            this.centavos = 0;
        } else {
            this.centavos = centavos;
        }
    }

    public long calcular(Estancia estancia) {
        return centavos;
    }
}
