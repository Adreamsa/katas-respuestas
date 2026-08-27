package kata3_agenda;

/**
 * Kata 3 - Solucion de referencia.
 *
 * Un arreglo de tamano fijo, un contador, y la promesa de que las primeras
 * `total` posiciones siempre estan llenas y las demas siempre en null.
 * Esa promesa se llama invariante, y las tres operaciones de abajo estan
 * escritas para no romperla nunca.
 */
public class AgendaDeSala {

    public static final int MAX_RESERVAS = 20;

    private String salaId;
    private Reserva[] reservas = new Reserva[MAX_RESERVAS];
    private int total = 0;

    public AgendaDeSala(String salaId) {
        if (salaId == null) {
            this.salaId = "";
        } else {
            this.salaId = salaId.trim();
        }
    }

    public String getSalaId() {
        return salaId;
    }

    /**
     * Igual que en la Kata 1: TODO se valida antes de tocar el arreglo.
     * El caso limite 12 existe justamente para cazar la version que guarda
     * primero y detecta el traslape despues.
     */
    public boolean reservar(Reserva reserva) {
        if (reserva == null) {
            return false;
        }
        if (!reserva.esValida()) {
            return false;
        }
        if (total >= MAX_RESERVAS) {
            return false;
        }
        for (int i = 0; i < total; i++) {
            if (reservas[i].seTraslapaCon(reserva)) {
                return false;
            }
            // Rechazar el id repetido salio de la revision (REVISION.md, A1).
            // Sin esta linea entran dos reservas con el mismo id y cancelar()
            // borra "una de las dos" sin que el que llama pueda saber cual.
            // El mismo recorrido sirve para las dos preguntas, asi que no
            // cuesta un solo recorrido extra.
            if (reservas[i].getId().equals(reserva.getId())) {
                return false;
            }
        }

        // ---- a partir de aqui ya nada puede fallar ----
        reservas[total] = reserva;
        total = total + 1;
        return true;
    }

    public boolean cancelar(String reservaId) {
        if (reservaId == null) {
            return false;
        }

        int posicion = -1;
        for (int i = 0; i < total; i++) {
            if (reservas[i].getId().equals(reservaId)) {
                posicion = i;
                break;
            }
        }
        if (posicion == -1) {
            return false;
        }

        // ---- a partir de aqui ya nada puede fallar ----

        // Recorrer a la izquierda. Sin esto quedaria un hueco en medio y el
        // invariante "las primeras total posiciones estan llenas" se romperia:
        // el for de reservar() se saltaria las reservas que quedaron despues
        // del hueco y aceptaria horarios ya ocupados.
        for (int i = posicion; i < total - 1; i++) {
            reservas[i] = reservas[i + 1];
        }

        // Poner en null la ultima posicion que quedo libre.
        // Ver ANALISIS.md: no romperia nada HOY, pero deja viva una
        // referencia a un objeto que ya nadie deberia poder alcanzar.
        reservas[total - 1] = null;

        total = total - 1;
        return true;
    }

    /**
     * Copia, y solo el tramo usado. Misma leccion que getHistorial() en la
     * Kata 1: si devolvieramos el arreglo interno, cualquiera podria escribir
     * reservas[0] = null desde fuera y la agenda no se enteraria.
     *
     * Ojo con el limite de esta copia: es una copia del ARREGLO, no de las
     * Reservas. Las Reservas siguen siendo las mismas de adentro. Es seguro
     * unicamente porque Reserva es inmutable (no tiene setters). Si Reserva
     * tuviera un setInicio(), esta copia no protegeria de nada.
     */
    public Reserva[] getReservas() {
        Reserva[] copia = new Reserva[total];
        for (int i = 0; i < total; i++) {
            copia[i] = reservas[i];
        }
        return copia;
    }

    public int getTotal() {
        return total;
    }
}
