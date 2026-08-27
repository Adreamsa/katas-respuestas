package kata2_cobrador;

/**
 * Kata 2 - Solucion de referencia.
 *
 * Estancia es un dato, no un calculador. No sabe cuanto cuesta: eso es
 * trabajo de la PoliticaTarifa. Si Estancia tuviera un metodo calcularCosto(),
 * el diseno de toda la kata se vendria abajo.
 *
 * Aqui SI se normaliza (regla 2 del curso, segunda salida): unos minutos
 * negativos tienen una interpretacion razonable, que es "no estuvo".
 * Compara con la Kata 1, donde el dinero malo NO se normaliza: ahi hay que
 * marcar el objeto como invalido, porque redondear dinero en silencio es
 * exactamente lo que no queremos que un sistema de cobro haga.
 */
public class Estancia {

    private int minutos;
    private String tipoVehiculo;

    public Estancia(int minutos, String tipoVehiculo) {
        if (minutos < 0) {
            this.minutos = 0;
        } else {
            this.minutos = minutos;
        }
        if (tipoVehiculo == null) {
            this.tipoVehiculo = "";
        } else {
            this.tipoVehiculo = tipoVehiculo.trim();
        }
    }

    public int getMinutos() {
        return minutos;
    }

    public String getTipoVehiculo() {
        return tipoVehiculo;
    }
}
