package materialeselcarmen;

/**
 * Estructura lineal: Cola Dinamica (FIFO) implementada con nodos y punteros inicio/fin.
 * Administra los pedidos de clientes en mostrador por estricto orden de llegada.
 */
public class ColaPedidos {

    private static class NodoCola {
        Pedido dato;
        NodoCola siguiente;

        NodoCola(Pedido dato) {
            this.dato = dato;
            this.siguiente = null;
        }
    }

    private NodoCola inicio;
    private NodoCola fin;
    private int tamano;

    public ColaPedidos() {
        this.inicio = null;
        this.fin = null;
        this.tamano = 0;
    }

    public boolean estaVacia() {
        return inicio == null;
    }

    public int getTamano() {
        return tamano;
    }

    /**
     * Inserta un pedido al final de la cola.
     */
    public void encolar(Pedido pedido) {
        NodoCola nuevo = new NodoCola(pedido);
        if (estaVacia()) {
            inicio = nuevo;
            fin = nuevo;
        } else {
            fin.siguiente = nuevo;
            fin = nuevo;
        }
        tamano++;
    }

    /**
     * Extrae y retorna el primer pedido en la cola (FIFO).
     */
    public Pedido desencolar() {
        if (estaVacia()) {
            return null;
        }
        Pedido atendido = inicio.dato;
        inicio = inicio.siguiente;
        if (inicio == null) {
            fin = null;
        }
        tamano--;
        return atendido;
    }

    /**
     * Consulta el pedido al frente sin extraerlo.
     */
    public Pedido verInicio() {
        return estaVacia() ? null : inicio.dato;
    }

    /**
     * Devuelve los pedidos actuales en orden de atencion para mostrarlos en tabla.
     */
    public Pedido[] aArreglo() {
        Pedido[] arreglo = new Pedido[tamano];
        NodoCola actual = inicio;
        int i = 0;
        while (actual != null) {
            arreglo[i++] = actual.dato;
            actual = actual.siguiente;
        }
        return arreglo;
    }
}