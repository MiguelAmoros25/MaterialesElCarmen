package materialeselcarmen;

/**
 * Algoritmos de ordenamiento y busqueda implementados para el inventario.
 * Incluye QuickSort (por codigo y por precio), Busqueda Binaria y Busqueda Secuencial.
 */
public class Algoritmos {

    /**
     * Ordena un arreglo de materiales alfabeticamente por codigo usando QuickSort.
     */
    public static void quickSortPorCodigo(Material[] arr, int inicio, int fin) {
        if (inicio < fin) {
            int pivote = particionarPorCodigo(arr, inicio, fin);
            quickSortPorCodigo(arr, inicio, pivote - 1);
            quickSortPorCodigo(arr, pivote + 1, fin);
        }
    }

    private static int particionarPorCodigo(Material[] arr, int inicio, int fin) {
        String valorPivote = arr[fin].getCodigo();
        int i = inicio - 1;
        for (int j = inicio; j < fin; j++) {
            if (arr[j].getCodigo().compareToIgnoreCase(valorPivote) <= 0) {
                i++;
                intercambiar(arr, i, j);
            }
        }
        intercambiar(arr, i + 1, fin);
        return i + 1;
    }

    /**
     * Ordena un arreglo de materiales de menor a mayor precio usando QuickSort.
     */
    public static void quickSortPorPrecio(Material[] arr, int inicio, int fin) {
        if (inicio < fin) {
            int pivote = particionarPorPrecio(arr, inicio, fin);
            quickSortPorPrecio(arr, inicio, pivote - 1);
            quickSortPorPrecio(arr, pivote + 1, fin);
        }
    }

    private static int particionarPorPrecio(Material[] arr, int inicio, int fin) {
        double valorPivote = arr[fin].getPrecio();
        int i = inicio - 1;
        for (int j = inicio; j < fin; j++) {
            if (arr[j].getPrecio() <= valorPivote) {
                i++;
                intercambiar(arr, i, j);
            }
        }
        intercambiar(arr, i + 1, fin);
        return i + 1;
    }

    private static void intercambiar(Material[] arr, int i, int j) {
        Material temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    /**
     * Busqueda Binaria por codigo exacto.
     * Requiere que el arreglo este previamente ordenado por codigo.
     * Retorna el indice encontrado o -1 si no existe.
     */
    public static int busquedaBinariaPorCodigo(Material[] arrOrdenado, String codigoBuscado) {
        int inicio = 0;
        int fin = arrOrdenado.length - 1;
        String clave = codigoBuscado.trim().toUpperCase();

        while (inicio <= fin) {
            int medio = inicio + (fin - inicio) / 2;
            int comparacion = arrOrdenado[medio].getCodigo().compareToIgnoreCase(clave);

            if (comparacion == 0) {
                return medio;
            } else if (comparacion < 0) {
                inicio = medio + 1;
            } else {
                fin = medio - 1;
            }
        }
        return -1;
    }

    /**
     * Busqueda Secuencial por coincidencia parcial en nombre o categoria.
     * No requiere orden previo y permite consultas flexibles en mostrador.
     */
    public static Material[] busquedaSecuencialPorNombre(Material[] arr, String texto) {
        String criterio = texto.trim().toLowerCase();
        int coincidencias = 0;

        for (Material m : arr) {
            if (m.getNombre().toLowerCase().contains(criterio)
                    || m.getCategoria().toLowerCase().contains(criterio)) {
                coincidencias++;
            }
        }

        Material[] resultado = new Material[coincidencias];
        int idx = 0;
        for (Material m : arr) {
            if (m.getNombre().toLowerCase().contains(criterio)
                    || m.getCategoria().toLowerCase().contains(criterio)) {
                resultado[idx++] = m;
            }
        }
        return resultado;
    }
}