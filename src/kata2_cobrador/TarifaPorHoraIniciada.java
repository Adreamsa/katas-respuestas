package kata2_cobrador;

/**
 * Toda fraccion de hora se cobra completa.
 */
public class TarifaPorHoraIniciada implements PoliticaTarifa {

    private long centavosPorHora;

    public TarifaPorHoraIniciada(long centavosPorHora) {
        if (centavosPorHora < 0) {
            this.centavosPorHora = 0;
        } else {
            this.centavosPorHora = centavosPorHora;
        }
    }

    public long calcular(Estancia estancia) {
        long minutos = estancia.getMinutos();

        // Por que (minutos + 59) / 60 y no minutos / 60:
        //
        // La division entera de Java trunca hacia abajo. 61 / 60 da 1, y 61
        // minutos son DOS horas iniciadas. Sumar 59 antes de dividir empuja
        // cualquier resto, por chico que sea, hasta el siguiente multiplo
        // de 60, y deja quietos a los multiplos exactos:
        //
        //    0 min  -> ( 0 + 59) / 60 = 0    (no se inicio ninguna hora)
        //    1 min  -> ( 1 + 59) / 60 = 1
        //   59 min  -> (59 + 59) / 60 = 1
        //   60 min  -> (60 + 59) / 60 = 1    <- exacto, NO se pasa a 2
        //   61 min  -> (61 + 59) / 60 = 2
        //  120 min  -> (120 + 59)/ 60 = 2    <- exacto otra vez
        //
        // Es el truco general de "redondear hacia arriba con enteros":
        // (a + b - 1) / b. Funciona porque el 59 solo alcanza a cruzar el
        // umbral cuando ya habia un resto distinto de cero.
        long horasIniciadas = (minutos + 59) / 60;

        // Decision del caso limite 1: con 0 minutos se cobra 0.
        // "Hora iniciada" quiere decir que hay que haber iniciado una.
        // Si el negocio quisiera cobrar un minimo por entrar, eso es un
        // Ajuste (un RecargoFijo), no un parche dentro de esta clase.
        return horasIniciadas * centavosPorHora;
    }
}
