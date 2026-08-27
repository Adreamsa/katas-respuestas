package kata2_cobrador;

/**
 * EL AJUSTE SORPRESA.
 *
 * Esta es la clase que el instructor pide en vivo, ya terminada la kata,
 * para probar el diseno. Suma una cantidad fija al monto (una pluma de
 * salida, un cargo por servicio nocturno).
 *
 * Cuenta lo que hubo que tocar para agregarla:
 *
 *   Cobrador.java ................ 0 lineas
 *   Ajuste.java .................. 0 lineas
 *   PoliticaTarifa.java .......... 0 lineas
 *   las otras tarifas y ajustes .. 0 lineas
 *   este archivo nuevo ........... 20 lineas
 *
 * Compara con el diseno que la kata prohibe: si Cobrador tuviera un switch
 * por tipo de ajuste, habria que abrirlo, agregar una rama, y volver a
 * probar TODO lo que ya funcionaba, porque tocaste el archivo del que
 * dependen los demas casos.
 */
public class RecargoFijo implements Ajuste {

    private long recargoCentavos;
    private boolean valido;

    public RecargoFijo(long recargoCentavos) {
        this.valido = recargoCentavos >= 0;
        this.recargoCentavos = recargoCentavos;
    }

    public boolean esValido() {
        return valido;
    }

    public long aplicar(long montoCentavos, Estancia estancia) {
        // Un recargo invalido no se aplica. Aqui las dos opciones caen del
        // mismo lado (no cobrar de mas), pero se escribe igual que las otras
        // dos para que la regla sea una sola en toda la familia de Ajustes.
        if (!valido) {
            return montoCentavos < 0 ? 0 : montoCentavos;
        }
        if (montoCentavos < 0) {
            return recargoCentavos;
        }
        return montoCentavos + recargoCentavos;
    }
}
