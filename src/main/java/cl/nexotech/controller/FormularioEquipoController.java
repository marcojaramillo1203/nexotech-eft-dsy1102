package cl.nexotech.controller;

import cl.nexotech.exception.PersistenciaException;
import cl.nexotech.exception.ValidacionException;
import cl.nexotech.model.Celular;
import cl.nexotech.model.Cliente;
import cl.nexotech.model.Equipo;
import cl.nexotech.model.EstadoPedido;
import cl.nexotech.model.Notebook;
import cl.nexotech.model.PcEscritorio;
import cl.nexotech.repository.ClienteRepository;
import cl.nexotech.repository.EquipoRepository;
import cl.nexotech.util.Validador;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

public class FormularioEquipoController {

    private static final List<String> OPCIONES_ALMACENAMIENTO = List.of("SSD", "NVMe", "HDD");
    private static final List<String> OPCIONES_RED = List.of("4G", "5G");
    private static final List<String> OPCIONES_GABINETE = List.of("Mini-ITX", "Micro-ATX", "ATX");

    @FXML
    private Label lblTituloFormulario;

    @FXML
    private TextField txtCodigo;

    @FXML
    private ComboBox<String> cmbTipo;

    @FXML
    private TextField txtMarca;

    @FXML
    private TextField txtModelo;

    @FXML
    private TextField txtPrecioBase;

    @FXML
    private ComboBox<EstadoPedido> cmbEstado;

    @FXML
    private VBox panelNotebook;

    @FXML
    private TextField txtRamGb;

    @FXML
    private ComboBox<String> cmbTipoAlmacenamiento;

    @FXML
    private VBox panelCelular;

    @FXML
    private TextField txtAlmacenamientoGb;

    @FXML
    private ComboBox<String> cmbRedMovil;

    @FXML
    private VBox panelPc;

    @FXML
    private TextField txtPotenciaFuente;

    @FXML
    private ComboBox<String> cmbFormatoGabinete;

    @FXML
    private ComboBox<Cliente> cmbCliente;

    @FXML
    private CheckBox chkNuevoCliente;

    @FXML
    private VBox panelNuevoCliente;

    @FXML
    private TextField txtRutCliente;

    @FXML
    private TextField txtNombreCliente;

    @FXML
    private TextField txtTelefonoCliente;

    @FXML
    private TextField txtCorreoCliente;

    private EquipoRepository equipoRepository;
    private ClienteRepository clienteRepository;
    private Equipo equipoEnEdicion;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Notebook", "Celular", "PC Escritorio"));
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoPedido.values()));
        cmbTipoAlmacenamiento.setItems(FXCollections.observableArrayList(OPCIONES_ALMACENAMIENTO));
        cmbRedMovil.setItems(FXCollections.observableArrayList(OPCIONES_RED));
        cmbFormatoGabinete.setItems(FXCollections.observableArrayList(OPCIONES_GABINETE));

        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> actualizarPanelesPorTipo(nuevo));
        chkNuevoCliente.selectedProperty().addListener((obs, anterior, nuevo) -> actualizarModoCliente(nuevo));

        cmbTipo.getSelectionModel().selectFirst();
        cmbEstado.getSelectionModel().select(EstadoPedido.RESERVADO);
        actualizarPanelesPorTipo(cmbTipo.getValue());
        actualizarModoCliente(false);
    }

    public void inicializarDatos(EquipoRepository equipoRepository, ClienteRepository clienteRepository, Equipo equipoEnEdicion) {
        this.equipoRepository = equipoRepository;
        this.clienteRepository = clienteRepository;
        this.equipoEnEdicion = equipoEnEdicion;

        cargarClientes();

        if (equipoEnEdicion != null) {
            lblTituloFormulario.setText("Editar Equipo " + equipoEnEdicion.getCodigo());
            cargarDatosEdicion(equipoEnEdicion);
        } else {
            lblTituloFormulario.setText("Registrar Nuevo Equipo");
            cmbEstado.setValue(EstadoPedido.RESERVADO);
            cmbEstado.setDisable(true);
        }
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }

    private void cargarClientes() {
        try {
            List<Cliente> clientes = clienteRepository.obtenerTodos();
            cmbCliente.setItems(FXCollections.observableArrayList(clientes));
            if (!clientes.isEmpty()) {
                cmbCliente.getSelectionModel().selectFirst();
            }
        } catch (PersistenciaException e) {
            mostrarError("Error al cargar clientes", e.getMessage());
        }
    }

    private void cargarDatosEdicion(Equipo equipo) {
        txtCodigo.setText(equipo.getCodigo());
        txtCodigo.setDisable(true);
        cmbTipo.setValue(equipo.getTipo());
        txtMarca.setText(equipo.getMarca());
        txtModelo.setText(equipo.getModelo());
        txtPrecioBase.setText(String.valueOf((long) equipo.getPrecioBase()));
        cmbEstado.setValue(equipo.getEstado());
        cmbEstado.setDisable(false);
        cmbCliente.setValue(equipo.getCliente());

        if (equipo instanceof Notebook notebook) {
            txtRamGb.setText(String.valueOf(notebook.getRamGb()));
            cmbTipoAlmacenamiento.setValue(notebook.getTipoAlmacenamiento());
        } else if (equipo instanceof Celular celular) {
            txtAlmacenamientoGb.setText(String.valueOf(celular.getAlmacenamientoGb()));
            cmbRedMovil.setValue(celular.getRedMovil());
        } else if (equipo instanceof PcEscritorio pc) {
            txtPotenciaFuente.setText(String.valueOf(pc.getPotenciaFuenteW()));
            cmbFormatoGabinete.setValue(pc.getFormatoGabinete());
        }
        actualizarPanelesPorTipo(equipo.getTipo());
    }

    private void actualizarPanelesPorTipo(String tipo) {
        boolean esNotebook = "Notebook".equals(tipo);
        boolean esCelular = "Celular".equals(tipo);
        boolean esPc = "PC Escritorio".equals(tipo);

        panelNotebook.setDisable(!esNotebook);
        panelCelular.setDisable(!esCelular);
        panelPc.setDisable(!esPc);
    }

    private void actualizarModoCliente(boolean nuevoCliente) {
        cmbCliente.setDisable(nuevoCliente);
        panelNuevoCliente.setDisable(!nuevoCliente);
    }

    @FXML
    private void handleGuardar() {
        try {
            String codigo = Validador.validarCodigoEquipo(txtCodigo.getText());
            String marca = Validador.validarTextoObligatorio(txtMarca.getText(), "Marca");
            String modelo = Validador.validarTextoObligatorio(txtModelo.getText(), "Modelo");
            double precioBase = Validador.validarDecimalEnRango(txtPrecioBase.getText(), 50000, 10000000, "Precio base");
            EstadoPedido estado = cmbEstado.getValue();
            if (estado == null) {
                throw new ValidacionException("Debe seleccionar un estado valido.");
            }

            Cliente cliente = obtenerORegistrarCliente();
            String tipo = cmbTipo.getValue();
            if (tipo == null) {
                throw new ValidacionException("Debe seleccionar el tipo de equipo.");
            }

            Equipo equipo = construirEquipo(tipo, codigo, marca, modelo, precioBase, estado, cliente);

            if (equipoEnEdicion == null) {
                equipoRepository.registrar(equipo);
            } else {
                equipoRepository.actualizar(equipo);
            }

            guardadoExitoso = true;
            cerrarVentana();
        } catch (ValidacionException e) {
            mostrarError("Datos invalidos", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error de base de datos", e.getMessage());
        }
    }

    private Cliente obtenerORegistrarCliente() throws ValidacionException, PersistenciaException {
        if (chkNuevoCliente.isSelected()) {
            String rut = Validador.validarRut(txtRutCliente.getText());
            String nombre = Validador.validarTextoObligatorio(txtNombreCliente.getText(), "Nombre completo");
            String telefono = Validador.validarTelefono(txtTelefonoCliente.getText());
            String correo = Validador.validarCorreo(txtCorreoCliente.getText());
            Cliente nuevo = new Cliente(rut, nombre, telefono, correo);
            return clienteRepository.registrar(nuevo);
        }
        Cliente seleccionado = cmbCliente.getValue();
        if (seleccionado == null) {
            throw new ValidacionException("Debe seleccionar un cliente existente o marcar 'Registrar nuevo cliente'.");
        }
        return seleccionado;
    }

    private Equipo construirEquipo(String tipo, String codigo, String marca, String modelo,
                                   double precioBase, EstadoPedido estado, Cliente cliente) throws ValidacionException {
        return switch (tipo) {
            case "Notebook" -> {
                int ram = Validador.validarEnteroEnRango(txtRamGb.getText(), 4, 128, "Memoria RAM (GB)");
                String disco = Validador.validarOpcion(cmbTipoAlmacenamiento.getValue(), OPCIONES_ALMACENAMIENTO, "Tipo de almacenamiento");
                yield new Notebook(codigo, marca, modelo, precioBase, estado, cliente, ram, disco);
            }
            case "Celular" -> {
                int capacidad = Validador.validarEnteroEnRango(txtAlmacenamientoGb.getText(), 32, 1024, "Almacenamiento (GB)");
                String red = Validador.validarOpcion(cmbRedMovil.getValue(), OPCIONES_RED, "Red movil");
                yield new Celular(codigo, marca, modelo, precioBase, estado, cliente, capacidad, red);
            }
            case "PC Escritorio" -> {
                int fuente = Validador.validarEnteroEnRango(txtPotenciaFuente.getText(), 400, 1600, "Potencia fuente (W)");
                String gabinete = Validador.validarOpcion(cmbFormatoGabinete.getValue(), OPCIONES_GABINETE, "Formato gabinete");
                yield new PcEscritorio(codigo, marca, modelo, precioBase, estado, cliente, fuente, gabinete);
            }
            default -> throw new ValidacionException("Tipo de equipo no soportado.");
        };
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.WARNING);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}
