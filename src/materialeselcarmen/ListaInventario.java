package materialeselcarmen;

/**
 * Estructura lineal: Lista Simplemente Enlazada.
 * Almacena el catalogo de materiales con insercion, consulta, modificacion y eliminacion.
 */
public class ListaInventario {

    private static class Nodo {
        Material dato;
        Nodo siguiente;

        Nodo(Material dato) {
            this.dato = dato;
            this.siguiente = null;
        }
    }

    private Nodo cabeza;
    private int tamano;

    public ListaInventario() {
        this.cabeza = null;
        this.tamano = 0;
    }

    public boolean estaVacia() {
        return cabeza == null;
    }

    public int getTamano() {
        return tamano;
    }

    public boolean existeCodigo(String codigo) {
        return buscarPorCodigo(codigo) != null;
    }

    /**
     * Inserta un material al final de la lista si su codigo no esta duplicado.
     */
    public boolean insertar(Material material) {
        if (material == null || existeCodigo(material.getCodigo())) {
            return false;
        }
        Nodo nuevo = new Nodo(material);
        if (cabeza == null) {
            cabeza = nuevo;
        } else {
            Nodo actual = cabeza;
            while (actual.siguiente != null) {
                actual = actual.siguiente;
            }
            actual.siguiente = nuevo;
        }
        tamano++;
        return true;
    }

    /**
     * Recorre la lista enlazada para localizar un material por su codigo exacto.
     */
    public Material buscarPorCodigo(String codigo) {
        if (codigo == null) {
            return null;
        }
        String buscado = codigo.trim().toUpperCase();
        Nodo actual = cabeza;
        while (actual != null) {
            if (actual.dato.getCodigo().equalsIgnoreCase(buscado)) {
                return actual.dato;
            }
            actual = actual.siguiente;
        }
        return null;
    }

    /**
     * Modifica los datos de un material existente localizado por su codigo.
     */
    public boolean modificar(String codigo, String nombre, String categoria, double precio, int stock, String ubicacion) {
        Material encontrado = buscarPorCodigo(codigo);
        if (encontrado == null) {
            return false;
        }
        encontrado.setNombre(nombre);
        encontrado.setCategoria(categoria);
        encontrado.setPrecio(precio);
        encontrado.setStock(stock);
        encontrado.setUbicacion(ubicacion);
        return true;
    }

    /**
     * Elimina el nodo correspondiente al codigo indicado.
     */
    public boolean eliminar(String codigo) {
        if (estaVacia() || codigo == null) {
            return false;
        }
        String buscado = codigo.trim().toUpperCase();

        if (cabeza.dato.getCodigo().equalsIgnoreCase(buscado)) {
            cabeza = cabeza.siguiente;
            tamano--;
            return true;
        }

        Nodo anterior = cabeza;
        Nodo actual = cabeza.siguiente;
        while (actual != null) {
            if (actual.dato.getCodigo().equalsIgnoreCase(buscado)) {
                anterior.siguiente = actual.siguiente;
                tamano--;
                return true;
            }
            anterior = actual;
            actual = actual.siguiente;
        }
        return false;
    }

    /**
     * Convierte la lista enlazada en un arreglo para aplicar algoritmos de ordenamiento y busqueda.
     */
    public Material[] aArreglo() {
        Material[] arreglo = new Material[tamano];
        Nodo actual = cabeza;
        int i = 0;
        while (actual != null) {
            arreglo[i++] = actual.dato;
            actual = actual.siguiente;
        }
        return arreglo;
    }

    /**
     * Reconstruye los enlaces de la lista respetando el orden de un arreglo ordenado.
     */
    public void cargarDesdeArreglo(Material[] arreglo) {
        cabeza = null;
        tamano = 0;
        for (Material m : arreglo) {
            insertar(m);
        }
    }
}