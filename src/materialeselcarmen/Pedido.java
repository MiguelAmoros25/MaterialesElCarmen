package materialeselcarmen;

/**
 * TDA Pedido: representa una solicitud de cliente en espera de atencion en mostrador.
 */
public class Pedido {
    private int folio;
    private String cliente;
    private String codigoMaterial;
    private String nombreMaterial;
    private int cantidad;

    public Pedido(int folio, String cliente, String codigoMaterial, String nombreMaterial, int cantidad) {
        if (cliente == null || cliente.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }
        this.folio = folio;
        this.cliente = cliente.trim();
        this.codigoMaterial = codigoMaterial.trim().toUpperCase();
        this.nombreMaterial = nombreMaterial.trim();
        this.cantidad = cantidad;
    }

    public int getFolio() {
        return folio;
    }

    public String getCliente() {
        return cliente;
    }

    public String getCodigoMaterial() {
        return codigoMaterial;
    }

    public String getNombreMaterial() {
        return nombreMaterial;
    }

    public int getCantidad() {
        return cantidad;
    }

    @Override
    public String toString() {
        return "Folio #" + folio + " | Cliente: " + cliente + " | " + codigoMaterial + " x" + cantidad;
    }
}