package cl.duoc.uc.lavanderia_espuma_sur.controller;

import cl.duoc.uc.lavanderia_espuma_sur.dao.IPedidoDao;
import cl.duoc.uc.lavanderia_espuma_sur.dao.PedidoDao;
import cl.duoc.uc.lavanderia_espuma_sur.modelo.Pedido;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class PrincipalController {

    @FXML
    private TextField txtBuscar;
    @FXML
    private ComboBox<String> cmbTipo;
    @FXML
    private TableView<Pedido> tablaPedidos;
    @FXML
    private TableColumn<Pedido, String> colCodigo;
    @FXML
    private TableColumn<Pedido, String> colTipo;
    @FXML
    private TableColumn<Pedido, String> colCliente;
    @FXML
    private TableColumn<Pedido, String> colEstado;
    @FXML
    private TableColumn<Pedido, String> colValor;

    private final IPedidoDao dao = new PedidoDao();
    private final ObservableList<Pedido> pedidos = FXCollections.observableArrayList();
    private FilteredList<Pedido> filtrados;


    private static final NumberFormat FORMATO = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));

    @FXML
    public void initialize() {
        //cada columna dice que texto mostrar de cada pedidosetCellValueFactory
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCliente().getNombreCompleto() + " (" + c.getValue().getRutCliente() + ")"));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().toString()));
        //getPrecio llama a calcularPrecio(): cada tipo responde con su propia regla esto la hace polimorfismo
        colValor.setCellValueFactory(c -> new SimpleStringProperty("$" + FORMATO.format(c.getValue().getPrecio())));

        cmbTipo.setItems(FXCollections.observableArrayList("Todos", "Ropa", "Ropa de cama", "Alfombra"));
        cmbTipo.setValue("Todos");
        filtrados = new FilteredList<>(pedidos, p -> true);
        tablaPedidos.setItems(filtrados);

        //el filtro se recalcula cada vez que se escribe o se cambia el tipo
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());
        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro());
        cargarPedidos();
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
    //botones
    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    private void abrirFormulario(Object o) {
    }

    @FXML
    private void onEditar() {
        Pedido seleccionado = pedidoSeleccionado();
        if (seleccionado != null) {
            abrirFormulario(seleccionado);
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
            } catch (SQLException e) {
                mostrarError("No se pudo eliminar: " + e.getMessage());
            }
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

