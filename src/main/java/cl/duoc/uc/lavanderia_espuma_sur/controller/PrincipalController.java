package cl.duoc.uc.lavanderia_espuma_sur.controller;

import cl.duoc.uc.lavanderia_espuma_sur.dao.ClienteDao;
import cl.duoc.uc.lavanderia_espuma_sur.dao.IClienteDao;
import cl.duoc.uc.lavanderia_espuma_sur.dao.IPedidoDao;
import cl.duoc.uc.lavanderia_espuma_sur.dao.PedidoDao;
import cl.duoc.uc.lavanderia_espuma_sur.modelo.Alfombra;
import cl.duoc.uc.lavanderia_espuma_sur.modelo.Cliente;
import cl.duoc.uc.lavanderia_espuma_sur.modelo.EstadoPedido;
import cl.duoc.uc.lavanderia_espuma_sur.modelo.Pedido;
import cl.duoc.uc.lavanderia_espuma_sur.modelo.Ropa;
import cl.duoc.uc.lavanderia_espuma_sur.modelo.RopaDeCama;
import cl.duoc.uc.lavanderia_espuma_sur.util.Validador;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Locale;
import java.util.Optional;

public class PrincipalController {

    // tabla y busqueda
    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TableView<Pedido> tablaPedidos;
    @FXML private TableColumn<Pedido, String> colCodigo;
    @FXML private TableColumn<Pedido, String> colTipo;
    @FXML private TableColumn<Pedido, String> colCliente;
    @FXML private TableColumn<Pedido, String> colEstado;
    @FXML private TableColumn<Pedido, String> colValor;
    @FXML private TableColumn<Pedido, String> colDescripcion;
    @FXML private TableColumn<Pedido, String> colPiezas;

    //  formulario
    @FXML private Label lblFormulario;
    @FXML private TextField txtCodigo, txtRut, txtNombre, txtTelefono, txtDescripcion, txtPiezas, txtKilos, txtMetros;
    @FXML private DatePicker dpFecha;
    @FXML private ComboBox<String> cmbTipoPedido, cmbLavado, cmbMaterial;
    @FXML private ComboBox<Integer> cmbPlazas;
    @FXML private CheckBox chkCobertor;
    @FXML private GridPane panelRopa, panelCama, panelAlfombra;

    private final IPedidoDao dao = new PedidoDao();
    private final IClienteDao clienteDao = new ClienteDao();
    private final ObservableList<Pedido> pedidos = FXCollections.observableArrayList();
    private FilteredList<Pedido> filtrados;
    private static final NumberFormat FORMATO = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));

    // null = se esta registrando un pedido nuevo; distinto de null = se esta editando ese pedido
    private Pedido enEdicion;

    @FXML
    public void initialize() {
        //cada columna dice que texto mostrar de cada pedido (setCellValueFactory)
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colDescripcion.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDescripcion()));
        colPiezas.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getPiezas())));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCliente().getNombreCompleto() + " (" + c.getValue().getRutCliente() + ")"));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().toString()));
        //getPrecio llama a calcularPrecio(): cada tipo responde con su propia regla, esto es polimorfismo
        colValor.setCellValueFactory(c -> new SimpleStringProperty("$" + FORMATO.format(c.getValue().getPrecio())));

        cmbTipo.setItems(FXCollections.observableArrayList("Todos", "Ropa", "Ropa de cama", "Alfombra"));
        cmbTipo.setValue("Todos");
        filtrados = new FilteredList<>(pedidos, p -> true);
        tablaPedidos.setItems(filtrados);

        //el filtro se recalcula cada vez que se escribe o se cambia el tipo
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());

        // listas del formulario
        cmbTipoPedido.setItems(FXCollections.observableArrayList("Ropa", "Ropa de cama", "Alfombra"));
        cmbLavado.setItems(FXCollections.observableArrayList(Ropa.TIPOS_LAVADO));
        cmbPlazas.setItems(FXCollections.observableArrayList(1, 2, 3));
        cmbMaterial.setItems(FXCollections.observableArrayList(Alfombra.MATERIALES));
        dpFecha.setEditable(false);                       // la fecha se elige con el calendario

        // segun el tipo elegido se muestran solo sus datos propios
        cmbTipoPedido.valueProperty().addListener((obs, antes, ahora) -> mostrarPanel(ahora));
        // al salir del RUT, si el cliente ya existe se rellenan sus datos
        txtRut.focusedProperty().addListener((obs, antes, ahora) -> {
            if (!ahora && enEdicion == null) {
                autocompletarCliente();
            }
        });

        cargarPedidos();
        limpiarFormulario();
    }

    private void cargarPedidos() {
        try {
            pedidos.setAll(dao.listar());
        } catch (SQLException e) {
            mostrarError("No se pudo leer la base de datos: " + e.getMessage());
        }
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText() == null ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipo = cmbTipo.getValue();

        filtrados.setPredicate(p -> {
            boolean coincideTipo = tipo == null || tipo.equals("Todos") || p.getTipo().equalsIgnoreCase(tipo);
            boolean coincideTexto = texto.isEmpty()
                    || p.getCodigo().toLowerCase().contains(texto)
                    || p.getCliente().getNombreCompleto().toLowerCase().contains(texto)
                    || p.getRutCliente().toLowerCase().contains(texto);
            return coincideTipo && coincideTexto;
        });
    }

    //  botones del formulario

    // guarda el pedido si estamos editando lo actualiza, si no lo inserta
    @FXML
    private void onGuardar() {
        try {
            // el objeto se construye primero los constructores validan todos los datos
            Pedido pedido = construirPedido();
            if (enEdicion == null) {
                dao.insertar(pedido);
            } else {
                dao.actualizar(pedido);
            }
            cargarPedidos();
            limpiarFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error de base de datos: " + e.getMessage());
        }
    }

    // deja el formulario vacio y listo para un pedido nuevo
    @FXML
    private void onNuevo() {
        limpiarFormulario();
    }

    // botones de la tabla

    // lleva el pedido seleccionado al formulario para modificarlo
    @FXML
    private void onEditar() {
        Pedido seleccionado = pedidoSeleccionado();
        if (seleccionado != null) {
            cargarEnFormulario(seleccionado);
        }
    }

    @FXML
    private void onAvanzar() {
        Pedido seleccionado = pedidoSeleccionado();
        if (seleccionado == null) {
            return;
        }
        try {
            seleccionado.avanzarEstado();      //recibido , en lavado , listo , entregado
            dao.actualizar(seleccionado);
            tablaPedidos.refresh();
        } catch (IllegalStateException e) {
            mostrarError(e.getMessage());      //ya estaba entregado
        } catch (SQLException e) {
            mostrarError("No se pudo guardar el cambio: " + e.getMessage());
            cargarPedidos();                   //deja la tabla igual que la base
        }
    }

    @FXML
    private void onEliminar() {
        Pedido seleccionado = pedidoSeleccionado();
        if (seleccionado == null) {
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar el pedido " + seleccionado.getCodigo() + "?", ButtonType.YES, ButtonType.NO);
        confirmacion.setHeaderText(null);
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.YES) {
            try {
                dao.eliminar(seleccionado.getCodigo());
                cargarPedidos();
                if (enEdicion != null && enEdicion.getCodigo().equals(seleccionado.getCodigo())) {
                    limpiarFormulario();       // el pedido que se editaba ya no existe
                }
            } catch (SQLException e) {
                mostrarError("No se pudo eliminar: " + e.getMessage());
            }
        }
    }

    // logica del formulario

    // arma el pedido del tipo elegido con los datos escritos (los constructores validan)
    private Pedido construirPedido() throws SQLException {
        String tipo = cmbTipoPedido.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Seleccione el tipo de pedido");
        }
        String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim().toUpperCase();
        String descripcion = txtDescripcion.getText();
        LocalDate fecha = dpFecha.getValue();
        int piezas = entero(txtPiezas, "La cantidad de piezas");
        Cliente cliente = obtenerCliente();
        EstadoPedido estado = EstadoPedido.RECIBIDO;
        if (enEdicion != null) {
            // el estado se lee de la base para no pisar un avance hecho con "Avanzar estado"
            Pedido actual = dao.buscarPorCodigo(enEdicion.getCodigo());
            if (actual == null) {
                throw new IllegalArgumentException("El pedido " + enEdicion.getCodigo() + " ya no existe");
            }
            estado = actual.getEstado();
        }

        switch (tipo) {
            case "Ropa":
                return new Ropa(codigo, descripcion, fecha, piezas, estado, cliente,
                        entero(txtKilos, "El peso en kilos"), cmbLavado.getValue());
            case "Ropa de cama":
                if (cmbPlazas.getValue() == null) {
                    throw new IllegalArgumentException("Las plazas: dato obligatorio");
                }
                return new RopaDeCama(codigo, descripcion, fecha, piezas, estado, cliente,
                        cmbPlazas.getValue(), chkCobertor.isSelected());
            default:
                return new Alfombra(codigo, descripcion, fecha, piezas, estado, cliente,
                        entero(txtMetros, "Los metros cuadrados"), cmbMaterial.getValue());
        }
    }

    // pedido nuevo usa el cliente si ya existe, y si no lo crea
    private Cliente obtenerCliente() throws SQLException {
        if (enEdicion != null) {
            return enEdicion.getCliente();
        }
        String rut = Validador.validarRut(txtRut.getText());
        Cliente cliente = clienteDao.buscarPorRut(rut);
        if (cliente == null) {
            cliente = new Cliente(rut, txtNombre.getText(), txtTelefono.getText());   // valida nombre y telefono
            clienteDao.insertar(cliente);
        }
        return cliente;
    }

    // si el RUT ya pertenece a un cliente, rellena y bloquea nombre y telefono
    private void autocompletarCliente() {
        try {
            Cliente c = clienteDao.buscarPorRut(Validador.validarRut(txtRut.getText()));
            if (c != null) {
                txtRut.setText(c.getRut());
                txtNombre.setText(c.getNombreCompleto());
                txtTelefono.setText(c.getTelefono());
                txtNombre.setDisable(true);
                txtTelefono.setDisable(true);
                return;
            }
        } catch (IllegalArgumentException | SQLException e) {
            // RUT incompleto o sin conexion: se deja escribir normalmente
        }
        if (txtNombre.isDisabled()) {          // venia de un cliente existente: se limpian sus datos
            txtNombre.clear();
            txtTelefono.clear();
        }
        txtNombre.setDisable(false);
        txtTelefono.setDisable(false);
    }

    private void cargarEnFormulario(Pedido pedido) {
        limpiarFormulario();
        enEdicion = pedido;
        lblFormulario.setText("Editando pedido " + pedido.getCodigo());

        txtCodigo.setText(pedido.getCodigo());
        dpFecha.setValue(pedido.getFechaIngreso());
        txtRut.setText(pedido.getCliente().getRut());
        txtNombre.setText(pedido.getCliente().getNombreCompleto());
        txtTelefono.setText(pedido.getCliente().getTelefono());
        txtDescripcion.setText(pedido.getDescripcion());
        txtPiezas.setText(String.valueOf(pedido.getPiezas()));

        if (pedido instanceof Ropa) {
            Ropa r = (Ropa) pedido;
            txtKilos.setText(String.valueOf(r.getPesoKilos()));
            cmbLavado.setValue(r.getTipoLavado());
        } else if (pedido instanceof RopaDeCama) {
            RopaDeCama c = (RopaDeCama) pedido;
            cmbPlazas.setValue(c.getPlazas());
            chkCobertor.setSelected(c.isIncluyeCobertor());
        } else if (pedido instanceof Alfombra) {
            Alfombra a = (Alfombra) pedido;
            txtMetros.setText(String.valueOf(a.getMetros2()));
            cmbMaterial.setValue(a.getMaterial());
        }
        cmbTipoPedido.setValue(pedido.getTipo());

        bloquearDatosFijos(true);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        lblFormulario.setText("Registrar pedido");
        bloquearDatosFijos(false);

        txtCodigo.setText(siguienteCodigo());
        dpFecha.setValue(LocalDate.now());
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        txtDescripcion.clear();
        txtPiezas.clear();
        txtKilos.clear();
        txtMetros.clear();
        chkCobertor.setSelected(false);
        cmbLavado.setValue("Normal");
        cmbPlazas.setValue(1);
        cmbMaterial.setValue(null);
        cmbTipoPedido.setValue("Ropa");
        mostrarPanel("Ropa");
    }

    // codigo, fecha, tipo y cliente no se pueden cambiar al editar
    private void bloquearDatosFijos(boolean bloquear) {
        txtCodigo.setDisable(bloquear);
        dpFecha.setDisable(bloquear);
        txtRut.setDisable(bloquear);
        txtNombre.setDisable(bloquear);
        txtTelefono.setDisable(bloquear);
        cmbTipoPedido.setDisable(bloquear);
    }

    // muestra solo el panel del tipo elegido (los tres ocupan el mismo lugar)
    private void mostrarPanel(String tipo) {
        panelRopa.setVisible("Ropa".equals(tipo));
        panelCama.setVisible("Ropa de cama".equals(tipo));
        panelAlfombra.setVisible("Alfombra".equals(tipo));
    }

    private String siguienteCodigo() {
        int max = 0;
        try {
            for (Pedido p : dao.listar()) {
                max = Math.max(max, Integer.parseInt(p.getCodigo().substring(3)));
            }
        } catch (SQLException | NumberFormatException e) {
            // si falla,se partira a 1 y el DAO rechaza el codigo si ya existe
        }
        return String.format("LV-%04d", max + 1);
    }

    private int entero(TextField campo, String nombre) {
        String texto = campo.getText() == null ? "" : campo.getText().trim();
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(nombre + ": debe ser un numero entero");
        }
    }

    //devuelve el pedido elegido en la tabla, o null (y avisa) si no hay ninguno
    private Pedido pedidoSeleccionado() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            Alert aviso = new Alert(Alert.AlertType.INFORMATION, "Primero selecciona un pedido de la tabla");
            aviso.setHeaderText(null);
            aviso.showAndWait();
        }
        return seleccionado;
    }

    private void mostrarError(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, mensaje);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}
