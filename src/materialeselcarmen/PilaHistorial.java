package materialeselcarmen;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Estructura lineal: Pila Dinamica (LIFO) implementada con nodos.
 * Registra los movimientos recientes del sistema (ultimo movimiento en la cima).
 */
public class PilaHistorial {

    private static class NodoPila {
        String registro;
        NodoPila siguiente;

        NodoPila(String registro) {
            this.registro = registro;
            this.siguiente = null;
        }
    }

    private NodoPila cima;
    private int tamano;
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    public PilaHistorial() {
        this.cima = null;
        this.tamano = 0;
    }

    public boolean estaVacia() {
        return cima == null;
    }

    public int getTamano() {
        return tamano;
    }

    /**
     * Inserta un nuevo movimiento en la cima de la pila (push).
     */
    public void apilar(String descripcion) {
        String hora = LocalDateTime.now().format(FORMATO_HORA);
        NodoPila nuevo = new NodoPila("[" + hora + "] " + descripcion);
        nuevo.siguiente = cima;
        cima = nuevo;
        tamano++;
    }

    /**
     * Extrae y retorna el movimiento mas reciente de la cima (pop).
     */
    public String desapilar() {
        if (estaVacia()) {
            return null;
        }
        String ultimo = cima.registro;
        cima = cima.siguiente;
        tamano--;
        return ultimo;
    }

    /**
     * Consulta la cima de la pila sin eliminar el nodo (peek).
     */
    public String verCima() {
        return estaVacia() ? null : cima.registro;
    }

    /**
     * Devuelve los registros desde la cima hasta la base para mostrarlos en interfaz.
     */
    public String[] aArreglo() {
        String[] arreglo = new String[tamano];
        NodoPila actual = cima;
        int i = 0;
        while (actual != null) {
            arreglo[i++] = actual.registro;
            actual = actual.siguiente;
        }
        return arreglo;
    }
}