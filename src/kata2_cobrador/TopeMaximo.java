package kata2_cobrador;

/**
 * Si el monto pasa del maximo, lo baja al maximo.
 *
 * Corregida despues de la revision igual que DescuentoPorcentual.
 * Ver REVISION.md, fila A1. La version anterior convertia un
 * TopeMaximo(-500) en TopeMaximo(0), o sea en "todo sale gratis".
 */
public class TopeMaximo implements Ajuste {

    private long maximoCentavos;
    private boolean valido;

    public TopeMaximo(long maximoCentavos) {
        this.valido = maximoCentavos >= 0;
        this.maximoCentavos = maximoCentavos;
    }

    public boolean esValido() {
        return valido;
    }

    public long aplicar(long montoCentavos, Estancia estancia) {
        // Se falla del lado que hace ruido: un tope invalido no recorta nada
        // (se cobra completo) en vez de recortar a 0 (todo gratis).
        if (!valido) {
            return montoCentavos < 0 ? 0 : montoCentavos;
        }
        if (montoCentavos < 0) {
            return 0;
        }
        if (montoCentavos > maximoCentavos) {
            return maximoCentavos;
        }
        // Caso limite 7: si el tope es mas alto que el monto, no toca nada.
        return montoCentavos;
    }
}
