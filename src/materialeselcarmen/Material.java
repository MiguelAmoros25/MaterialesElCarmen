package materialeselcarmen;

/**
 * TDA Material: representa un articulo dentro del inventario de Materiales el Carmen.
 * Aplica encapsulamiento estricto con atributos privados y validacion en setters.
 */
public class Material {
    private String codigo;
    private String nombre;
    private String categoria;
    private double precio;
    private int stock;
    private String ubicacion;

    public static final int UMBRAL_STOCK_BAJO = 5;

    public Material(String codigo, String nombre, String categoria, double precio, int stock, String ubicacion) {
        setCodigo(codigo);
        setNombre(nombre);
        setCategoria(categoria);
        setPrecio(precio);
        setStock(stock);
        setUbicacion(ubicacion);
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El codigo no puede estar vacio.");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede estar vacio.");
        }
        this.nombre = nombre.trim();
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        if (categoria == null || categoria.trim().isEmpty()) {
            throw new IllegalArgumentException("La categoria no puede estar vacia.");
        }
        this.categoria = categoria.trim();
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        if (precio <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a 0.");
        }
        this.precio = precio;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo.");
        }
        this.stock = stock;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        if (ubicacion == null || ubicacion.trim().isEmpty()) {
            throw new IllegalArgumentException("La ubicacion no puede estar vacia.");
        }
        this.ubicacion = ubicacion.trim();
    }

    public boolean esStockBajo() {
        return this.stock <= UMBRAL_STOCK_BAJO;
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre + " ($" + String.format("%.2f", precio) + ", Stock: " + stock + ")";
    }
}