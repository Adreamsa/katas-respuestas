package kata2_cobrador;

/**
 * El Cobrador hace exactamente dos cosas: pide el monto a la politica y
 * pasa ese monto por cada ajuste, en orden.
 *
 * Fijate en lo que NO aparece en este archivo:
 *   - Ni un solo nombre de las clases concretas (TarifaPlana, TopeMaximo...).
 *   - Ni un instanceof, ni un switch por tipo de vehiculo.
 *   - Ni una regla de negocio: cuanto cuesta una hora, cuanto descuenta un
 *     cupon, cual es el tope. Todo eso vive en los objetos que recibe.
 *
 * Esa es la prueba de fuego del diseno: agregar RecargoFijo no obliga a
 * abrir este archivo. Si tuvieras que hacerlo, el diseno estaria mal.
 */
public class Cobrador {

    private PoliticaTarifa politica;
    private Ajuste[] ajustes;

    public Cobrador(PoliticaTarifa politica, Ajuste[] ajustes) {
        this.politica = politica;
        // Misma leccion de la Kata 1, del otro lado de la puerta: alli no
        // entregabamos el arreglo interno, aqui no nos quedamos con el
        // arreglo de otro. Sin esta copia, quien construyo el Cobrador
        // conserva una referencia al mismo arreglo y puede cambiarle los
        // ajustes despues, sin avisar.
        //
        // Ojo con el limite de la copia: copiamos el ARREGLO, no los objetos
        // Ajuste. Siguen siendo los mismos objetos compartidos. Nos protege
        // de que alguien reemplace un ajuste, no de que un Ajuste mutable
        // cambie por dentro. Por eso los ajustes de abajo no tienen setters.
        if (ajustes == null) {
            this.ajustes = new Ajuste[0];
        } else {
            this.ajustes = new Ajuste[ajustes.length];
            for (int i = 0; i < ajustes.length; i++) {
                this.ajustes[i] = ajustes[i];
            }
        }
    }

    public long cobrar(Estancia estancia) {
        long monto = politica.calcular(estancia);
        for (int i = 0; i < ajustes.length; i++) {
            monto = ajustes[i].aplicar(monto, estancia);
        }
        return monto;
    }
}
