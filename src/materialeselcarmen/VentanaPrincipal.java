package materialeselcarmen;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/**
 * Interfaz grafica principal en Java Swing para Materiales el Carmen.
 * Integra Inventario (Lista), Pedidos en Mostrador (Cola FIFO) e Historial (Pila LIFO).
 */
public class VentanaPrincipal extends JFrame {

    private final ListaInventario inventario = new ListaInventario();
    private final ColaPedidos colaPedidos = new ColaPedidos();
    private final PilaHistorial historial = new PilaHistorial();
    private int siguienteFolio = 1;

    // Componentes de Inventario
    private JTextField txtCodigo, txtNombre, txtPrecio, txtStock, txtUbicacion, txtBuscar;
    private JComboBox<String> cmbCategoria;
    private JTable tablaInventario;
    private DefaultTableModel modeloInventario;
    private JLabel lblEstadoInventario;

    // Componentes de Pedidos (Cola)
    private JTextField txtCliente, txtCodigoPedido, txtCantidadPedido;
    private JTable tablaPedidos;
    private DefaultTableModel modeloPedidos;
    private JLabel lblEstadoPedidos;

    // Componentes de Historial (Pila)
    private JTable tablaHistorial;
    private DefaultTableModel modeloHistorial;
    private JLabel lblEstadoHistorial;

    public VentanaPrincipal() {
        setTitle("Materiales el Carmen - Sistema Agil de Inventario y Localizacion");
        setSize(980, 640);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane pestanas = new JTabbedPane();
        pestanas.addTab("Inventario (Lista)", crearPanelInventario());
        pestanas.addTab("Pedidos en Mostrador (Cola)", crearPanelPedidos());
        pestanas.addTab("Historial de Movimientos (Pila)", crearPanelHistorial());

        add(pestanas, BorderLayout.CENTER);

        cargarDatosIniciales();
        actualizarTablaInventario(inventario.aArreglo());
        actualizarTablaPedidos();
        actualizarTablaHistorial();
    }

    private JPanel crearPanelInventario() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panel superior: formulario + botones CRUD + busqueda/ordenamiento
        JPanel panelSuperior = new JPanel();
        panelSuperior.setLayout(new BoxLayout(panelSuperior, BoxLayout.Y_AXIS));

        JPanel panelForm = new JPanel(new GridLayout(3, 4, 8, 6));
        panelForm.setBorder(BorderFactory.createTitledBorder("Datos del Material"));

        txtCodigo = new JTextField();
        txtNombre = new JTextField();
        cmbCategoria = new JComboBox<>(new String[]{
                "Obra Negra", "Acero", "Acabados", "Plomeria", "Herramienta"
        });
        txtUbicacion = new JTextField();
        txtPrecio = new JTextField();
        txtStock = new JTextField();

        panelForm.add(new JLabel("Codigo:"));
        panelForm.add(txtCodigo);
        panelForm.add(new JLabel("Nombre:"));
        panelForm.add(txtNombre);

        panelForm.add(new JLabel("Categoria:"));
        panelForm.add(cmbCategoria);
        panelForm.add(new JLabel("Ubicacion:"));
        panelForm.add(txtUbicacion);

        panelForm.add(new JLabel("Precio ($ MXN):"));
        panelForm.add(txtPrecio);
        panelForm.add(new JLabel("Stock:"));
        panelForm.add(txtStock);

        JPanel panelBotonesCrud = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        JButton btnRegistrar = new JButton("Registrar");
        JButton btnModificar = new JButton("Modificar");
        JButton btnEliminar = new JButton("Eliminar");
        JButton btnLimpiar = new JButton("Limpiar Campos");

        btnRegistrar.addActionListener(e -> registrarMaterial());
        btnModificar.addActionListener(e -> modificarMaterial());
        btnEliminar.addActionListener(e -> eliminarMaterial());
        btnLimpiar.addActionListener(e -> limpiarCamposInventario());

        panelBotonesCrud.add(btnRegistrar);
        panelBotonesCrud.add(btnModificar);
        panelBotonesCrud.add(btnEliminar);
        panelBotonesCrud.add(btnLimpiar);

        JPanel panelAlgoritmos = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        panelAlgoritmos.setBorder(BorderFactory.createTitledBorder("Busqueda y Ordenamiento"));

        txtBuscar = new JTextField(14);
        JButton btnBusquedaBinaria = new JButton("Binaria (Codigo)");
        JButton btnBusquedaSecuencial = new JButton("Secuencial (Nombre)");
        JButton btnMostrarTodos = new JButton("Mostrar Todos");
        JButton btnOrdenarCodigo = new JButton("QuickSort Codigo");
        JButton btnOrdenarPrecio = new JButton("QuickSort Precio");

        btnBusquedaBinaria.addActionListener(e -> buscarPorCodigoBinaria());
        btnBusquedaSecuencial.addActionListener(e -> buscarPorNombreSecuencial());
        btnMostrarTodos.addActionListener(e -> {
            txtBuscar.setText("");
            actualizarTablaInventario(inventario.aArreglo());
        });
        btnOrdenarCodigo.addActionListener(e -> ordenarInventarioPorCodigo());
        btnOrdenarPrecio.addActionListener(e -> ordenarInventarioPorPrecio());

        panelAlgoritmos.add(new JLabel("Criterio:"));
        panelAlgoritmos.add(txtBuscar);
        panelAlgoritmos.add(btnBusquedaBinaria);
        panelAlgoritmos.add(btnBusquedaSecuencial);
        panelAlgoritmos.add(btnMostrarTodos);
        panelAlgoritmos.add(btnOrdenarCodigo);
        panelAlgoritmos.add(btnOrdenarPrecio);

        panelSuperior.add(panelForm);
        panelSuperior.add(panelBotonesCrud);
        panelSuperior.add(panelAlgoritmos);

        // Tabla de inventario
        String[] columnas = {"Codigo", "Nombre", "Categoria", "Precio ($)", "Stock", "Ubicacion", "Estado"};
        modeloInventario = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaInventario = new JTable(modeloInventario);
        tablaInventario.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaInventario.setRowHeight(24);

        // Resaltado visual para alerta de stock bajo
        tablaInventario.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(SwingConstants.CENTER);
                if (!isSelected) {
                    if ("STOCK BAJO".equals(value)) {
                        c.setBackground(new Color(255, 220, 220));
                        c.setForeground(new Color(165, 0, 0));
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                    } else {
                        c.setBackground(new Color(225, 245, 225));
                        c.setForeground(new Color(0, 110, 0));
                        c.setFont(c.getFont().deriveFont(Font.PLAIN));
                    }
                }
                return c;
            }
        });

        // Al seleccionar una fila, cargar sus datos en el formulario
        tablaInventario.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaInventario.getSelectedRow() != -1) {
                String codigo = modeloInventario.getValueAt(tablaInventario.getSelectedRow(), 0).toString();
                Material m = inventario.buscarPorCodigo(codigo);
                if (m != null) {
                    txtCodigo.setText(m.getCodigo());
                    txtNombre.setText(m.getNombre());
                    cmbCategoria.setSelectedItem(m.getCategoria());
                    txtPrecio.setText(String.valueOf(m.getPrecio()));
                    txtStock.setText(String.valueOf(m.getStock()));
                    txtUbicacion.setText(m.getUbicacion());
                }
            }
        });

        lblEstadoInventario = new JLabel("Listo.");

        panel.add(panelSuperior, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaInventario), BorderLayout.CENTER);
        panel.add(lblEstadoInventario, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearPanelPedidos() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelSuperior = new JPanel();
        panelSuperior.setLayout(new BoxLayout(panelSuperior, BoxLayout.Y_AXIS));

        JPanel panelForm = new JPanel(new GridLayout(1, 6, 8, 6));
        panelForm.setBorder(BorderFactory.createTitledBorder("Nuevo Pedido en Mostrador (Cola FIFO)"));

        txtCliente = new JTextField();
        txtCodigoPedido = new JTextField();
        txtCantidadPedido = new JTextField();

        panelForm.add(new JLabel("Cliente:"));
        panelForm.add(txtCliente);
        panelForm.add(new JLabel("Codigo Material:"));
        panelForm.add(txtCodigoPedido);
        panelForm.add(new JLabel("Cantidad:"));
        panelForm.add(txtCantidadPedido);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        JButton btnEncolar = new JButton("Encolar Pedido");
        JButton btnAtender = new JButton("Atender Siguiente (Desencolar)");
        JButton btnVerFrente = new JButton("Ver Frente (Peek)");

        btnEncolar.addActionListener(e -> encolarPedido());
        btnAtender.addActionListener(e -> atenderSiguientePedido());
        btnVerFrente.addActionListener(e -> verFrenteCola());

        panelBotones.add(btnEncolar);
        panelBotones.add(btnAtender);
        panelBotones.add(btnVerFrente);

        panelSuperior.add(panelForm);
        panelSuperior.add(panelBotones);

        String[] columnas = {"Folio", "Cliente", "Codigo Material", "Nombre Material", "Cantidad"};
        modeloPedidos = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaPedidos = new JTable(modeloPedidos);
        tablaPedidos.setRowHeight(24);

        lblEstadoPedidos = new JLabel("Pedidos en espera: 0");

        panel.add(panelSuperior, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaPedidos), BorderLayout.CENTER);
        panel.add(lblEstadoPedidos, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel crearPanelHistorial() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        panelBotones.setBorder(BorderFactory.createTitledBorder("Operaciones de Pila (LIFO)"));

        JButton btnVerCima = new JButton("Ver Ultimo Movimiento (Cima / Peek)");
        JButton btnDesapilar = new JButton("Desapilar Ultimo Registro (Pop)");

        btnVerCima.addActionListener(e -> verCimaHistorial());
        btnDesapilar.addActionListener(e -> desapilarHistorial());

        panelBotones.add(btnVerCima);
        panelBotones.add(btnDesapilar);

        String[] columnas = {"Posicion", "Descripcion del Movimiento"};
        modeloHistorial = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tablaHistorial = new JTable(modeloHistorial);
        tablaHistorial.setRowHeight(24);
        tablaHistorial.getColumnModel().getColumn(0).setMaxWidth(90);

        lblEstadoHistorial = new JLabel("Registros en pila: 0");

        panel.add(panelBotones, BorderLayout.NORTH);
        panel.add(new JScrollPane(tablaHistorial), BorderLayout.CENTER);
        panel.add(lblEstadoHistorial, BorderLayout.SOUTH);

        return panel;
    }

    // ==================== LOGICA DE INVENTARIO ====================

    private void registrarMaterial() {
        try {
            String codigo = txtCodigo.getText().trim().toUpperCase();
            String nombre = txtNombre.getText().trim();
            String categoria = (String) cmbCategoria.getSelectedItem();
            String ubicacion = txtUbicacion.getText().trim();
            String textoPrecio = txtPrecio.getText().trim();
            String textoStock = txtStock.getText().trim();

            if (codigo.isEmpty() || nombre.isEmpty() || ubicacion.isEmpty()
                    || textoPrecio.isEmpty() || textoStock.isEmpty()) {
                mostrarError("Todos los campos del formulario son obligatorios.");
                return;
            }

            if (inventario.existeCodigo(codigo)) {
                mostrarError("Operacion rechazada: ya existe un material con el codigo " + codigo + ".");
                return;
            }

            double precio = Double.parseDouble(textoPrecio);
            int stock = Integer.parseInt(textoStock);

            Material nuevo = new Material(codigo, nombre, categoria, precio, stock, ubicacion);
            inventario.insertar(nuevo);
            historial.apilar("ALTA: " + nuevo.getCodigo() + " - " + nuevo.getNombre() + " (Stock: " + stock + ")");

            actualizarTablaInventario(inventario.aArreglo());
            actualizarTablaHistorial();
            limpiarCamposInventario();
            JOptionPane.showMessageDialog(this, "Material registrado correctamente.", "Registro Exitoso", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            mostrarError("Datos incorrectos: el precio debe ser numerico y el stock un numero entero.");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void modificarMaterial() {
        try {
            String codigo = txtCodigo.getText().trim().toUpperCase();
            String nombre = txtNombre.getText().trim();
            String categoria = (String) cmbCategoria.getSelectedItem();
            String ubicacion = txtUbicacion.getText().trim();
            String textoPrecio = txtPrecio.getText().trim();
            String textoStock = txtStock.getText().trim();

            if (codigo.isEmpty() || nombre.isEmpty() || ubicacion.isEmpty()
                    || textoPrecio.isEmpty() || textoStock.isEmpty()) {
                mostrarError("Completa todos los campos para modificar el registro.");
                return;
            }

            if (!inventario.existeCodigo(codigo)) {
                mostrarError("No se encontro ningun material con el codigo " + codigo + ".");
                return;
            }

            double precio = Double.parseDouble(textoPrecio);
            int stock = Integer.parseInt(textoStock);

            inventario.modificar(codigo, nombre, categoria, precio, stock, ubicacion);
            historial.apilar("MODIFICACION: " + codigo + " -> Precio: $" + String.format("%.2f", precio) + ", Stock: " + stock);

            actualizarTablaInventario(inventario.aArreglo());
            actualizarTablaHistorial();
            JOptionPane.showMessageDialog(this, "Material actualizado correctamente.", "Actualizacion", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            mostrarError("Datos incorrectos: verifica que precio y stock sean valores numericos validos.");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void eliminarMaterial() {
        String codigo = txtCodigo.getText().trim().toUpperCase();
        if (codigo.isEmpty()) {
            mostrarError("Selecciona un material en la tabla o ingresa el codigo a eliminar.");
            return;
        }
        Material encontrado = inventario.buscarPorCodigo(codigo);
        if (encontrado == null) {
            mostrarError("Operacion no permitida: no existe un material con el codigo " + codigo + ".");
            return;
        }

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "Deseas eliminar " + encontrado.getCodigo() + " - " + encontrado.getNombre() + "?",
                "Confirmar Eliminacion",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacion == JOptionPane.YES_OPTION) {
            inventario.eliminar(codigo);
            historial.apilar("BAJA: " + encontrado.getCodigo() + " - " + encontrado.getNombre());
            actualizarTablaInventario(inventario.aArreglo());
            actualizarTablaHistorial();
            limpiarCamposInventario();
            JOptionPane.showMessageDialog(this, "Material eliminado del inventario.", "Eliminacion", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void ordenarInventarioPorCodigo() {
        if (inventario.getTamano() < 2) {
            mostrarError("Se necesitan al menos 2 materiales para ordenar.");
            return;
        }
        Material[] arr = inventario.aArreglo();
        Algoritmos.quickSortPorCodigo(arr, 0, arr.length - 1);
        inventario.cargarDesdeArreglo(arr);
        historial.apilar("ORDENAMIENTO: QuickSort ascendente por codigo.");
        actualizarTablaInventario(arr);
        actualizarTablaHistorial();
        JOptionPane.showMessageDialog(this, "Inventario ordenado por codigo mediante QuickSort.", "Ordenamiento", JOptionPane.INFORMATION_MESSAGE);
    }

    private void ordenarInventarioPorPrecio() {
        if (inventario.getTamano() < 2) {
            mostrarError("Se necesitan al menos 2 materiales para ordenar.");
            return;
        }
        Material[] arr = inventario.aArreglo();
        Algoritmos.quickSortPorPrecio(arr, 0, arr.length - 1);
        inventario.cargarDesdeArreglo(arr);
        historial.apilar("ORDENAMIENTO: QuickSort ascendente por precio.");
        actualizarTablaInventario(arr);
        actualizarTablaHistorial();
        JOptionPane.showMessageDialog(this, "Inventario ordenado por precio mediante QuickSort.", "Ordenamiento", JOptionPane.INFORMATION_MESSAGE);
    }

    private void buscarPorCodigoBinaria() {
        String codigo = txtBuscar.getText().trim().toUpperCase();
        if (codigo.isEmpty()) {
            mostrarError("Ingresa un codigo en el campo de busqueda.");
            return;
        }
        if (inventario.estaVacia()) {
            mostrarError("El inventario esta vacio.");
            return;
        }

        // La busqueda binaria requiere los datos ordenados por codigo
        Material[] arr = inventario.aArreglo();
        Algoritmos.quickSortPorCodigo(arr, 0, arr.length - 1);
        inventario.cargarDesdeArreglo(arr);
        actualizarTablaInventario(arr);

        int indice = Algoritmos.busquedaBinariaPorCodigo(arr, codigo);
        if (indice == -1) {
            historial.apilar("BUSQUEDA BINARIA: codigo " + codigo + " no encontrado.");
            actualizarTablaHistorial();
            mostrarError("No se encontro el material con codigo: " + codigo);
        } else {
            Material m = arr[indice];
            tablaInventario.setRowSelectionInterval(indice, indice);
            tablaInventario.scrollRectToVisible(tablaInventario.getCellRect(indice, 0, true));
            historial.apilar("BUSQUEDA BINARIA: encontrado " + m.getCodigo() + " en " + m.getUbicacion());
            actualizarTablaHistorial();
            JOptionPane.showMessageDialog(
                    this,
                    "Material localizado:\n"
                            + "Codigo: " + m.getCodigo() + "\n"
                            + "Nombre: " + m.getNombre() + "\n"
                            + "Ubicacion: " + m.getUbicacion() + "\n"
                            + "Stock actual: " + m.getStock() + "\n"
                            + "Precio: $" + String.format("%.2f", m.getPrecio()),
                    "Resultado Busqueda Binaria",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    private void buscarPorNombreSecuencial() {
        String criterio = txtBuscar.getText().trim();
        if (criterio.isEmpty()) {
            mostrarError("Ingresa un nombre o categoria para la busqueda secuencial.");
            return;
        }
        Material[] resultados = Algoritmos.busquedaSecuencialPorNombre(inventario.aArreglo(), criterio);
        if (resultados.length == 0) {
            mostrarError("No hubo coincidencias para \"" + criterio + "\".");
        } else {
            actualizarTablaInventario(resultados);
            historial.apilar("BUSQUEDA SECUENCIAL: \"" + criterio + "\" (" + resultados.length + " coincidencias).");
            actualizarTablaHistorial();
        }
    }

    // ==================== LOGICA DE COLA (PEDIDOS) ====================

    private void encolarPedido() {
        try {
            String cliente = txtCliente.getText().trim();
            String codigo = txtCodigoPedido.getText().trim().toUpperCase();
            String textoCantidad = txtCantidadPedido.getText().trim();

            if (cliente.isEmpty() || codigo.isEmpty() || textoCantidad.isEmpty()) {
                mostrarError("Completa cliente, codigo del material y cantidad.");
                return;
            }

            int cantidad = Integer.parseInt(textoCantidad);
            if (cantidad <= 0) {
                mostrarError("La cantidad solicitada debe ser mayor a 0.");
                return;
            }

            Material m = inventario.buscarPorCodigo(codigo);
            if (m == null) {
                mostrarError("El codigo " + codigo + " no existe en el inventario.");
                return;
            }

            if (m.getStock() < cantidad) {
                mostrarError("Stock insuficiente. Disponible para " + m.getNombre() + ": " + m.getStock());
                return;
            }

            Pedido nuevo = new Pedido(siguienteFolio++, cliente, m.getCodigo(), m.getNombre(), cantidad);
            colaPedidos.encolar(nuevo);
            historial.apilar("ENCOLAR PEDIDO: " + nuevo);

            txtCliente.setText("");
            txtCodigoPedido.setText("");
            txtCantidadPedido.setText("");
            actualizarTablaPedidos();
            actualizarTablaHistorial();
            JOptionPane.showMessageDialog(this, "Pedido encolado correctamente (" + nuevo + ").", "Cola FIFO", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            mostrarError("La cantidad debe ser un numero entero valido.");
        } catch (IllegalArgumentException ex) {
            mostrarError(ex.getMessage());
        }
    }

    private void atenderSiguientePedido() {
        if (colaPedidos.estaVacia()) {
            mostrarError("Operacion no permitida: la cola de pedidos esta vacia.");
            return;
        }

        Pedido frente = colaPedidos.verInicio();
        Material m = inventario.buscarPorCodigo(frente.getCodigoMaterial());

        if (m == null) {
            colaPedidos.desencolar();
            actualizarTablaPedidos();
            mostrarError("El material del Folio #" + frente.getFolio() + " fue eliminado. Pedido descartado.");
            return;
        }

        if (m.getStock() < frente.getCantidad()) {
            mostrarError("No se puede surtir el Folio #" + frente.getFolio()
                    + ". Stock insuficiente (disponible: " + m.getStock() + "). Reabastece el material primero.");
            return;
        }

        Pedido atendido = colaPedidos.desencolar();
        m.setStock(m.getStock() - atendido.getCantidad());
        historial.apilar("PEDIDO ATENDIDO: " + atendido + " -> Stock restante: " + m.getStock());

        actualizarTablaPedidos();
        actualizarTablaInventario(inventario.aArreglo());
        actualizarTablaHistorial();

        String avisoStock = m.esStockBajo() ? "\nALERTA: El material quedo con STOCK BAJO (" + m.getStock() + ")." : "";
        JOptionPane.showMessageDialog(
                this,
                "Pedido surtido (FIFO):\n" + atendido + avisoStock,
                "Pedido Atendido",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private void verFrenteCola() {
        if (colaPedidos.estaVacia()) {
            mostrarError("La cola de pedidos esta vacia.");
            return;
        }
        JOptionPane.showMessageDialog(this, "Siguiente pedido en turno:\n" + colaPedidos.verInicio(), "Frente de Cola (Peek)", JOptionPane.INFORMATION_MESSAGE);
    }

    // ==================== LOGICA DE PILA (HISTORIAL) ====================

    private void verCimaHistorial() {
        if (historial.estaVacia()) {
            mostrarError("La pila de historial esta vacia.");
            return;
        }
        JOptionPane.showMessageDialog(this, "Ultimo movimiento registrado:\n" + historial.verCima(), "Cima de Pila (Peek)", JOptionPane.INFORMATION_MESSAGE);
    }

    private void desapilarHistorial() {
        if (historial.estaVacia()) {
            mostrarError("Operacion no permitida: la pila de historial esta vacia.");
            return;
        }
        String eliminado = historial.desapilar();
        actualizarTablaHistorial();
        JOptionPane.showMessageDialog(this, "Registro retirado de la cima:\n" + eliminado, "Desapilar (Pop)", JOptionPane.INFORMATION_MESSAGE);
    }

    // ==================== UTILIDADES DE INTERFAZ ====================

    private void actualizarTablaInventario(Material[] datos) {
        modeloInventario.setRowCount(0);
        int alertas = 0;
        for (Material m : datos) {
            String estado = m.esStockBajo() ? "STOCK BAJO" : "OK";
            if (m.esStockBajo()) {
                alertas++;
            }
            modeloInventario.addRow(new Object[]{
                    m.getCodigo(),
                    m.getNombre(),
                    m.getCategoria(),
                    String.format("%.2f", m.getPrecio()),
                    m.getStock(),
                    m.getUbicacion(),
                    estado
            });
        }
        lblEstadoInventario.setText("Total mostrados: " + datos.length
                + " | Total en lista: " + inventario.getTamano()
                + " | Alertas de stock bajo (<= " + Material.UMBRAL_STOCK_BAJO + "): " + alertas);
    }

    private void actualizarTablaPedidos() {
        modeloPedidos.setRowCount(0);
        for (Pedido p : colaPedidos.aArreglo()) {
            modeloPedidos.addRow(new Object[]{
                    "#" + p.getFolio(),
                    p.getCliente(),
                    p.getCodigoMaterial(),
                    p.getNombreMaterial(),
                    p.getCantidad()
            });
        }
        lblEstadoPedidos.setText("Pedidos en espera (FIFO): " + colaPedidos.getTamano());
    }

    private void actualizarTablaHistorial() {
        modeloHistorial.setRowCount(0);
        String[] registros = historial.aArreglo();
        for (int i = 0; i < registros.length; i++) {
            String pos = (i == 0) ? "CIMA" : String.valueOf(i + 1);
            modeloHistorial.addRow(new Object[]{pos, registros[i]});
        }
        lblEstadoHistorial.setText("Movimientos en pila (LIFO): " + historial.getTamano());
    }

    private void limpiarCamposInventario() {
        txtCodigo.setText("");
        txtNombre.setText("");
        cmbCategoria.setSelectedIndex(0);
        txtPrecio.setText("");
        txtStock.setText("");
        txtUbicacion.setText("");
        tablaInventario.clearSelection();
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Validacion del Sistema", JOptionPane.WARNING_MESSAGE);
    }

    private void cargarDatosIniciales() {
        // Se cargan desordenados por codigo para demostrar QuickSort de inmediato
        inventario.insertar(new Material("MAT-105", "Cemento Gris 50kg", "Obra Negra", 245.00, 40, "Patio A-1"));
        inventario.insertar(new Material("MAT-101", "Varilla Corrugada 3/8", "Acero", 198.50, 25, "Rack B-2"));
        inventario.insertar(new Material("MAT-104", "Block Hueco 12x20x40", "Obra Negra", 14.50, 4, "Patio A-3"));
        inventario.insertar(new Material("MAT-102", "Cal Hidratada 25kg", "Obra Negra", 88.00, 18, "Bodega C-1"));
        inventario.insertar(new Material("MAT-106", "Tubo PVC Sanitario 4\"", "Plomeria", 165.00, 3, "Pasillo D-4"));
        inventario.insertar(new Material("MAT-103", "Grava Triturada 3/4 m3", "Obra Negra", 520.00, 12, "Patio Externo"));

        historial.apilar("INICIO: Catalogo base de Materiales el Carmen cargado (6 articulos).");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new VentanaPrincipal().setVisible(true);
        });
    }
}