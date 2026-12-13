package cl.nexotech.controller;

import cl.nexotech.exception.PersistenciaException;
import cl.nexotech.model.Equipo;
import cl.nexotech.model.EstadoPedido;
import cl.nexotech.repository.ClienteRepository;
import cl.nexotech.repository.EquipoRepository;
import cl.nexotech.util.Validador;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class MainController {

    @FXML
    private TextField txtBusqueda;

    @FXML
    private ComboBox<String> cmbFiltroTipo;

    @FXML
    private TableView<Equipo> tablaEquipos;

    @FXML
    private TableColumn<Equipo, String> colCodigo;

    @FXML
    private TableColumn<Equipo, String> colTipo;

    @FXML
    private TableColumn<Equipo, String> colEquipo;

    @FXML
    private TableColumn<Equipo, String> colCliente;

    @FXML
    private TableColumn<Equipo, String> colEstado;

    @FXML
    private TableColumn<Equipo, String> colPrecioFinal;

    @FXML
    private Label lblTotalEquipos;

    @FXML
    private Label lblValorTotal;

    @FXML
    private Label lblEnProceso;

    @FXML
    private Label lblEntregados;

    @FXML
    private Label lblEstadoConexion;

    @FXML
    private Button btnEditar;

    @FXML
    private Button btnDetalle;

    @FXML
    private Button btnAvanzarEstado;

    @FXML
    private Button btnEliminar;

    private EquipoRepository equipoRepository;
    private ClienteRepository clienteRepository;

    private final ObservableList<Equipo> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<Equipo> listaFiltrada;

    @FXML
    public void initialize() {
        configurarTabla();
        configurarFiltros();
        configurarSeleccion();
    }

    public void configurarRepositorios(EquipoRepository equipoRepository, ClienteRepository clienteRepository) {
        this.equipoRepository = equipoRepository;
        this.clienteRepository = clienteRepository;
        recargarDatos();
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getCodigo()));
        colTipo.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getTipo()));
        colEquipo.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getMarcaModelo()));
        colCliente.setCellValueFactory(dato -> new SimpleStringProperty(
                dato.getValue().getNombreCliente() + " (" + dato.getValue().getRutCliente() + ")"
        ));
        colEstado.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getEstadoEtiqueta()));
        colPrecioFinal.setCellValueFactory(dato -> new SimpleStringProperty(
                Validador.formatearPesos(dato.getValue().calcularPrecioFinal())
        ));

        colEstado.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }
                Label badge = new Label(item);
                badge.getStyleClass().add("badge-estado");
                Equipo fila = getTableRow() != null ? getTableRow().getItem() : null;
                if (fila != null) {
                    switch (fila.getEstado()) {
                        case RESERVADO -> badge.getStyleClass().add("badge-reservado");
                        case PREPARANDO -> badge.getStyleClass().add("badge-preparando");
                        case LISTO_ENTREGA -> badge.getStyleClass().add("badge-listo");
                        case ENTREGADO -> badge.getStyleClass().add("badge-entregado");
                    }
                }
                setText(null);
                setGraphic(badge);
            }
        });

        tablaEquipos.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Equipo item, boolean empty) {
                super.updateItem(item, empty);
                getStyleClass().removeAll("fila-reservado", "fila-preparando", "fila-listo", "fila-entregado");
                if (!empty && item != null) {
                    switch (item.getEstado()) {
                        case RESERVADO -> getStyleClass().add("fila-reservado");
                        case PREPARANDO -> getStyleClass().add("fila-preparando");
                        case LISTO_ENTREGA -> getStyleClass().add("fila-listo");
                        case ENTREGADO -> getStyleClass().add("fila-entregado");
                    }
                }
            }
        });

        listaFiltrada = new FilteredList<>(listaMaestra, e -> true);
        SortedList<Equipo> listaOrdenada = new SortedList<>(listaFiltrada);
        listaOrdenada.comparatorProperty().bind(tablaEquipos.comparatorProperty());
        tablaEquipos.setItems(listaOrdenada);
    }

    private void configurarFiltros() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "Notebook", "Celular", "PC Escritorio"));
        cmbFiltroTipo.getSelectionModel().selectFirst();

        txtBusqueda.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
    }

    private void configurarSeleccion() {
        actualizarEstadoBotones(null);
        tablaEquipos.getSelectionModel().selectedItemProperty().addListener(
                (obs, anterior, seleccionado) -> actualizarEstadoBotones(seleccionado)
        );
    }

    private void actualizarEstadoBotones(Equipo seleccionado) {
        boolean sinSeleccion = seleccionado == null;
        btnEditar.setDisable(sinSeleccion);
        btnDetalle.setDisable(sinSeleccion);
        btnEliminar.setDisable(sinSeleccion);
        btnAvanzarEstado.setDisable(sinSeleccion || seleccionado.getEstado().esUltimo());
    }

    private void aplicarFiltros() {
        String texto = txtBusqueda.getText() == null ? "" : txtBusqueda.getText().trim().toLowerCase();
        String tipoSeleccionado = cmbFiltroTipo.getValue();

        listaFiltrada.setPredicate(equipo -> {
            boolean coincideTipo = tipoSeleccionado == null
                    || "Todos".equals(tipoSeleccionado)
                    || equipo.getTipo().equalsIgnoreCase(tipoSeleccionado);

            if (!coincideTipo) {
                return false;
            }
            if (texto.isEmpty()) {
                return true;
            }
            return equipo.getCodigo().toLowerCase().contains(texto)
                    || equipo.getNombreCliente().toLowerCase().contains(texto)
                    || equipo.getRutCliente().toLowerCase().contains(texto)
                    || equipo.getMarcaModelo().toLowerCase().contains(texto);
        });
    }

    private void recargarDatos() {
        try {
            List<Equipo> equipos = equipoRepository.obtenerTodos();
            listaMaestra.setAll(equipos);
            actualizarIndicadores();
            lblEstadoConexion.setText("Conectado a MySQL (nexotech_db)");
            lblEstadoConexion.getStyleClass().removeAll("estado-error");
            lblEstadoConexion.getStyleClass().add("estado-ok");
        } catch (PersistenciaException e) {
            lblEstadoConexion.setText("Sin conexion a MySQL");
            lblEstadoConexion.getStyleClass().removeAll("estado-ok");
            lblEstadoConexion.getStyleClass().add("estado-error");
            mostrarAlerta(Alert.AlertType.ERROR, "Error de conexion", e.getMessage());
        }
    }

    private void actualizarIndicadores() {
        lblTotalEquipos.setText(String.valueOf(equipoRepository.contarTotal()));
        lblValorTotal.setText(Validador.formatearPesos(equipoRepository.calcularValorTotal()));
        long enProceso = equipoRepository.contarPorEstado(EstadoPedido.RESERVADO)
                + equipoRepository.contarPorEstado(EstadoPedido.PREPARANDO)
                + equipoRepository.contarPorEstado(EstadoPedido.LISTO_ENTREGA);
        lblEnProceso.setText(String.valueOf(enProceso));
        lblEntregados.setText(String.valueOf(equipoRepository.contarPorEstado(EstadoPedido.ENTREGADO)));
    }

    @FXML
    private void handleNuevoEquipo() {
        abrirFormulario(null);
    }

    @FXML
    private void handleEditarEquipo() {
        Equipo seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Seleccion requerida", "Seleccione un equipo de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void handleVerDetalle() {
        Equipo seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/nexotech/view/detalle-equipo.fxml"));
            Parent root = loader.load();

            DetalleEquipoController controller = loader.getController();
            controller.cargarEquipo(seleccionado);

            Stage stage = new Stage();
            stage.setTitle("Detalle y Cotizacion - " + seleccionado.getCodigo());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaEquipos.getScene().getWindow());
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/cl/nexotech/css/estilos.css").toExternalForm());
            stage.setScene(scene);
            stage.setResizable(false);
            stage.showAndWait();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de interfaz", "No se pudo abrir la ventana de detalle.");
        }
    }

    @FXML
    private void handleAvanzarEstado() {
        Equipo seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null || seleccionado.getEstado().esUltimo()) {
            return;
        }
        EstadoPedido siguiente = seleccionado.getEstado().siguiente();
        seleccionado.setEstado(siguiente);
        try {
            equipoRepository.actualizar(seleccionado);
            recargarDatos();
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al actualizar", e.getMessage());
        }
    }

    @FXML
    private void handleEliminarEquipo() {
        Equipo seleccionado = tablaEquipos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminacion");
        confirmacion.setHeaderText("Eliminar equipo " + seleccionado.getCodigo());
        confirmacion.setContentText("Esta seguro de eliminar el equipo " + seleccionado.getMarcaModelo() + " asociado a " + seleccionado.getNombreCliente() + "?");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                equipoRepository.eliminar(seleccionado.getCodigo());
                recargarDatos();
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    @FXML
    private void handleLimpiarFiltros() {
        txtBusqueda.clear();
        cmbFiltroTipo.getSelectionModel().selectFirst();
    }

    private void abrirFormulario(Equipo equipoEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/nexotech/view/formulario-equipo.fxml"));
            Parent root = loader.load();

            FormularioEquipoController controller = loader.getController();
            controller.inicializarDatos(equipoRepository, clienteRepository, equipoEditar);

            Stage stage = new Stage();
            stage.setTitle(equipoEditar == null ? "Registrar Nuevo Equipo" : "Editar Equipo - " + equipoEditar.getCodigo());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tablaEquipos.getScene().getWindow());
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/cl/nexotech/css/estilos.css").toExternalForm());
            stage.setScene(scene);
            stage.setResizable(false);
            stage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                recargarDatos();
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de interfaz", "No se pudo cargar el formulario de equipos.");
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
